package com.ezamora.web.error;

import com.ezamora.web.fruit.FruitNotFoundException;
import java.net.URI;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * Un único lugar para traducir excepciones a respuestas (antes: try/catch en cada controlador).
 * Hereda de ResponseEntityExceptionHandler, que ya responde con ProblemDetail a los errores de Spring MVC
 * (cuerpo inválido, parámetro faltante, método no permitido...). Aquí solo añadimos los nuestros.
 */
@RestControllerAdvice
class ApiExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(FruitNotFoundException.class)
    ProblemDetail notFound(FruitNotFoundException ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        pd.setTitle("Recurso no encontrado");
        pd.setType(URI.create("https://example.com/problems/not-found"));
        return pd;
    }
}
