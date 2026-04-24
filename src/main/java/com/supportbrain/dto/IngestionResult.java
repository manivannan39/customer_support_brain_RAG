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
public class IngestionResult {
    private UUID documentId;
    private Integer chunkCount;
    private String sourceType;
    private String filename;
}
