package com.orbit.learn;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SessionRepo extends JpaRepository<UserSession, String> {}
