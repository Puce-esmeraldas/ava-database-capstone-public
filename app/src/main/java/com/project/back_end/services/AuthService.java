package com.project.back_end.services;

import com.project.back_end.DTO.Login;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

@org.springframework.stereotype.Service
public class AuthService {
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    private final TokenService tokens;

    public AuthService(TokenService tokens) {
        this.tokens = tokens;
    }

    public Map<String, String> login(Login login, String role, String storedPassword) {
        String password = login.getPassword();
        if (storedPassword == null || !validPasswordLength(password)
                || !encoder.matches(password, storedPassword)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
        }
        return Map.of("token", tokens.generateToken(login.getIdentifier(), role));
    }

    public String encode(String password) {
        if (!validPasswordLength(password)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid password length");
        }
        return encoder.encode(password);
    }

    private static boolean validPasswordLength(String password) {
        return password != null && password.getBytes(java.nio.charset.StandardCharsets.UTF_8).length <= 72;
    }

    public String require(String token, String role) {
        if (!tokens.validateToken(token, role)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid or expired token");
        }
        return tokens.extractIdentifier(token);
    }
}
