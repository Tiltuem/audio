package org.example.audio.result;

import java.util.List;

import org.example.audio.user.AppUser;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TestResultRepository extends JpaRepository<TestResult, Long> {

    @EntityGraph(attributePaths = {"audioFile", "user"})
    List<TestResult> findByUserOrderByTestedAtDesc(AppUser user);
}
