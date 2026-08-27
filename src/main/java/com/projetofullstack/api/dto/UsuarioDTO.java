package com.projetofullstack.api.dto;

import java.time.LocalDate;

/**
 * DTO de saída de Usuario. Nunca inclui a senha.
 */
public record UsuarioDTO(
        Long id,
        String nome,
        String cpf,
        String email,
        LocalDate dataNascimento,
        String status
) {
}
