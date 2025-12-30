package com.mathzy.service;

import com.mathzy.dto.TraceResponse;
import org.neo4j.driver.Record;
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

    /**
     * 追踪 Root -> ... -> Concept(name=concept) 的路径
     * 返回前端需要的 nodes / links
     */
    public TraceResponse tracePath(String concept) {

        // A: 尝试 Root -> ... -> Concept（不管方向，先跑通）

//        String cypherRoot = """
//        MATCH p=(:Root)-[*]-(n:Concept {name: $concept})
//        RETURN p
//        LIMIT 1
//    """;
        String cypherRoot = """
    MATCH p = (n:Concept {name: $concept})-[r]-(m)
    RETURN p
    LIMIT 1
""";


        Optional<Record> recordOpt = neo4jClient.query(cypherRoot)
                .bind(concept).to("concept")
                .fetchAs(Record.class)
                .mappedBy((typeSystem, record) -> record)
                .one();

        // B: 如果 Root 路径不存在，退化成“概念周围 1~2 跳”
        if (recordOpt.isEmpty()) {
            String cypherNeighbor = """
            MATCH p=(n:Concept {name: $concept})-[*1..2]-(m)
            RETURN p
            LIMIT 1
        """;
            recordOpt = neo4jClient.query(cypherNeighbor)
                    .bind(concept).to("concept")
                    .fetchAs(Record.class)
                    .mappedBy((typeSystem, record) -> record)
                    .one();
        }

        if (recordOpt.isEmpty()) {
            return new TraceResponse(Collections.emptyList(), Collections.emptyList());
        }

        Record record = recordOpt.get();
        Path path = record.get("p").asPath();

        Map<String, TraceResponse.NodeDTO> nodeMap = new LinkedHashMap<>();
        List<TraceResponse.LinkDTO> links = new ArrayList<>();

        // nodes
        for (Node node : path.nodes()) {
            String name = node.get("name").isNull() ? ("node-" + node.id()) : node.get("name").asString();
            String label = node.labels().iterator().hasNext() ? node.labels().iterator().next() : "Node";
            String id = name;
            nodeMap.putIfAbsent(id, new TraceResponse.NodeDTO(id, name, label));
        }

        // links（segments 有方向，如果查询是无方向，这个方向只是图中实际方向）
        path.forEach(segment -> {
            Node startNode = segment.start();
            Node endNode = segment.end();
            Relationship rel = segment.relationship();

            String startName = startNode.get("name").isNull() ? ("node-" + startNode.id()) : startNode.get("name").asString();
            String endName = endNode.get("name").isNull() ? ("node-" + endNode.id()) : endNode.get("name").asString();

            links.add(new TraceResponse.LinkDTO(startName, endName, rel.type()));
        });

        return new TraceResponse(new ArrayList<>(nodeMap.values()), links);
    }

}
