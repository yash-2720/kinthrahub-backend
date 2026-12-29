package com.kinthrahub.backend.repository;

import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import com.kinthrahub.backend.entity.UserSession;

public interface UserSessionRepository extends JpaRepository<UserSession, String>{
	
	Optional<UserSession> findByApplicationUserUserId(String userId);
	
	@Modifying
	@Transactional
	@Query("""
	    UPDATE UserSession us
	    SET us.isActive = false
	    WHERE us.isActive = true
	    AND us.expiresOn <= :currentTime
	""")
	int deactivateExpiredSessions(
	        @Param("currentTime") LocalDateTime currentTime
	);
}
