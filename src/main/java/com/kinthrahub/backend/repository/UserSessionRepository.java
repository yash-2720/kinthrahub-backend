package com.kinthrahub.backend.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.kinthrahub.backend.entity.UserSession;

public interface UserSessionRepository extends JpaRepository<UserSession, String>{
	
	Optional<UserSession> findByApplicationUserUserId(String userId);
}
