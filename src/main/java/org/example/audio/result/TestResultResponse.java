package org.example.audio.result;

import java.time.Instant;

public record TestResultResponse(
        Long id,
        Long userId,
        String username,
        Long audioFileId,
        String audioFileName,
        int rating,
        String equipmentConfig,
        Instant testedAt) {

    public static TestResultResponse from(TestResult result) {
        return new TestResultResponse(
                result.getId(),
                result.getUser().getId(),
                result.getUser().getUsername(),
                result.getAudioFile().getId(),
                result.getAudioFile().getName(),
                result.getRating(),
                result.getEquipmentConfig(),
                result.getTestedAt());
    }
}
