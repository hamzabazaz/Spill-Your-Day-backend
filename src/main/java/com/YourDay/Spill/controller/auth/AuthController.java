package com.YourDay.Spill.controller.auth;

import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.YourDay.Spill.dto.AuthenticationRequest;
import com.YourDay.Spill.dto.AuthenticationResponse;
import com.YourDay.Spill.dto.SignupRequest;
import com.YourDay.Spill.dto.UserDTO;
import com.YourDay.Spill.entities.User;
import com.YourDay.Spill.jwt.service.UserService;
import com.YourDay.Spill.jwt.service.auth.AuthService;
import com.YourDay.Spill.repositories.UserRepository;
import com.YourDay.Spill.util.JwtUtil;



@RestController
@RequestMapping("/api/auth")
@CrossOrigin("*")
public class AuthController {
private final AuthService authService;
	
	private final UserRepository userRepository;
	
	private final JwtUtil jwtUtil;
	
	private final UserService userService;
	
	private final AuthenticationManager authenticationManager;
	
	
	
	public AuthController(AuthService authService, UserRepository userRepository, JwtUtil jwtUtil,
			UserService userService, AuthenticationManager authenticationManager) {
		super();
		this.authService = authService;
		this.userRepository = userRepository;
		this.jwtUtil = jwtUtil;
		this.userService = userService;
		this.authenticationManager = authenticationManager;
	}



	@PostMapping("/signup")
	public ResponseEntity<?> signupUser(@RequestBody SignupRequest signupRequest){
		if(authService.hasUserWithEmail(signupRequest.getEmail())) {
			return ResponseEntity.status(HttpStatus.NOT_ACCEPTABLE).body("User already existe with this email");
		}
		UserDTO createdUserDto=authService.signupUser(signupRequest);
		if(createdUserDto==null) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("User not created");
		}
		
		return ResponseEntity.status(HttpStatus.CREATED).body(createdUserDto);
	}
	
	@PostMapping("/login")
	public AuthenticationResponse login(@RequestBody AuthenticationRequest authenticationRequest) {
		try {
			authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(authenticationRequest.getEmail(),authenticationRequest.getPassword()));
		}catch(BadCredentialsException e) {
			throw new BadCredentialsException("Incorrect username or password");
		}
		
		final UserDetails userDetails=userService.userDetailservice().loadUserByUsername(authenticationRequest.getEmail());
		Optional<User> optionalUser=userRepository.findFirstByEmail(authenticationRequest.getEmail());
		final String jwtToken=jwtUtil.generateToken(userDetails);
		AuthenticationResponse authenticationResponse = new AuthenticationResponse();
		if(optionalUser.isPresent()) {
		authenticationResponse.setJwt(jwtToken);
		authenticationResponse.setUserId(optionalUser.get().getId());
		authenticationResponse.setUserRole(optionalUser.get().getUserRole());
		}
		
		return authenticationResponse;
	}
	
	

}
