package com.kinthrahub.backend.security.jwt;

import java.util.Date;
import java.util.HexFormat;
import java.util.function.Function;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {

	@Value("${jwt.secret}")
	private String jwtSecret;

	@Value("${jwt.expiration}")
	private Long jwtExpiration;

	private SecretKey getSigningKey() {
		byte[] keyBytes = HexFormat.of().parseHex(jwtSecret);
		return Keys.hmacShaKeyFor(keyBytes);
	}

	public String generateToken(UserDetails userDetails, String sessionId, String employeeName ) {

		Date now = new Date();

		String role = userDetails.getAuthorities().stream().findFirst().map(authority -> authority.getAuthority())
				.orElseThrow(() -> new IllegalStateException("User role not found"));

		return Jwts.builder().subject(userDetails.getUsername()).claim("role", role).claim("name", employeeName).claim("sessionId", sessionId).issuedAt(now)
				.expiration(new Date(now.getTime() + jwtExpiration)).signWith(getSigningKey()).compact();
	}

	private Claims extractAllClaims(String token) {

		return Jwts.parser().verifyWith(getSigningKey()).build().parseSignedClaims(token).getPayload();
	}

	private <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {

		Claims claims = extractAllClaims(token);

		return claimsResolver.apply(claims);
	}

	public String extractUsername(String token) {
		return extractClaim(token, Claims::getSubject);
	}
	
	public String extractRole(String token) {
	    return extractClaim(token, claims -> claims.get("role", String.class));
	}
	
	public String extractSessionId(String token) {
	    return extractClaim(token, claims -> claims.get("sessionId", String.class));
	}

	public Date extractExpiration(String token) {
		return extractClaim(token, Claims::getExpiration);
	}

	private boolean isTokenExpired(String token) {
		return extractExpiration(token).before(new Date());
	}

	public boolean isTokenValid(String token, UserDetails userDetails) {

		String username = extractUsername(token);
		return ((username.equals(userDetails.getUsername())) && !isTokenExpired(token));

	}
	public Long getJwtExpiration() {
	    return jwtExpiration;
	}
}
