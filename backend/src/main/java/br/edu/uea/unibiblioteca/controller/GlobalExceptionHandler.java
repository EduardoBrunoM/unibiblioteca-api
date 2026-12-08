package br.edu.uea.unibiblioteca.controller;

import br.edu.uea.unibiblioteca.dto.CampoInvalidoDTO;
import br.edu.uea.unibiblioteca.dto.ErroRespostaDTO;
import br.edu.uea.unibiblioteca.exception.CredenciaisInvalidasException;
import br.edu.uea.unibiblioteca.exception.ParametroInvalidoException;
import br.edu.uea.unibiblioteca.exception.RecursoNaoEncontradoException;
import br.edu.uea.unibiblioteca.exception.RegraNegocioException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.InvalidDataAccessApiUsageException;
import org.springframework.data.core.PropertyReferenceException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.LocalDateTime;
import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroRespostaDTO> tratarValidacaoCampos(
            MethodArgumentNotValidException ex,
            HttpServletRequest req
    ) {
        List<CampoInvalidoDTO> violacoes = ex.getBindingResult().getFieldErrors().stream()
                .map(err -> new CampoInvalidoDTO(err.getField(), err.getDefaultMessage()))
                .toList();

        ErroRespostaDTO corpo = new ErroRespostaDTO(
                LocalDateTime.now(),
                HttpStatus.BAD_REQUEST.value(),
                "Dados de entrada inválidos",
                "Verifique os campos informados na requisição.",
                req.getRequestURI(),
                violacoes
        );
        return ResponseEntity.badRequest().body(corpo);
    }

    @ExceptionHandler({
            ParametroInvalidoException.class,
            HttpMessageNotReadableException.class,
            MethodArgumentTypeMismatchException.class,
            MissingServletRequestParameterException.class,
            PropertyReferenceException.class,
            InvalidDataAccessApiUsageException.class
    })
    public ResponseEntity<ErroRespostaDTO> tratarRequisicaoInvalida(Exception ex, HttpServletRequest req) {
        return ResponseEntity.badRequest().body(
                ErroRespostaDTO.simples(
                        HttpStatus.BAD_REQUEST.value(),
                        "Requisição inválida",
                        ex.getMessage(),
                        req.getRequestURI()
                )
        );
    }

    @ExceptionHandler(CredenciaisInvalidasException.class)
    public ResponseEntity<ErroRespostaDTO> tratarFalhaAutenticacao(
            CredenciaisInvalidasException ex,
            HttpServletRequest req
    ) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                ErroRespostaDTO.simples(
                        HttpStatus.UNAUTHORIZED.value(),
                        "Não autorizado",
                        ex.getMessage(),
                        req.getRequestURI()
                )
        );
    }

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<ErroRespostaDTO> tratarNaoEncontrado(
            RecursoNaoEncontradoException ex,
            HttpServletRequest req
    ) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                ErroRespostaDTO.simples(
                        HttpStatus.NOT_FOUND.value(),
                        "Recurso não localizado no acervo UniBiblioteca",
                        ex.getMessage(),
                        req.getRequestURI()
                )
        );
    }

    @ExceptionHandler({RegraNegocioException.class, DataIntegrityViolationException.class})
    public ResponseEntity<ErroRespostaDTO> tratarConflitoNegocio(Exception ex, HttpServletRequest req) {
        String detalhe = ex instanceof RegraNegocioException
                ? ex.getMessage()
                : "Operação violou restrição de unicidade ou integridade cadastral.";
        return ResponseEntity.status(HttpStatus.CONFLICT).body(
                ErroRespostaDTO.simples(
                        HttpStatus.CONFLICT.value(),
                        "Conflito nas regras da UniBiblioteca",
                        detalhe,
                        req.getRequestURI()
                )
        );
    }
}
