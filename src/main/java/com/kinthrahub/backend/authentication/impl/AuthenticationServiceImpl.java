package com.kinthrahub.backend.authentication.impl;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.UUID;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.kinthrahub.backend.authentication.AuthenticationService;
import com.kinthrahub.backend.authentication.dto.LoginRequestDTO;
import com.kinthrahub.backend.authentication.dto.LoginResponseDTO;
import com.kinthrahub.backend.entity.ApplicationUser;
import com.kinthrahub.backend.entity.UserSession;
import com.kinthrahub.backend.exception.BusinessValidationException;
import com.kinthrahub.backend.repository.ApplicationUserRepository;
import com.kinthrahub.backend.repository.UserSessionRepository;
import com.kinthrahub.backend.security.CustomUserDetails;
import com.kinthrahub.backend.security.jwt.JwtService;

@Service
public class AuthenticationServiceImpl implements AuthenticationService {

	private final AuthenticationManager authenticationManager;
	private final JwtService jwtService;
	
	private final UserSessionRepository userSessionRepository;
	private final ApplicationUserRepository applicationUserRepository;
	
	

	public AuthenticationServiceImpl(AuthenticationManager authenticationManager,
			JwtService jwtService, UserSessionRepository userSessionRepository,
			ApplicationUserRepository applicationUserRepository) {
		this.authenticationManager = authenticationManager;
		this.jwtService = jwtService;
		this.userSessionRepository = userSessionRepository;
		this.applicationUserRepository = applicationUserRepository;
	}

	@Override
	@Transactional
	public LoginResponseDTO login(LoginRequestDTO request) {
		Authentication authentication = authenticationManager
				.authenticate(new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));
		CustomUserDetails user = (CustomUserDetails) authentication.getPrincipal();

		ApplicationUser applicationUser = applicationUserRepository
		        .findByUserIdForUpdate(user.getUserId())
		        .orElseThrow(() -> new UsernameNotFoundException("User not found"));
		
		if (!applicationUser.isActive()) {
		    throw new BusinessValidationException("Your account is inactive. Please contact the administrator.");
		}

		Optional<UserSession> existingSession =
		        userSessionRepository.findByApplicationUserUserId(applicationUser.getUserId());
		
		if (existingSession.isPresent()) {

		    UserSession userSession = existingSession.get();

		    if (userSession.isActive() &&
		            userSession.getExpiresOn().isAfter(LocalDateTime.now())) {

		        throw new BusinessValidationException(
		                "You are already logged in on another device or browser."
		        );
		    }
		}
		
//		UserSession userSession = existingSession.orElseGet(UserSession::new);
//
//		String sessionId = UUID.randomUUID().toString();
		if (existingSession.isPresent()) {
		    userSessionRepository.delete(existingSession.get());
		    userSessionRepository.flush();
		}

		// Create a new session with a new session ID
		UserSession userSession = new UserSession();
		String sessionId = UUID.randomUUID().toString();

		userSession.setSessionId(sessionId);
		userSession.setApplicationUser(applicationUser);
		userSession.setExpiresOn(
		        LocalDateTime.now().plus(
		                jwtService.getJwtExpiration(),
		                ChronoUnit.MILLIS
		        )
		);
		userSession.setActive(true);

		userSessionRepository.save(userSession);
		
		String employeeName = applicationUser.getEmployee().getEmployeeName();

		String token = jwtService.generateToken(user, sessionId, employeeName);

		LoginResponseDTO response = new LoginResponseDTO();
		response.setToken(token);

		return response;

	}
	
	@Override
	@Transactional
	public void logout(String token) {

	    String sessionId = jwtService.extractSessionId(token);

	    Optional<UserSession> userSessionOptional =
	            userSessionRepository.findById(sessionId);

	    if (userSessionOptional.isPresent()) {

	        UserSession userSession = userSessionOptional.get();

	        userSession.setActive(false);

	        userSessionRepository.save(userSession);
	    }
	}
}