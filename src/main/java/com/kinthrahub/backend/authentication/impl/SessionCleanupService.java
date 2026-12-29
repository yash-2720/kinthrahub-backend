package com.kinthrahub.backend.authentication.impl;

import java.time.LocalDateTime;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.kinthrahub.backend.repository.UserSessionRepository;

@Service
public class SessionCleanupService {

    private final UserSessionRepository userSessionRepository;

    public SessionCleanupService(UserSessionRepository userSessionRepository) {
        this.userSessionRepository = userSessionRepository;
    }

    @Scheduled(fixedRate = 60000)
    public void deactivateExpiredSessions() {

        int updatedCount = userSessionRepository
                .deactivateExpiredSessions(LocalDateTime.now());

        if (updatedCount > 0) {
            System.out.println(
                    updatedCount + " expired sessions deactivated."
            );
        }
    }
}