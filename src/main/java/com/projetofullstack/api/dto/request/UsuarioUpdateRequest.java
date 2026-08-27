package com.projetofullstack.api.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * Payload de atualização parcial de usuário. Todos os campos são opcionais;
 * apenas os campos não nulos enviados serão atualizados.
 */
public record UsuarioUpdateRequest(

        @Size(min = 2, max = 150, message = "O nome deve ter entre 2 e 150 caracteres")
        String nome,

        @Size(min = 11, max = 14, message = "O CPF deve ter entre 11 e 14 caracteres")
        String cpf,

        @Email(message = "E-mail inválido")
        String email,

        @Size(min = 6, max = 128, message = "A senha deve ter entre 6 e 128 caracteres")
        String senha,

        @Past(message = "A data de nascimento deve estar no passado")
        LocalDate dataNascimento,

        @Schema(example = "ATIVO", allowableValues = {"ATIVO", "INATIVO", "BLOQUEADO"})
        String status
) {
}
