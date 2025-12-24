package com.example.practice_db.service;

import com.example.practice_db.dto.AuthenticationResponseDto;
import com.example.practice_db.dto.LoginRequestDto;
import com.example.practice_db.dto.RegistrationRequestDto;
import com.example.practice_db.entity.Token;
import com.example.practice_db.entity.User;
import com.example.practice_db.repository.TokenRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AuthenticationService {

    private final JwtService jwtService;
    private final AuthUserDetailsService userDetailsService;
    private final TokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;

    @PersistenceContext
    private EntityManager entityManager;

    public AuthenticationService(JwtService jwtService,
                                 AuthUserDetailsService userDetailsService,
                                 TokenRepository tokenRepository,
                                 PasswordEncoder passwordEncoder,
                                 AuthenticationManager authenticationManager) {
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
        this.tokenRepository = tokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
    }

    @Transactional
    public ResponseEntity<String> register(RegistrationRequestDto dto) {
        // check if email exists
        boolean exists = !entityManager
                .createQuery("select u.id from User u where u.email = :email")
                .setParameter("email", dto.getEmail())
                .getResultList().isEmpty();
        if (exists) {
            return ResponseEntity.badRequest().body("Email is already taken");
        }
        User user = User.builder()
                .email(dto.getEmail())
                .password(passwordEncoder.encode(dto.getPassword()))
                .name(dto.getName() != null ? dto.getName() : dto.getEmail())
                .isActive(true)
                .build();
        entityManager.persist(user);
        return ResponseEntity.ok("Registration was successful");
    }

    @Transactional
    public AuthenticationResponseDto authenticate(LoginRequestDto request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );
        UserDetails userDetails = userDetailsService.loadUserByUsername(request.getEmail());
        String access = jwtService.generateAccessToken(userDetails);
        String refresh = jwtService.generateRefreshToken(userDetails);

        // revoke previous tokens
        List<Token> tokens = entityManager
                .createQuery("select t from Token t where t.user.email = :email and t.loggedOut = false", Token.class)
                .setParameter("email", request.getEmail())
                .getResultList();
        for (Token t : tokens) {
            t.setLoggedOut(true);
            entityManager.merge(t);
        }
        // save new token pair
        Token token = new Token();
        User user = entityManager.createQuery("select u from User u where u.email = :email", User.class)
                .setParameter("email", request.getEmail())
                .getSingleResult();
        token.setAccessToken(access);
        token.setRefreshToken(refresh);
        token.setLoggedOut(false);
        token.setUser(user);
        entityManager.persist(token);

        return new AuthenticationResponseDto(access, refresh);
    }

    @Transactional
    public ResponseEntity<AuthenticationResponseDto> refreshToken(HttpServletRequest request, HttpServletResponse response) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.badRequest().build();
        }
        String refresh = authHeader.substring(7);
        Token token = tokenRepository.findByRefreshToken(refresh).orElse(null);
        if (token == null || token.isLoggedOut()) {
            return ResponseEntity.status(401).build();
        }
        String username = jwtService.extractUsername(refresh);
        UserDetails userDetails = userDetailsService.loadUserByUsername(username);
        if (!jwtService.isValid(refresh, userDetails)) {
            return ResponseEntity.status(401).build();
        }
        String newAccess = jwtService.generateAccessToken(userDetails);
        token.setAccessToken(newAccess);
        tokenRepository.save(token);
        return ResponseEntity.ok(new AuthenticationResponseDto(newAccess, refresh));
    }
}
