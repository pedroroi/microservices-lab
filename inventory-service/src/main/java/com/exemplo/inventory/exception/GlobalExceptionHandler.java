package com.exemplo.inventory.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(InsufficientStockException.class)
    public ProblemDetail handleInsufficientStock(InsufficientStockException ex) {
        return problem(HttpStatus.CONFLICT, "Estoque insuficiente", ex);
    }

    @ExceptionHandler(ReservationNotFoundException.class)
    public ProblemDetail handleRNotFound(ReservationNotFoundException ex) {
        return problem(HttpStatus.NOT_FOUND, "Recurso não encontrado", ex);
    }

    @ExceptionHandler(InvalidReservationException.class)
    public ProblemDetail handleInvalidReservation(InvalidReservationException ex) {
        return problem(HttpStatus.UNPROCESSABLE_CONTENT, "Reserva inválida", ex);
    }

    @ExceptionHandler(UnknownSkuException.class)
    public ProblemDetail handleUnknownSku(UnknownSkuException ex) {
        return problem(HttpStatus.NOT_FOUND, "Produto não encontrado", ex);
    }

    private ProblemDetail problem(HttpStatus status, String title, RuntimeException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, ex.getMessage());
        problem.setTitle(title);
        return problem;
    }

}
