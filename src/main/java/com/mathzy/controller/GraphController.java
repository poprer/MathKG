package com.mathzy.controller;

import com.mathzy.dto.PageResultDTO;
import com.mathzy.dto.SearchResultDTO;
import com.mathzy.service.GraphService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class GraphController {

    private final GraphService graphService;

    public GraphController(GraphService graphService) {
        this.graphService = graphService;
    }

    @GetMapping("/search")
    public PageResultDTO<SearchResultDTO> search(
            @RequestParam("keyword") String keyword,
            @RequestParam(value = "page", defaultValue = "1") int page,
            @RequestParam(value = "pageSize", defaultValue = "5") int pageSize
    ) {
        return graphService.search(keyword, page, pageSize);
    }
}
