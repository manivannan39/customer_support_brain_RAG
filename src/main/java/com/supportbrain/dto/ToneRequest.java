package com.supportbrain.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ToneRequest {
    @NotBlank(message = "Tone prompt cannot be blank")
    private String tonePrompt;

    private String companyName;
}
