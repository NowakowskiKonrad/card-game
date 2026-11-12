package com.nowakowskikonrad.cardgame.auth.dtos;

import java.util.UUID;

public record AuthResponse(String token, UUID playerPublicId) {}
