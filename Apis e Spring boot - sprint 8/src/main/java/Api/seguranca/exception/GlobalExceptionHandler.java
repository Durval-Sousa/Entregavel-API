package Api.seguranca.exception;

import Api.seguranca.dto.ErroResponse;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroResponse> validacao(
            MethodArgumentNotValidException ex,
            HttpServletRequest req
    ) {
        List<String> detalhes = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(erro ->
                        erro.getField() + ": " + erro.getDefaultMessage()
                )
                .toList();

        return resposta(
                HttpStatus.BAD_REQUEST,
                "Dados invalidos",
                req,
                detalhes
        );
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErroResponse> jsonInvalido(
            HttpMessageNotReadableException ex,
            HttpServletRequest req
    ) {
        return resposta(
                HttpStatus.BAD_REQUEST,
                "Corpo da requisicao ausente ou JSON mal formatado",
                req,
                List.of()
        );
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErroResponse> tipoInvalido(
            MethodArgumentTypeMismatchException ex,
            HttpServletRequest req
    ) {
        return resposta(
                HttpStatus.BAD_REQUEST,
                "Parametro invalido: " + ex.getName(),
                req,
                List.of()
        );
    }

    @ExceptionHandler(EmailJaCadastradoException.class)
    public ResponseEntity<ErroResponse> emailDuplicado(
            EmailJaCadastradoException ex,
            HttpServletRequest req
    ) {
        return resposta(
                HttpStatus.CONFLICT,
                ex.getMessage(),
                req,
                List.of()
        );
    }

    @ExceptionHandler(CredenciaisInvalidasException.class)
    public ResponseEntity<ErroResponse> credenciais(
            CredenciaisInvalidasException ex,
            HttpServletRequest req
    ) {
        return resposta(
                HttpStatus.UNAUTHORIZED,
                ex.getMessage(),
                req,
                List.of()
        );
    }

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<ErroResponse> naoEncontrado(
            RecursoNaoEncontradoException ex,
            HttpServletRequest req
    ) {
        return resposta(
                HttpStatus.NOT_FOUND,
                ex.getMessage(),
                req,
                List.of()
        );
    }

    @ExceptionHandler(OperacaoNaoPermitidaException.class)
    public ResponseEntity<ErroResponse> naoPermitida(
            OperacaoNaoPermitidaException ex,
            HttpServletRequest req
    ) {
        return resposta(
                HttpStatus.valueOf(422),
                ex.getMessage(),
                req,
                List.of()
        );
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ErroResponse> respostaControlada(
            ResponseStatusException ex,
            HttpServletRequest req
    ) {
        HttpStatus status = HttpStatus.valueOf(
                ex.getStatusCode().value()
        );

        String mensagem = ex.getReason() == null
                ? "Requisicao nao pode ser processada"
                : ex.getReason();

        return resposta(
                status,
                mensagem,
                req,
                List.of()
        );
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErroResponse> conflitoIntegridade(
            DataIntegrityViolationException ex,
            HttpServletRequest req
    ) {
        return resposta(
                HttpStatus.CONFLICT,
                "Operacao viola uma restricao de integridade dos dados",
                req,
                List.of()
        );
    }

    private ResponseEntity<ErroResponse> resposta(
            HttpStatus status,
            String mensagem,
            HttpServletRequest req,
            List<String> detalhes
    ) {
        return ResponseEntity.status(status)
                .body(ErroResponse.of(
                        status.value(),
                        status.getReasonPhrase(),
                        mensagem,
                        req.getRequestURI(),
                        detalhes
                ));
    }
}