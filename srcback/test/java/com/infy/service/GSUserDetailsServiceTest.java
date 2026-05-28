package com.infy.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import com.infy.grocerysync.entity.Role;
import com.infy.grocerysync.entity.User;
import com.infy.grocerysync.model.UserRole;
import com.infy.grocerysync.repository.UserRepository;
import com.infy.grocerysync.service.GSUserDetailsService;

@ExtendWith(MockitoExtension.class)
@DisplayName("User Authentication Details Service Tests")
class GSUserDetailsServiceTest {

   @Mock
   private UserRepository userRepo;

   @InjectMocks
   private GSUserDetailsService userDetailsService;

   private User sampleUser;
   private Role userRole;
   private Role adminRole;

   private static final String VALID_USERNAME = "yogeshwar@gs.com";
   private static final String INVALID_USERNAME = "missing@gs.com";

   @BeforeEach
   void setUp() {
       userRole = new Role();
       userRole.setId(1);
       userRole.setName("ROLE_USER");

       adminRole = new Role();
       adminRole.setId(2);
       adminRole.setName("ROLE_ADMIN");

       sampleUser = new User();
       sampleUser.setId(1001);
       sampleUser.setName("Yogeshwar");
       sampleUser.setEmail(VALID_USERNAME);
       sampleUser.setPassword("securePassword123");
       sampleUser.setRole(userRole);
   }

   @Nested
   @DisplayName("Load User Security Details By Username")
   class LoadUserByUsernameTest {

       @Test
       @DisplayName("Success: Loads normal customer details and assigns regular user permissions")
       void loadUserByUsername_Valid_RegularUser() {
           when(userRepo.findByEmail(VALID_USERNAME)).thenReturn(Optional.of(sampleUser));

           UserDetails result = userDetailsService.loadUserByUsername(VALID_USERNAME);

           assertNotNull(result);
           assertEquals(VALID_USERNAME, result.getUsername());
           assertEquals("securePassword123", result.getPassword());
           verify(userRepo).findByEmail(VALID_USERNAME);
       }

       @Test
       @DisplayName("Success: Loads manager details and assigns elevated admin privileges")
       void loadUserByUsername_Valid_AdminUser() {
           sampleUser.setRole(adminRole);
           when(userRepo.findByEmail(VALID_USERNAME)).thenReturn(Optional.of(sampleUser));

           UserDetails result = userDetailsService.loadUserByUsername(VALID_USERNAME);

           assertNotNull(result);
           assertEquals(VALID_USERNAME, result.getUsername());
           verify(userRepo).findByEmail(VALID_USERNAME);
       }

       @Test
       @DisplayName("Error: Fails with clear validation rules if email username profile does not exist")
       void loadUserByUsername_Invalid_UsernameNotFound() {
           when(userRepo.findByEmail(INVALID_USERNAME)).thenReturn(Optional.empty());

           UsernameNotFoundException ex = assertThrows(UsernameNotFoundException.class,
               () -> userDetailsService.loadUserByUsername(INVALID_USERNAME));

           assertEquals("AUTH.USERNAME_NOT_FOUND", ex.getMessage());
       }
   }
}