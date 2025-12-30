package com.mathzy.repository.neo4j;

import com.mathzy.dto.SearchResultDTO;
import com.mathzy.entity.neo4j.ConceptEntity;
import org.springframework.data.neo4j.repository.query.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ConceptRepository extends Repository<ConceptEntity, Long> {

    @Query("""
        MATCH (n:Concept)
        WHERE n.name CONTAINS $keyword
        RETURN n.name AS name,
               n.formula AS formula,
               n.desc AS desc,
               n.video_link AS videoLink
        SKIP $skip
        LIMIT $limit
    """)
    List<SearchResultDTO> searchByKeywordPaged(
            @Param("keyword") String keyword,
            @Param("skip") long skip,
            @Param("limit") long limit
    );

    @Query("""
        MATCH (n:Concept)
        WHERE n.name CONTAINS $keyword 
        RETURN count(n)
    """)
    long countByKeyword(@Param("keyword") String keyword);
}


