package com.assembly.cplmodule.entity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;


@Entity
@Getter
@Setter
    public class Paper {
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        private String title;
        private String paperType;
        private Long departmentId;

        @Enumerated(EnumType.STRING)
        private PaperStatus status;

        private LocalDateTime createdAt;
    private String remarks;
    private java.time.LocalDate layingDate;
    private String fileName;
    }

