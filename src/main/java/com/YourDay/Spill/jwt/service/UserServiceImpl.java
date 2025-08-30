package com.YourDay.Spill.jwt.service;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.YourDay.Spill.repositories.UserRepository;


@Service
public class UserServiceImpl implements UserService {
	private final UserRepository userRepository ;
	
	public UserServiceImpl(UserRepository userRepository) {
		this.userRepository=userRepository;
	}
	
	@Override
	public UserDetailsService userDetailservice() {
		return new UserDetailsService() {

			@Override
			public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
				// TODO Auto-generated method stub
				return userRepository.findFirstByEmail(username).orElseThrow(()->new UsernameNotFoundException("User not found"));
			}
			
		};
	}
	
}
