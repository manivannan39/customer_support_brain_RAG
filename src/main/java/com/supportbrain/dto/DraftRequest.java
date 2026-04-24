package com.supportbrain.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DraftRequest {
    @NotBlank(message = "Ticket body cannot be blank")
    private String ticketBody;

    private UUID ticketId;
}
