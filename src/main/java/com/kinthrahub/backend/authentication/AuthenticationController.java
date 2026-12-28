package com.kinthrahub.backend.authentication;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.kinthrahub.backend.authentication.dto.LoginRequestDTO;
import com.kinthrahub.backend.authentication.dto.LoginResponseDTO;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/authentication")
public class AuthenticationController {
	private AuthenticationService authenticationService;
	
	public AuthenticationController(AuthenticationService authenticationService) {
		this.authenticationService = authenticationService;
	}
	
	
	@PostMapping("/login")
	public LoginResponseDTO login(@RequestBody @Valid LoginRequestDTO request) {
		return authenticationService.login(request);
	}
	
//	password encoder for testing purpose
	
//	@GetMapping("/encode")
//	public String password() {
//		String str  = new BCryptPasswordEncoder().encode("");
//		return str;
//	}
	
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @org.springframework.web.bind.annotation.RequestHeader(HttpHeaders.AUTHORIZATION)
            String authHeader) {

        String token = authHeader.substring("Bearer ".length());

        authenticationService.logout(token);

        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
