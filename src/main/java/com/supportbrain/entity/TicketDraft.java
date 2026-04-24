package com.supportbrain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "ticket_drafts", indexes = {
    @Index(name = "idx_drafts_account", columnList = "account_id"),
    @Index(name = "idx_drafts_created", columnList = "created_at")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TicketDraft {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID accountId;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String ticketBody;

    @Column(columnDefinition = "TEXT")
    private String draftText;

    @Column(columnDefinition = "TEXT")
    private String finalText;

    @Column(length = 10)
    private String confidence;  // HIGH, MEDIUM, LOW

    @Column
    private Double topScore;

    @Column(length = 10)
    private String feedback;  // ACCEPTED, EDITED, REJECTED

    @Column
    private Integer tokensUsed;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}
