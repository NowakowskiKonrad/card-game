package com.nowakowskikonrad.cardgame.auth;

import com.nowakowskikonrad.cardgame.auth.dtos.AuthResponse;
import com.nowakowskikonrad.cardgame.auth.dtos.LoginRequest;
import com.nowakowskikonrad.cardgame.auth.dtos.RegisterRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    @PostMapping("/register")
    public AuthResponse register(@RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    public AuthResponse login(@RequestBody LoginRequest request) {
        return authService.login(request);
    }
}
