package com.mathzy.dto;

public class SearchResultDTO {
    private String name;
    private String formula;
    private String desc;
    private String videoLink;

    public SearchResultDTO(String name, String formula, String desc, String videoLink) {
        this.name = name;
        this.formula = formula;
        this.desc = desc;
        this.videoLink = videoLink;
    }

    public String getName() { return name; }
    public String getFormula() { return formula; }
    public String getDesc() { return desc; }
    public String getVideoLink() { return videoLink; }
}
