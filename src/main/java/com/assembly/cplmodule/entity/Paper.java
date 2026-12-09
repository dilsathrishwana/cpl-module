package com.assembly.cplmodule.entity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;
import java.io.Serializable;

@Entity
@Getter
@Setter
public class Paper implements Serializable {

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

