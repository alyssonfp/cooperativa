package com.alyssonafp.votacao.cooperativa.api;

import com.alyssonafp.votacao.cooperativa.negocio.excecao.RecursoNaoEncontradoException;
import com.alyssonafp.votacao.cooperativa.negocio.excecao.RegraNegocioException;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class TratadorErrosApi {

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ProblemDetail tratarNaoEncontrado(RecursoNaoEncontradoException e) {
        ProblemDetail pd = ProblemDetail.forStatus(HttpStatus.NOT_FOUND);
        pd.setTitle("Recurso não encontrado");
        pd.setDetail(e.getMessage());
        return pd;
    }

    @ExceptionHandler(RegraNegocioException.class)
    public ProblemDetail tratarRegra(RegraNegocioException e) {
        ProblemDetail pd = ProblemDetail.forStatus(HttpStatus.UNPROCESSABLE_ENTITY);
        pd.setTitle("Regra de negócio");
        pd.setDetail(e.getMessage());
        return pd;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail tratarValidacao(MethodArgumentNotValidException e) {
        ProblemDetail pd = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        pd.setTitle("Validação");
        pd.setDetail("Campos inválidos");
        Map<String, String> campos = e.getBindingResult().getFieldErrors().stream()
                .collect(java.util.stream.Collectors.toMap(FieldError::getField, FieldError::getDefaultMessage, (a, b) -> a));
        pd.setProperty("campos", campos);
        return pd;
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ProblemDetail tratarViolacao(ConstraintViolationException e) {
        ProblemDetail pd = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        pd.setTitle("Validação");
        pd.setDetail(e.getMessage());
        return pd;
    }
}
