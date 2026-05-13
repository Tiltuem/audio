package org.example.audio.audio;

import org.springframework.core.io.Resource;

public record StoredAudio(AudioFile audioFile, Resource resource) {
}
