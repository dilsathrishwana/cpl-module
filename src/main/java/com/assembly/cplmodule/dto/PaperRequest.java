package com.assembly.cplmodule.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record PaperRequest(
        @NotBlank String title,
        @NotBlank String paperType,
        @NotNull Long departmentId) {
}