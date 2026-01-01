package com.mathzy.controller;

import com.mathzy.dto.TraceResponse;
import com.mathzy.service.TraceService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class TraceController {

    private final TraceService traceService;

    public TraceController(TraceService traceService) {
        this.traceService = traceService;
    }

    // 兼容旧接口（仍可用）
    @GetMapping("/trace")
    public TraceResponse trace(@RequestParam("concept") String concept) {
        return traceService.tracePath(concept);
    }

    // ✅ 新接口：按筛选项返回图谱
    @GetMapping("/graph")
    public TraceResponse graph(
            @RequestParam(value = "subject", required = false) String subject,
            @RequestParam(value = "chapter", required = false) String chapter,
            @RequestParam(value = "section", required = false) String section,
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "layers", defaultValue = "3") int layers,
            @RequestParam(value = "direction", defaultValue = "both") String direction,
            @RequestParam(value = "includeHierarchy", defaultValue = "true") boolean includeHierarchy
    ) {
        return traceService.queryGraph(subject, chapter, section, keyword, layers, direction, includeHierarchy);
    }
}
