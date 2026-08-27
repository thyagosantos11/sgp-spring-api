package com.projetofullstack.api.dto.response;

import java.util.Map;

public record ErroValidacaoResponse(
        String mensagem,
        Map<String, String> erros
) {
}
