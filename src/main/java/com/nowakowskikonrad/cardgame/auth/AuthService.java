package com.nowakowskikonrad.cardgame.auth;

import com.nowakowskikonrad.cardgame.auth.dtos.AuthResponse;
import com.nowakowskikonrad.cardgame.auth.dtos.LoginRequest;
import com.nowakowskikonrad.cardgame.auth.dtos.RegisterRequest;
import com.nowakowskikonrad.cardgame.player.PlayerEntity;
import com.nowakowskikonrad.cardgame.player.PlayerRepository;
import com.nowakowskikonrad.cardgame.security.JwtService;
import com.nowakowskikonrad.cardgame.user.UserEntity;
import com.nowakowskikonrad.cardgame.user.UserPrincipal;
import com.nowakowskikonrad.cardgame.user.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final PlayerRepository playerRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.findByUsername(request.username()).isPresent()) {
            throw new IllegalArgumentException("Username already taken");
        }

        UserEntity user = new UserEntity();
        user.setUsername(request.username());
        user.setPassword(passwordEncoder.encode(request.password()));

        PlayerEntity player = new PlayerEntity();
        player.setPublicId(UUID.randomUUID());
        player.setName(request.playerName());
        player.setUser(user);
        user.setPlayer(player);

        userRepository.save(user);
        playerRepository.save(player);

        String token = jwtService.generateToken(new UserPrincipal(user));
        return new AuthResponse(token, player.getPublicId());
    }

    public AuthResponse login(LoginRequest request) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password())
        );

        UserPrincipal principal = (UserPrincipal) auth.getPrincipal();
        String token = jwtService.generateToken(principal);

        return new AuthResponse(token, principal.getPlayerId());
    }
}
