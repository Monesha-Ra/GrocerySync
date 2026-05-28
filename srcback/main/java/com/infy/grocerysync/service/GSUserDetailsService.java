package com.infy.grocerysync.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.infy.grocerysync.entity.User;
import com.infy.grocerysync.model.GSUserDetails;
import com.infy.grocerysync.model.UserRole;
import com.infy.grocerysync.repository.UserRepository;

@Service
public class GSUserDetailsService implements UserDetailsService {

	@Autowired
	private UserRepository userRepo;

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		User user = userRepo.findByEmail(username)
				.orElseThrow(() -> new UsernameNotFoundException("AUTH.USERNAME_NOT_FOUND"));
		return new GSUserDetails(user.getId(),user.getName(), user.getEmail(), user.getPassword(),
				user.getRole().getName().equals("ROLE_ADMIN") ? UserRole.ADMIN : UserRole.USER);
	}

}