
package com.cineverse.backend.identity.service;

import com.cineverse.backend.identity.entity.User;
import com.cineverse.backend.identity.repository.UserRepository;
import com.cineverse.backend.identity.repository.UserRoleRepository;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import com.cineverse.backend.identity.security.CustomUserDetails;

@Service
public class CustomUserDetailsService implements UserDetailsService {

        private final UserRepository userRepository;
        private final UserRoleRepository userRoleRepository;

        public CustomUserDetailsService(
                        UserRepository userRepository,
                        UserRoleRepository userRoleRepository) {

                this.userRepository = userRepository;
                this.userRoleRepository = userRoleRepository;
        }

        @Override
        @Transactional(readOnly = true)
        public UserDetails loadUserByUsername(String email)
                        throws UsernameNotFoundException {

                User user = userRepository.findByEmailIgnoreCase(email)
                                .orElseThrow(() -> new UsernameNotFoundException(
                                                "User not found"));

                List<SimpleGrantedAuthority> authorities = userRoleRepository.findAllByUser_UserId(user.getUserId())
                                .stream()
                                .map(userRole -> new SimpleGrantedAuthority(
                                                "ROLE_" + userRole.getRole().getName()))
                                .toList();

                return new CustomUserDetails(user, authorities);
        }

        @Transactional(readOnly = true)
        public UserDetails loadUserByUserId(UUID userId) {

                User user = userRepository.findById(userId)
                                .orElseThrow(() -> new UsernameNotFoundException(
                                                "User not found"));

                List<SimpleGrantedAuthority> authorities = userRoleRepository.findAllByUser_UserId(user.getUserId())
                                .stream()
                                .map(userRole -> new SimpleGrantedAuthority(
                                                "ROLE_" + userRole.getRole().getName()))
                                .toList();

                return new CustomUserDetails(user, authorities);
        }
}
