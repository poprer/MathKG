package com.mathzy.dto;

import java.util.List;

public class TraceResponse {
    private List<NodeDTO> nodes;
    private List<LinkDTO> links;

    public TraceResponse(List<NodeDTO> nodes, List<LinkDTO> links) {
        this.nodes = nodes;
        this.links = links;
    }

    public List<NodeDTO> getNodes() { return nodes; }
    public List<LinkDTO> getLinks() { return links; }

    public void setNodes(List<NodeDTO> nodes) { this.nodes = nodes; }
    public void setLinks(List<LinkDTO> links) { this.links = links; }

    public static class NodeDTO {
        private String id;        // 全局唯一
        private String name;      // 展示名称
        private String label;     // Concept / Subject / Chapter / Section（或 Neo4j 原始 label）

        // —— 可选详情字段（概念节点可能有）——
        private String desc;
        private String formula;
        private String videoLink;
        private String articleLink;

        // —— 可选层级字段（用于章节挂接）——
        private String subject;
        private String chapter;
        private String section;
        private String type; // 你数据里有 type=Concept/Section 等（如果是属性）

        public NodeDTO() {}

        public NodeDTO(String id, String name, String label) {
            this.id = id;
            this.name = name;
            this.label = label;
        }

        public String getId() { return id; }
        public String getName() { return name; }
        public String getLabel() { return label; }
        public String getDesc() { return desc; }
        public String getFormula() { return formula; }
        public String getVideoLink() { return videoLink; }
        public String getArticleLink() { return articleLink; }
        public String getSubject() { return subject; }
        public String getChapter() { return chapter; }
        public String getSection() { return section; }
        public String getType() { return type; }

        public void setId(String id) { this.id = id; }
        public void setName(String name) { this.name = name; }
        public void setLabel(String label) { this.label = label; }
        public void setDesc(String desc) { this.desc = desc; }
        public void setFormula(String formula) { this.formula = formula; }
        public void setVideoLink(String videoLink) { this.videoLink = videoLink; }
        public void setArticleLink(String articleLink) { this.articleLink = articleLink; }
        public void setSubject(String subject) { this.subject = subject; }
        public void setChapter(String chapter) { this.chapter = chapter; }
        public void setSection(String section) { this.section = section; }
        public void setType(String type) { this.type = type; }
    }

    public static class LinkDTO {
        private String source;
        private String target;
        private String type;

        public LinkDTO() {}

        public LinkDTO(String source, String target, String type) {
            this.source = source;
            this.target = target;
            this.type = type;
        }

        public String getSource() { return source; }
        public String getTarget() { return target; }
        public String getType() { return type; }

        public void setSource(String source) { this.source = source; }
        public void setTarget(String target) { this.target = target; }
        public void setType(String type) { this.type = type; }
    }
}
