package com.mathzy.service;

import com.mathzy.dto.PageResultDTO;
import com.mathzy.dto.SearchResultDTO;
import com.mathzy.repository.neo4j.ConceptRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GraphService {

    private final ConceptRepository conceptRepository;

    public GraphService(ConceptRepository conceptRepository) {
        this.conceptRepository = conceptRepository;
    }

    public PageResultDTO<SearchResultDTO> search(String keyword, int page, int pageSize) {
        if (page < 1) page = 1;
        if (pageSize < 1) pageSize = 5;

        long skip = (long) (page - 1) * pageSize;

        long total = conceptRepository.countByKeyword(keyword);
        List<SearchResultDTO> items = conceptRepository.searchByKeywordPaged(keyword, skip, pageSize);

        return new PageResultDTO<>(total, items);
    }
}
