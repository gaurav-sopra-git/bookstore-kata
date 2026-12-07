package com.kata.bookstore.security;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

import com.kata.bookstore.entity.User;
import com.kata.bookstore.repository.UserRepository;


@Component
public class CustomUserDetailsService implements UserDetailsService{
	
	private final UserRepository userRepository;
	
	public CustomUserDetailsService(UserRepository userRepository) {
		this.userRepository=userRepository;
		
	}

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		User userEntity = userRepository.findByEmail(username)
				.orElseThrow(() -> new UsernameNotFoundException("User not found with email "+username));
		
		return new CustomUserDetails(userEntity);
	}

}
