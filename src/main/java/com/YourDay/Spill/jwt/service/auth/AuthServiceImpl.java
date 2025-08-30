package com.YourDay.Spill.jwt.service.auth;

import java.util.Optional;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.YourDay.Spill.dto.SignupRequest;
import com.YourDay.Spill.dto.UserDTO;
import com.YourDay.Spill.entities.User;
import com.YourDay.Spill.enums.UserRole;
import com.YourDay.Spill.repositories.UserRepository;

import jakarta.annotation.PostConstruct;
@Service
public class AuthServiceImpl implements AuthService {
private final UserRepository userRepository;
	
	public AuthServiceImpl(UserRepository userRepository) {
		this.userRepository=userRepository;
	}
	
	@PostConstruct
	public void createAdminAccount() {
		Optional<User> optionalUser=userRepository.findByUserRole(UserRole.ADMIN);
		if(optionalUser.isEmpty()) {
			User user=new User();
			user.setEmail("admin@test.com");
			user.setName("admin");
			user.setPassword(new BCryptPasswordEncoder().encode("admin"));
			user.setUserRole(UserRole.ADMIN);
			userRepository.save(user);
			System.out.println("Admin account created successfully");
		}else {
			System.out.println("Admin account already exist!");
		}
	}
	
	@Override
	public UserDTO signupUser(SignupRequest signupRequest) {
		User user=new User();
		user.setEmail(signupRequest.getEmail());
		user.setName(signupRequest.getName());
		user.setPassword(new BCryptPasswordEncoder().encode(signupRequest.getPassword()));
		user.setUserRole(UserRole.FRIEND);
		User createdUser=userRepository.save(user);
		
		return createdUser.getUserDto();
	}
	
	@Override
	public boolean hasUserWithEmail(String email) {
		return userRepository.findFirstByEmail(email).isPresent();
	}
	

}
