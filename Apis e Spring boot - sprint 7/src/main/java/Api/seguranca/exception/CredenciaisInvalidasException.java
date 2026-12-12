package Api.seguranca.exception;

public class CredenciaisInvalidasException extends RuntimeException {
    public CredenciaisInvalidasException() {
        // Mensagem generica de proposito: nao revela se o e-mail existe ou se a senha esta errada
        super("E-mail ou senha invalidos");
    }
}
