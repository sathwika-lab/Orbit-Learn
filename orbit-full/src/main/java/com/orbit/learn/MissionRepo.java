package com.orbit.learn;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MissionRepo extends JpaRepository<Mission, Long> {
    List<Mission> findByUserIdOrderByIdAsc(Long userId);
    Optional<Mission> findByIdAndUserId(Long id, Long userId);
    Optional<Mission> findByUserIdAndTopicKey(Long userId, String topicKey);
    Optional<Mission> findByUserIdAndTitle(Long userId, String title);
    long countByUserId(Long userId);
}
