package org.example.audio.audio;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import javax.sound.sampled.AudioFileFormat;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class SyntheticAudioInitializer implements ApplicationRunner {

    private static final int SAMPLE_RATE = 44_100;
    private static final int DURATION_SECONDS = 2;

    private final AudioStorageService audioStorage;

    public SyntheticAudioInitializer(AudioStorageService audioStorage) {
        this.audioStorage = audioStorage;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        Files.createDirectories(audioStorage.storageDir());
        for (SyntheticTone tone : tones()) {
            Path path = audioStorage.storageDir().resolve(tone.filename());
            if (!Files.exists(path)) {
                writeTone(path, tone.frequencyHz());
            }
            audioStorage.saveSynthetic(tone.name(), tone.filename(), Files.size(path));
        }
    }

    private static List<SyntheticTone> tones() {
        return List.of(
                new SyntheticTone("Low frequency test 250 Hz", "synthetic-250hz.wav", 250),
                new SyntheticTone("Mid frequency test 1000 Hz", "synthetic-1000hz.wav", 1_000),
                new SyntheticTone("High frequency test 4000 Hz", "synthetic-4000hz.wav", 4_000));
    }

    private static void writeTone(Path path, int frequencyHz) throws IOException {
        int samples = SAMPLE_RATE * DURATION_SECONDS;
        byte[] data = new byte[samples * 2];

        for (int sample = 0; sample < samples; sample++) {
            double angle = 2.0 * Math.PI * sample * frequencyHz / SAMPLE_RATE;
            short value = (short) (Math.sin(angle) * Short.MAX_VALUE * 0.6);
            data[sample * 2] = (byte) (value & 0xff);
            data[sample * 2 + 1] = (byte) ((value >> 8) & 0xff);
        }

        AudioFormat format = new AudioFormat(SAMPLE_RATE, 16, 1, true, false);
        try (AudioInputStream stream = new AudioInputStream(new ByteArrayInputStream(data), format, samples)) {
            AudioSystem.write(stream, AudioFileFormat.Type.WAVE, path.toFile());
        }
    }

    private record SyntheticTone(String name, String filename, int frequencyHz) {
    }
}
