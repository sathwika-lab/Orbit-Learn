package com.orbit.learn;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MicRepo extends JpaRepository<MicAttempt, Long> {
    List<MicAttempt> findTop20ByUserIdOrderByIdDesc(Long userId);

    @Query("select avg(m.score) from MicAttempt m where m.userId = :u")
    Double average(@Param("u") Long userId);
}
