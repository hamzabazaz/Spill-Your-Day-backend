package com.YourDay.Spill.util;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import com.YourDay.Spill.entities.User;
import com.YourDay.Spill.repositories.UserRepository;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtUtil {
	
private final UserRepository userRepository;
	
	public JwtUtil(UserRepository userRepository) {
		this.userRepository=userRepository;
	}
	
	public String generateToken(UserDetails userDetails) {
		return generateToken(new HashMap<>(),userDetails);
	}
	
	private String generateToken(Map<String, Object> extraClaims, UserDetails userDetails) {
		return Jwts.builder().setClaims(extraClaims).setSubject(userDetails.getUsername()).
				setIssuedAt(new Date(System.currentTimeMillis())).setExpiration(new Date(System.currentTimeMillis()+1000*60*60*24)).
				signWith(getSigninKey(),SignatureAlgorithm.HS256).compact();
	}

	private Key getSigninKey() {
		byte[] keyBytes=Decoders.BASE64.decode("sdH2p4F9k3Lm7QvRtYwXzAq1c5n8jB0uhamzaaminbazazprojectimplementation");
		return Keys.hmacShaKeyFor(keyBytes);
	}
	
	public boolean isTokenValid(String token, UserDetails userDetails) {
		final String userName=extractUserName(token);
		return (userName.equals(userDetails.getUsername())) && !isTokenExpired(token);
	}
	
	public String extractUserName(String token) {
		return extractClaim(token, Claims::getSubject);
	}
	
	private boolean isTokenExpired(String token) {
		return extractExpiration(token).before(new Date());
	}
	
	private Date extractExpiration(String token) {
		return extractClaim(token, Claims::getExpiration);
	}
	
	private <T> T extractClaim(String token, Function<Claims,T>claimResolvers) {
		final Claims claims=extractAllClaims(token);
		return claimResolvers.apply(claims);
	}
	
	private Claims extractAllClaims(String token) {
	    return Jwts.parserBuilder()
	            .setSigningKey(getSigninKey())
	            .build()
	            .parseClaimsJws(token)
	            .getBody();
	}

	
	public User getLoggedInUser() {
		Authentication authentication=SecurityContextHolder.getContext().getAuthentication();
		if(authentication!=null && authentication.isAuthenticated()) {
			User user=(User) authentication.getPrincipal();
			Optional<User> optionalUser=userRepository.findById(user.getId());
			return optionalUser.orElse(null);
			
		}
		return null;
	}

}
