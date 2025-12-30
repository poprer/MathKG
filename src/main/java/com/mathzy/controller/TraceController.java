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

    @GetMapping("/trace")
    public TraceResponse trace(@RequestParam("concept") String concept) {
        return traceService.tracePath(concept);
    }
}
