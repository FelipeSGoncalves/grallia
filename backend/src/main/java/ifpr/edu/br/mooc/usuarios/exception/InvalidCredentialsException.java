package ifpr.edu.br.mooc.usuarios.exception;

import ifpr.edu.br.mooc.exceptions.base.UnauthorizedException;

public class InvalidCredentialsException extends UnauthorizedException {
    
    public InvalidCredentialsException() {
        super("Email ou senha Inválidos");
    }
}