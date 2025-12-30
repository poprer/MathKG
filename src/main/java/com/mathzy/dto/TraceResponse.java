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
        private String id;
        private String name;
        private String label;

        public NodeDTO(String id, String name, String label) {
            this.id = id;
            this.name = name;
            this.label = label;
        }

        public String getId() { return id; }
        public String getName() { return name; }
        public String getLabel() { return label; }

        public void setId(String id) { this.id = id; }
        public void setName(String name) { this.name = name; }
        public void setLabel(String label) { this.label = label; }
    }

    public static class LinkDTO {
        private String source;
        private String target;
        private String type;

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
