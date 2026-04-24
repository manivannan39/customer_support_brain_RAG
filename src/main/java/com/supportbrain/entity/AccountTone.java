package com.supportbrain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.UUID;

@Entity
@Table(name = "account_tones")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AccountTone {
    @Id
    private UUID accountId;

    @Column(columnDefinition = "TEXT")
    private String tonePrompt;

    @Column
    private String companyName;
}
