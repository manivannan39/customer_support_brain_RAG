package com.supportbrain.dto;

import com.supportbrain.entity.KnowledgeChunk;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ScoredChunk {
    private KnowledgeChunk chunk;
    private Double score;
}
