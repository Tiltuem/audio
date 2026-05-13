package org.example.audio.audio;

import java.time.Instant;

public record AudioFileResponse(
        Long id,
        String name,
        String contentType,
        long sizeBytes,
        boolean synthetic,
        Instant createdAt) {

    public static AudioFileResponse from(AudioFile audioFile) {
        return new AudioFileResponse(
                audioFile.getId(),
                audioFile.getName(),
                audioFile.getContentType(),
                audioFile.getSizeBytes(),
                audioFile.isSynthetic(),
                audioFile.getCreatedAt());
    }
}
