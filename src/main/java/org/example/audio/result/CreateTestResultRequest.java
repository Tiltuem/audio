package org.example.audio.result;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateTestResultRequest(
        @NotNull Long audioFileId,
        @Min(0) @Max(5) int rating,
        @NotBlank @Size(max = 1000) String equipmentConfig) {
}
