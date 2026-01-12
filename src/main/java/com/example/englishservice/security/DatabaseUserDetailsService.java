package com.example.englishservice.security;

import com.example.englishservice.domain.model.Parent;
import com.example.englishservice.repository.ParentRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DatabaseUserDetailsService implements UserDetailsService {

    private final ParentRepo parentRepo;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Parent parent = parentRepo.findByUsername(username);
        if (parent == null) {
            throw new UsernameNotFoundException("User not found");
        }

        String role = parent.getRole();
        Collection<? extends GrantedAuthority> authorities;
        if (role == null) {
            authorities = List.of();
        } else {
            String authority = role.startsWith("ROLE_") ? role : "ROLE_" + role.toUpperCase();
            authorities = List.of(new SimpleGrantedAuthority(authority));
        }

        return User.withUsername(parent.getUsername())
                .password(parent.getPassword())
                .authorities(authorities)
                .build();
    }
}

