package com.projetofullstack.api.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(

        @NotBlank(message = "O e-mail é obrigatório")
        @Email(message = "E-mail inválido")
        @Schema(example = "maria@example.com")
        String email,

        @NotBlank(message = "A senha é obrigatória")
        @Schema(example = "senhaForte123")
        String senha
) {
}
