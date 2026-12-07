package com.assembly.cplmodule.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

    @Entity
    @Getter
    @Setter
    public class PaperHistory {
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        private Long paperId;

        @Enumerated(EnumType.STRING)
        private PaperStatus oldStatus;

        @Enumerated(EnumType.STRING)
        private PaperStatus newStatus;

        private String remarks;
        private LocalDateTime changedAt;
    }

