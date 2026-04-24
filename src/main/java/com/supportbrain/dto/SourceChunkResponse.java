package com.supportbrain.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SourceChunkResponse {
    private UUID chunkId;
    private String chunkText;
    private String sourceType;
    private String sourceFile;
    private Double score;
}
