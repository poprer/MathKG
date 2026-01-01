package com.mathzy.service;

import com.mathzy.dto.TraceResponse;
import org.neo4j.driver.Value;
import org.neo4j.driver.types.Node;
import org.neo4j.driver.types.Path;
import org.neo4j.driver.types.Relationship;
import org.springframework.data.neo4j.core.Neo4jClient;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class TraceService {

    private final Neo4jClient neo4jClient;

    public TraceService(Neo4jClient neo4jClient) {
        this.neo4jClient = neo4jClient;
    }

    // 兼容旧接口：/api/trace?concept=...
    public TraceResponse tracePath(String concept) {
        return queryGraph(null, null, null, concept, 2, "both", true);
    }

    public TraceResponse queryGraph(
            String subject,
            String chapter,
            String section,
            String keyword,
            int layers,
            String direction,
            boolean includeHierarchy
    ) {
        layers = Math.max(1, Math.min(layers, 5));
        direction = (direction == null) ? "both" : direction.trim().toLowerCase(Locale.ROOT);

        // ✅ 1) 找起始 Concept：通过关系去匹配 Subject/Chapter/Section 节点（而不是 Concept 的属性）
        // 你的关系类型：IN_SUBJECT / IN_CHAPTER / IN_SECTION / BELONGS_TO / has_course
        // - subject：Concept -[:IN_SUBJECT|BELONGS_TO|has_course]- Subject
        // - chapter：Concept -[:IN_CHAPTER]- Chapter
        // - section：Concept -[:IN_SECTION]- Section
        String startCypher = """
            MATCH (c:Concept)
            WHERE ($keyword IS NULL OR $keyword = '' OR toLower(c.name) CONTAINS toLower(trim($keyword)))
              AND (
                   $subject IS NULL OR $subject = '' OR
                   EXISTS {
                     MATCH (c)-[:IN_SUBJECT|BELONGS_TO|has_course]-(s:Subject)
                     WHERE toLower(trim(s.name)) CONTAINS toLower(trim($subject))
                   }
              )
              AND (
                   $chapter IS NULL OR $chapter = '' OR
                   EXISTS {
                     MATCH (c)-[:IN_CHAPTER]-(ch:Chapter)
                     WHERE toLower(trim(ch.name)) CONTAINS toLower(trim($chapter))
                   }
              )
              AND (
                   $section IS NULL OR $section = '' OR
                   EXISTS {
                     MATCH (c)-[:IN_SECTION]-(sec:Section)
                     WHERE toLower(trim(sec.name)) CONTAINS toLower(trim($section))
                   }
              )
            RETURN c
            LIMIT 50
        """;

        List<Node> startNodes = (List<Node>) neo4jClient.query(startCypher)
                .bind(keyword).to("keyword")
                .bind(subject).to("subject")
                .bind(chapter).to("chapter")
                .bind(section).to("section")
                .fetchAs(Node.class)
                .mappedBy((ts, r) -> r.get("c").asNode())
                .all();

        if (startNodes.isEmpty()) {
            return new TraceResponse(Collections.emptyList(), Collections.emptyList());
        }

        // ✅ 2) 使用 elementId，避免 id() 废弃
        List<String> eids = new ArrayList<>();
        for (Node n : startNodes) {
            eids.add(n.elementId());
        }

        // 3) 方向扩展（扩展子图）
        String relPattern;
        switch (direction) {
            case "up" -> relPattern = String.format("<-[*1..%d]-", layers);
            case "down" -> relPattern = String.format("-[*1..%d]->", layers);
            default -> relPattern = String.format("-[*1..%d]-", layers);
        }

        String expandCypher = """
            UNWIND $eids AS sid
            MATCH (s) WHERE elementId(s) = sid
            MATCH p = (s) %s (m)
            RETURN p
            LIMIT 200
        """.formatted(relPattern);

        // 4) 收集 nodes + links
        Map<String, TraceResponse.NodeDTO> nodeMap = new LinkedHashMap<>();
        Set<String> linkSet = new LinkedHashSet<>();
        List<TraceResponse.LinkDTO> links = new ArrayList<>();

        neo4jClient.query(expandCypher)
                .bind(eids).to("eids")
                .fetch()
                .all()
                .forEach(row -> {
                    Object pObj = row.get("p");
                    if (pObj == null) return;

                    Path path;
                    if (pObj instanceof Path) {
                        path = (Path) pObj;
                    } else if (pObj instanceof Value) {
                        path = ((Value) pObj).asPath();
                    } else {
                        return;
                    }

                    // nodes
                    for (Node n : path.nodes()) {
                        upsertNode(nodeMap, n);
                    }

                    // rels
                    path.forEach(seg -> {
                        Node a = seg.start();
                        Node b = seg.end();
                        Relationship r = seg.relationship();

                        String source = safeString(a, "name", "node-" + a.elementId());
                        String target = safeString(b, "name", "node-" + b.elementId());
                        String type = r.type();

                        String key = source + "->" + target + "::" + type;
                        if (linkSet.add(key)) {
                            links.add(new TraceResponse.LinkDTO(source, target, type));
                        }
                    });
                });

        // 5) 起点也补入
        for (Node n : startNodes) {
            upsertNode(nodeMap, n);
        }

        // ✅ 6) 根据 IN_SUBJECT/IN_CHAPTER/IN_SECTION 推导层级关系 + 回填概念的 subject/chapter/section 字段
        if (includeHierarchy) {
            addHierarchyFromExistingRels(nodeMap, links, linkSet);
        }

        return new TraceResponse(new ArrayList<>(nodeMap.values()), links);
    }

    private void upsertNode(Map<String, TraceResponse.NodeDTO> nodeMap, Node node) {
        String name = safeString(node, "name", "node-" + node.elementId());
        String label = node.labels().iterator().hasNext() ? node.labels().iterator().next() : "Node";

        // ⚠️ 你前端 links 用 name 做 source/target，所以这里仍用 name 做 id（保持一致）
        String id = name;

        nodeMap.computeIfAbsent(id, k -> {
            TraceResponse.NodeDTO dto = new TraceResponse.NodeDTO(id, name, label);

            dto.setDesc(safeString(node, "desc", null));
            dto.setFormula(safeString(node, "formula", null));
            dto.setVideoLink(safeString(node, "video_link", null));
            dto.setArticleLink(safeString(node, "article_link", null));

            // 你的库里大概率没有这些属性，但留着不影响
            dto.setSubject(safeString(node, "subject", null));
            dto.setChapter(safeString(node, "chapter", null));
            dto.setSection(safeString(node, "section", null));
            dto.setType(safeString(node, "type", null));

            return dto;
        });
    }

    /**
     * ✅ 从已有关系推导层级：
     * - 识别 Concept 与 Subject/Chapter/Section 的关系：IN_SUBJECT/BELONGS_TO/has_course, IN_CHAPTER, IN_SECTION
     * - 生成补充边：Subject->Chapter(HAS_CHAPTER), Chapter->Section(HAS_SECTION), Section->Concept(HAS_CONCEPT)
     * - 并把 Concept 的 dto.subject/dto.chapter/dto.section 回填（方便前端展示）
     */
    private void addHierarchyFromExistingRels(
            Map<String, TraceResponse.NodeDTO> nodeMap,
            List<TraceResponse.LinkDTO> links,
            Set<String> linkSet
    ) {
        // quick lookup
        Map<String, String> labelById = new HashMap<>();
        for (TraceResponse.NodeDTO n : nodeMap.values()) {
            labelById.put(n.getId(), n.getLabel() == null ? "" : n.getLabel());
        }

        // concept -> subject/chapter/section 的映射（用 name/id）
        Map<String, String> conceptToSubject = new HashMap<>();
        Map<String, String> conceptToChapter = new HashMap<>();
        Map<String, String> conceptToSection = new HashMap<>();

        // 先从现有 links 里识别 IN_* 关系
        for (TraceResponse.LinkDTO l : links) {
            String a = l.getSource();
            String b = l.getTarget();
            String type = l.getType();

            String la = labelById.getOrDefault(a, "");
            String lb = labelById.getOrDefault(b, "");

            // 由于你扩展时是无向/有向混合，source/target 方向不保证，所以两边都判断
            // IN_SUBJECT / BELONGS_TO / has_course
            if (isAny(type, "IN_SUBJECT", "BELONGS_TO", "has_course")) {
                if (isLabel(la, "Concept") && isLabel(lb, "Subject")) conceptToSubject.put(a, b);
                else if (isLabel(lb, "Concept") && isLabel(la, "Subject")) conceptToSubject.put(b, a);
            }

            // IN_CHAPTER
            if ("IN_CHAPTER".equals(type)) {
                if (isLabel(la, "Concept") && isLabel(lb, "Chapter")) conceptToChapter.put(a, b);
                else if (isLabel(lb, "Concept") && isLabel(la, "Chapter")) conceptToChapter.put(b, a);
            }

            // IN_SECTION
            if ("IN_SECTION".equals(type)) {
                if (isLabel(la, "Concept") && isLabel(lb, "Section")) conceptToSection.put(a, b);
                else if (isLabel(lb, "Concept") && isLabel(la, "Section")) conceptToSection.put(b, a);
            }
        }

        // 生成层级边，并回填 concept 的 subject/chapter/section 字段
        for (TraceResponse.NodeDTO n : nodeMap.values()) {
            if (!isLabel(n.getLabel(), "Concept")) continue;

            String cid = n.getId();
            String sid = conceptToSubject.get(cid);
            String chid = conceptToChapter.get(cid);
            String secid = conceptToSection.get(cid);

            if (sid != null) n.setSubject(nodeMap.get(sid).getName());
            if (chid != null) n.setChapter(nodeMap.get(chid).getName());
            if (secid != null) n.setSection(nodeMap.get(secid).getName());

            // Subject -> Chapter
            if (sid != null && chid != null) addLinkOnce(links, linkSet, sid, chid, "HAS_CHAPTER");
            // Chapter -> Section
            if (chid != null && secid != null) addLinkOnce(links, linkSet, chid, secid, "HAS_SECTION");
            // Section -> Concept
            if (secid != null) addLinkOnce(links, linkSet, secid, cid, "HAS_CONCEPT");
        }
    }

    private boolean isLabel(String label, String expected) {
        return label != null && label.equalsIgnoreCase(expected);
    }

    private boolean isAny(String s, String... candidates) {
        if (s == null) return false;
        for (String c : candidates) {
            if (s.equalsIgnoreCase(c)) return true;
        }
        return false;
    }

    private void addLinkOnce(List<TraceResponse.LinkDTO> links, Set<String> linkSet,
                             String source, String target, String type) {
        String key = source + "->" + target + "::" + type;
        if (linkSet.add(key)) {
            links.add(new TraceResponse.LinkDTO(source, target, type));
        }
    }

    private String safeString(Node node, String key, String defaultVal) {
        try {
            if (node.containsKey(key) && !node.get(key).isNull()) return node.get(key).asString();
        } catch (Exception ignored) {}
        return defaultVal;
    }
}
