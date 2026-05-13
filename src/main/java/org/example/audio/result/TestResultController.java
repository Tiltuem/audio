package org.example.audio.result;

import java.security.Principal;
import java.util.List;

import org.example.audio.audio.AudioFile;
import org.example.audio.audio.AudioStorageService;
import org.example.audio.user.AppUser;
import org.example.audio.user.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/results")
public class TestResultController {

    private final TestResultRepository results;
    private final UserRepository users;
    private final AudioStorageService audioStorage;

    public TestResultController(TestResultRepository results,
                                UserRepository users,
                                AudioStorageService audioStorage) {
        this.results = results;
        this.users = users;
        this.audioStorage = audioStorage;
    }

    @GetMapping
    public List<TestResultResponse> listMine(Principal principal) {
        AppUser user = currentUser(principal);
        return results.findByUserOrderByTestedAtDesc(user).stream()
                .map(TestResultResponse::from)
                .toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TestResultResponse create(@Valid @RequestBody CreateTestResultRequest request, Principal principal) {
        AppUser user = currentUser(principal);
        AudioFile audioFile = audioStorage.requireAudioFile(request.audioFileId());
        TestResult result = results.save(new TestResult(
                user,
                audioFile,
                request.rating(),
                request.equipmentConfig().trim()));
        return TestResultResponse.from(result);
    }

    private AppUser currentUser(Principal principal) {
        return users.findByUsername(principal.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
    }
}
