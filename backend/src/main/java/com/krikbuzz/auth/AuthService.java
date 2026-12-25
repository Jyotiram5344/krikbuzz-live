package com.krikbuzz.auth;

import com.krikbuzz.model.User;
import com.krikbuzz.repository.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final BCryptPasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository, JwtService jwtService, BCryptPasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.jwtService = jwtService;
        this.passwordEncoder = passwordEncoder;
    }

    public AuthResponse signup(SignupRequest request) throws Exception {
        // Validate input
        if (request.getEmail() == null || request.getEmail().isBlank()
                || request.getPassword() == null || request.getPassword().isBlank()
                || request.getName() == null || request.getName().isBlank()) {
            throw new Exception("Email, password, and name are required");
        }
        String normalizedEmail = request.getEmail().trim().toLowerCase();

        // Check if user already exists
        if (userRepository.findByEmail(normalizedEmail).isPresent()) {
            throw new Exception("Email already registered");
        }

        // Create new user (always ROLE_FAN on public signup)
        User user = new User(
                normalizedEmail,
                passwordEncoder.encode(request.getPassword()),
                request.getName().trim(),
                "ROLE_FAN"
        );

        user = userRepository.save(user);

        // Generate token
        String token = jwtService.generateToken(user.getId(), user.getEmail(), user.getName(), user.getRole());

        return new AuthResponse(token, user.getId().toString(), user.getName(), user.getEmail(), user.getRole());
    }

    public AuthResponse login(LoginRequest request) throws Exception {
        // Find user by email
        String normalizedEmail = request.getEmail() == null ? "" : request.getEmail().trim().toLowerCase();
        Optional<User> userOpt = userRepository.findByEmail(normalizedEmail);
        if (userOpt.isEmpty()) {
            throw new Exception("Invalid email or password");
        }

        User user = userOpt.get();

        // Check password
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new Exception("Invalid email or password");
        }

        // Generate token
        String token = jwtService.generateToken(user.getId(), user.getEmail(), user.getName(), user.getRole());

        return new AuthResponse(token, user.getId().toString(), user.getName(), user.getEmail(), user.getRole());
    }

    // DTOs
    public static class SignupRequest {
        private String email;
        private String password;
        private String name;

        public SignupRequest() {}

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }
    }

    public static class LoginRequest {
        private String email;
        private String password;

        public LoginRequest() {}

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }
    }

    public static class UserInfo {
        private String id;
        private String userId;
        private String name;
        private String email;
        private String role;

        public UserInfo(String id, String name, String email, String role) {
            this.id = id;
            this.userId = id;
            this.name = name;
            this.email = email;
            this.role = role;
        }

        public String getId() {
            return id;
        }

        public String getUserId() {
            return userId;
        }

        public String getName() {
            return name;
        }

        public String getEmail() {
            return email;
        }

        public String getRole() {
            return role;
        }
    }

    public static class AuthResponse {
        private String token;
        private UserInfo user;
        private String userId;
        private String name;
        private String email;
        private String role;

        public AuthResponse(String token, String userId, String name, String email, String role) {
            this.token = token;
            this.user = new UserInfo(userId, name, email, role);
            this.userId = userId;
            this.name = name;
            this.email = email;
            this.role = role;
        }

        public UserInfo getUser() {
            return user;
        }

        public void setUser(UserInfo user) {
            this.user = user;
        }

        public String getToken() {
            return token;
        }

        public void setToken(String token) {
            this.token = token;
        }

        public String getUserId() {
            return userId;
        }

        public void setUserId(String userId) {
            this.userId = userId;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public String getRole() {
            return role;
        }

        public void setRole(String role) {
            this.role = role;
        }
    }
}
