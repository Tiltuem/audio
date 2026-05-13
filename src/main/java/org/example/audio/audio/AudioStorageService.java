package org.example.audio.audio;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AudioStorageService {

    private static final Set<String> SUPPORTED_EXTENSIONS = Set.of("wav", "mp3", "ogg");

    private final Path storageDir;
    private final AudioFileRepository audioFiles;

    public AudioStorageService(@Value("${app.audio.storage-dir:storage/audio}") Path storageDir,
                               AudioFileRepository audioFiles) {
        this.storageDir = storageDir;
        this.audioFiles = audioFiles;
    }

    public List<AudioFileResponse> list() {
        return audioFiles.findAllByOrderByCreatedAtDesc().stream()
                .map(AudioFileResponse::from)
                .toList();
    }

    public AudioFile saveUpload(MultipartFile file, String displayName) {
        if (file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Audio file is empty");
        }

        String originalName = StringUtils.cleanPath(file.getOriginalFilename() == null ? "audio" : file.getOriginalFilename());
        String extension = extensionOf(originalName);
        if (!SUPPORTED_EXTENSIONS.contains(extension)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Supported formats: wav, mp3, ogg");
        }

        String storedFilename = UUID.randomUUID() + "." + extension;
        Path target = storageDir.resolve(storedFilename).normalize();

        try {
            Files.createDirectories(storageDir);
            try (InputStream input = file.getInputStream()) {
                Files.copy(input, target);
            }
        } catch (IOException exception) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to save audio file", exception);
        }

        String name = displayName == null || displayName.isBlank() ? originalName : displayName.trim();
        String contentType = file.getContentType() == null ? "application/octet-stream" : file.getContentType();
        return audioFiles.save(new AudioFile(name, storedFilename, contentType, file.getSize(), false));
    }

    public StoredAudio load(Long id) {
        AudioFile audioFile = audioFiles.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Audio file not found"));
        Path path = storageDir.resolve(audioFile.getStoredFilename()).normalize();

        try {
            Resource resource = new UrlResource(path.toUri());
            if (!resource.exists() || !resource.isReadable()) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Audio content not found");
            }
            return new StoredAudio(audioFile, resource);
        } catch (IOException exception) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to read audio file", exception);
        }
    }

    public AudioFile requireAudioFile(Long id) {
        return audioFiles.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Audio file not found"));
    }

    public Path storageDir() {
        return storageDir;
    }

    public AudioFile saveSynthetic(String name, String storedFilename, long sizeBytes) {
        return audioFiles.findByStoredFilename(storedFilename)
                .orElseGet(() -> audioFiles.save(new AudioFile(name, storedFilename, "audio/wav", sizeBytes, true)));
    }

    private static String extensionOf(String filename) {
        int dotIndex = filename.lastIndexOf('.');
        if (dotIndex < 0 || dotIndex == filename.length() - 1) {
            return "";
        }
        return filename.substring(dotIndex + 1).toLowerCase(Locale.ROOT);
    }
}
