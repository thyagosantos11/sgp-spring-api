package com.projetofullstack.api.dto.response;

import com.projetofullstack.api.dto.UsuarioDTO;

public record TokenResponse(
        String accessToken,
        String refreshToken,
        UsuarioDTO usuario
) {
}
