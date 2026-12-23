package com.sewer.complaint.service;

import com.sewer.complaint.dto.UserRequest;
import com.sewer.complaint.dto.UserResponse;
import com.sewer.complaint.entity.Role;
import com.sewer.complaint.entity.User;
import com.sewer.complaint.exception.ConflictException;
import com.sewer.complaint.exception.ResourceNotFoundException;
import com.sewer.complaint.repository.UserRepository;
import java.util.Locale;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService implements UserDetailsService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public UserResponse register(UserRequest request) {
        String email = normalize(request.email());
        if (userRepository.existsByEmail(email)) {
            throw new ConflictException("This email is already registered");
        }
        User user = new User(request.name().trim(), email,
                passwordEncoder.encode(request.password()), Role.CITIZEN);
        try {
            return UserResponse.from(userRepository.save(user));
        } catch (DataIntegrityViolationException ex) {
            // Two people registered the same email at the same moment
            throw new ConflictException("This email is already registered");
        }
    }

    public void createAdminIfMissing(String email, String password) {
        String adminEmail = normalize(email);
        if (!userRepository.existsByEmail(adminEmail)) {
            userRepository.save(new User("Administrator", adminEmail,
                    passwordEncoder.encode(password), Role.ADMIN));
        }
    }

    public User getByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    /** Spring Security calls this during login, then compares the passwords itself. */
    @Override
    public UserDetails loadUserByUsername(String email) {
        User user = userRepository.findByEmail(normalize(email))
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        return org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail())
                .password(user.getPassword())
                .roles(user.getRole().name())
                .build();
    }

    private String normalize(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
