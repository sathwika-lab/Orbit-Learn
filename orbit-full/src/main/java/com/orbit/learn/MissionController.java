package com.orbit.learn;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/missions")
public class MissionController {

    public record MissionIn(@NotBlank @Size(max = 200) String title,
                            @Size(max = 1000) String description,
                            @Size(max = 5000) String solution,
                            Boolean done,
                            @Size(max = 80) String category,
                            @Size(max = 100) String topicKey) {}

    private final MissionRepo repo;

    public MissionController(MissionRepo repo) {
        this.repo = repo;
    }

    @GetMapping
    public List<Mission> list(HttpServletRequest r) {
        long uid = AuthInterceptor.uid(r);
        seedMissingRoadmapTopics(uid);
        return repo.findByUserIdOrderByIdAsc(uid);
    }

    /** Adds new roadmap topics to accounts created with older Orbit versions without duplicating them. */
    private void seedMissingRoadmapTopics(long uid) {
        for (DefaultMissions.Seed seed : DefaultMissions.ALL) {
            if (repo.findByUserIdAndTopicKey(uid, seed.key()).isPresent()) continue;
            Mission existing = repo.findByUserIdAndTitle(uid, seed.title()).orElse(null);
            if (existing != null) {
                existing.category = seed.category();
                existing.topicKey = seed.key();
                if (existing.solution == null || existing.solution.isBlank()) existing.solution = seed.solution();
                repo.save(existing);
                continue;
            }
            if (repo.countByUserId(uid) >= 200) break;
            Mission m = new Mission();
            m.userId = uid; m.category = seed.category(); m.topicKey = seed.key();
            m.title = seed.title(); m.description = seed.description(); m.solution = seed.solution();
            repo.save(m);
        }
    }

    @PostMapping
    public Mission add(@Valid @RequestBody MissionIn in, HttpServletRequest r) {
        long uid = AuthInterceptor.uid(r);
        if (repo.countByUserId(uid) >= 200) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Mission limit reached (200).");
        }
        Mission m = new Mission();
        m.userId = uid;
        apply(m, in);
        return repo.save(m);
    }

    @PutMapping("/{id}")
    public Mission update(@PathVariable Long id, @Valid @RequestBody MissionIn in, HttpServletRequest r) {
        Mission m = repo.findByIdAndUserId(id, AuthInterceptor.uid(r))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        apply(m, in);
        return repo.save(m);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id, HttpServletRequest r) {
        Mission m = repo.findByIdAndUserId(id, AuthInterceptor.uid(r))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        repo.delete(m);
    }

    private void apply(Mission m, MissionIn in) {
        m.title = in.title().trim();
        m.category = in.category() == null || in.category().isBlank() ? "My Missions" : in.category().trim();
        m.topicKey = in.topicKey() == null || in.topicKey().isBlank() ? null : in.topicKey().trim();
        m.description = in.description() == null ? "" : in.description().trim();
        m.solution = in.solution() == null ? "" : in.solution();
        if (in.done() != null) m.done = in.done();
    }
}
