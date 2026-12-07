package com.kata.bookstore.security;

import java.util.Collection;
import java.util.List;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.kata.bookstore.entity.User;


public class CustomUserDetails implements UserDetails{
	
	private static final long serialVersionUID = 5863269794176469449L;
	private final User user;

	
	public CustomUserDetails(User user) {
        this.user = user;
    }

	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
		return List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()));
	}

	@Override
	public String getPassword() {
		return user.getPassword();
	}

	@Override
	public String getUsername() {
		return user.getEmail();
	}
	
	public String getName() {
	    return user.getName();
	}

	public User getUser() {
	    return user;
	}
}
