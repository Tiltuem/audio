package org.example.audio.result;

import java.time.Instant;

import org.example.audio.audio.AudioFile;
import org.example.audio.user.AppUser;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "test_results")
public class TestResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private AppUser user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "audio_file_id", nullable = false)
    private AudioFile audioFile;

    @Column(nullable = false)
    private int rating;

    @Column(nullable = false, length = 1000)
    private String equipmentConfig;

    @Column(nullable = false)
    private Instant testedAt;

    protected TestResult() {
    }

    public TestResult(AppUser user, AudioFile audioFile, int rating, String equipmentConfig) {
        this.user = user;
        this.audioFile = audioFile;
        this.rating = rating;
        this.equipmentConfig = equipmentConfig;
        this.testedAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public AppUser getUser() {
        return user;
    }

    public AudioFile getAudioFile() {
        return audioFile;
    }

    public int getRating() {
        return rating;
    }

    public String getEquipmentConfig() {
        return equipmentConfig;
    }

    public Instant getTestedAt() {
        return testedAt;
    }
}
