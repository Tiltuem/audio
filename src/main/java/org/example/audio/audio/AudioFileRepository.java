package org.example.audio.audio;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AudioFileRepository extends JpaRepository<AudioFile, Long> {

    List<AudioFile> findAllByOrderByCreatedAtDesc();

    Optional<AudioFile> findByStoredFilename(String storedFilename);
}
