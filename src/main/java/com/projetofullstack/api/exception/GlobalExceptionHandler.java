package com.projetofullstack.api.exception;

import com.projetofullstack.api.dto.response.ErroValidacaoResponse;
import com.projetofullstack.api.dto.response.MensagemResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

/**
 * Tratamento centralizado de exceções, garantindo respostas JSON
 * padronizadas em toda a API.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroValidacaoResponse> handleValidationException(MethodArgumentNotValidException ex) {
        Map<String, String> erros = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(erro -> erros.put(erro.getField(), erro.getDefaultMessage()));
        return ResponseEntity.badRequest().body(
                new ErroValidacaoResponse("Erro de validação", erros));
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<MensagemResponse> handleNotFound(ResourceNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new MensagemResponse(ex.getMessage()));
    }

    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<MensagemResponse> handleConflict(ConflictException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new MensagemResponse(ex.getMessage()));
    }

    @ExceptionHandler(UsuarioNaoAtivoException.class)
    public ResponseEntity<MensagemResponse> handleUsuarioNaoAtivo(UsuarioNaoAtivoException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(new MensagemResponse(ex.getMessage()));
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<MensagemResponse> handleBadCredentials(BadCredentialsException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new MensagemResponse("E-mail ou senha inválidos"));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<MensagemResponse> handleAccessDenied(AccessDeniedException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(new MensagemResponse("Acesso negado"));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<MensagemResponse> handleGeneric(Exception ex) {
        log.error("Erro não tratado: {}", ex.getMessage(), ex);

        if (ex instanceof ErrorResponse errorResponse) {
            return ResponseEntity.status(errorResponse.getStatusCode())
                    .body(new MensagemResponse(
                            errorResponse.getBody() != null
                                    ? String.valueOf(errorResponse.getBody().getDetail())
                                    : "Erro"));
        }

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new MensagemResponse("Erro interno do servidor"));
    }

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

}
