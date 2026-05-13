package org.example.audio.audio;

import java.util.List;

import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/audio")
public class AudioController {

    private final AudioStorageService audioStorage;

    public AudioController(AudioStorageService audioStorage) {
        this.audioStorage = audioStorage;
    }

    @GetMapping
    public List<AudioFileResponse> list() {
        return audioStorage.list();
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public AudioFileResponse upload(@RequestParam MultipartFile file,
                                    @RequestParam(required = false) String name) {
        return AudioFileResponse.from(audioStorage.saveUpload(file, name));
    }

    @GetMapping("/{id}/content")
    public ResponseEntity<Resource> content(@PathVariable Long id) {
        StoredAudio storedAudio = audioStorage.load(id);
        AudioFile audioFile = storedAudio.audioFile();

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(audioFile.getContentType()))
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + audioFile.getName() + "\"")
                .body(storedAudio.resource());
    }
}
