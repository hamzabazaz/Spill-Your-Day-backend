package com.YourDay.Spill.jwt.service.auth;

import com.YourDay.Spill.dto.SignupRequest;
import com.YourDay.Spill.dto.UserDTO;

public interface AuthService {
	
	UserDTO signupUser(SignupRequest signupRequest);
	boolean hasUserWithEmail(String email);

}
