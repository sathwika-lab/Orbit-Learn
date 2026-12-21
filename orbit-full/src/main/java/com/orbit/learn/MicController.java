package com.orbit.learn;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class MicController {

    public record AttemptIn(@NotBlank @Size(max = 300) String sentence, @Min(0) @Max(100) int score) {}

    private final MicRepo repo;

    public MicController(MicRepo repo) {
        this.repo = repo;
    }

    @GetMapping("/api/mic")
    public Map<String, Object> history(HttpServletRequest r) {
        long uid = AuthInterceptor.uid(r);
        Double avg = repo.average(uid);
        return Map.of("average", avg == null ? 0 : Math.round(avg), "attempts", repo.findTop20ByUserIdOrderByIdDesc(uid));
    }

    @PostMapping("/api/mic")
    public Map<String, String> save(@Valid @RequestBody AttemptIn in, HttpServletRequest r) {
        MicAttempt a = new MicAttempt();
        a.userId = AuthInterceptor.uid(r);
        a.sentence = in.sentence();
        a.score = in.score();
        repo.save(a);
        return Map.of("status", "saved");
    }
}
