package com.sahaya.security;

import com.sahaya.entity.User;
import com.sahaya.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Locale;
import java.util.UUID;

@Service
public class SahayaUserDetailsService implements UserDetailsService {
    private final UserRepository users;

    public SahayaUserDetailsService(UserRepository users) {
        this.users = users;
    }

    @Override
    public UserDetails loadUserByUsername(String email) {
        User user = users.findByEmailIgnoreCase(email.trim().toLowerCase(Locale.ROOT))
                .orElseThrow(() -> new UsernameNotFoundException("Invalid email or password"));
        return new SahayaPrincipal(user);
    }

    public SahayaPrincipal loadById(UUID id) {
        User user = users.findById(id)
                .orElseThrow(() -> new UsernameNotFoundException("Invalid access token"));
        return new SahayaPrincipal(user);
    }
}
