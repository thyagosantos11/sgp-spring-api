package com.projetofullstack.api.exception;

public class UsuarioNaoAtivoException extends RuntimeException {

    public UsuarioNaoAtivoException(String mensagem) {
        super(mensagem);
    }
}
