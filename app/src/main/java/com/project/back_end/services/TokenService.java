package com.project.back_end.services;

import com.project.back_end.repo.AdminRepository;
import com.project.back_end.repo.DoctorRepository;
import com.project.back_end.repo.PatientRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.Locale;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
  public class TokenService {
      private final AdminRepository adminRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;
    private final SecretKey signingKey;

    public TokenService(AdminRepository adminRepository, DoctorRepository doctorRepository, PatientRepository patientRepository, @Value("${jwt.secret}") String secret) {
      this.adminRepository = adminRepository;
      this.doctorRepository = doctorRepository;
      this.patientRepository = patientRepository;
      this.signingKey = secret.isBlank() ? Jwts.SIG.HS256.key().build()
          : Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    private SecretKey getSigningKey() {
      return signingKey;
    }

    private boolean userExists(String identifier, String role) {
      return switch (role) {
        case "admin" -> adminRepository.findByUsername(identifier) != null;
        case "doctor" -> doctorRepository.findByEmail(identifier) != null;
        case "patient" -> patientRepository.findByEmail(identifier) != null;
          default -> false;
      };
    }

    public String generateToken(String identifier) {
      boolean admin = userExists(identifier, "admin");
      boolean doctor = userExists(identifier, "doctor");
      boolean patient = userExists(identifier, "patient");
      if ((admin ? 1 : 0) + (doctor ? 1 : 0) + (patient ? 1 : 0) != 1) {
        throw new IllegalArgumentException("Identifier must match exactly one role");
      }
      return generateToken(identifier, admin ? "admin" : doctor ? "doctor" : "patient");
    }

    public String generateToken(String identifier, String role) {
      String normalized = role == null ? "" : role.toLowerCase(Locale.ROOT);
      if (identifier == null || identifier.isBlank() || !userExists(identifier, normalized)) {
        throw new IllegalArgumentException("Unknown user or role");
      }
      Instant now = Instant.now();
      return Jwts.builder().subject(identifier).claim("role", normalized)
        .issuedAt(Date.from(now)).expiration(Date.from(now.plus(7, ChronoUnit.DAYS)))
        .signWith(getSigningKey()).compact();
    }

    private Claims parseClaims(String token) {
      return Jwts.parser().verifyWith(getSigningKey()).build().parseSignedClaims(token).getPayload();
    }

    public String extractIdentifier(String token) {
      return parseClaims(token).getSubject();
    }

    public boolean validateToken(String token, String user) {
      if (token == null || user == null) return false;
      try {
        Claims claims = parseClaims(token);
        String role = user.toLowerCase(Locale.ROOT);
        return claims.getExpiration() != null && claims.getSubject() != null
          && role.equals(claims.get("role", String.class)) && userExists(claims.getSubject(), role);
      } catch (JwtException | IllegalArgumentException e) {
        return false;
      }
    }
  }
