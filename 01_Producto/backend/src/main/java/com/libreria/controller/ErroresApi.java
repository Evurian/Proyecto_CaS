package com.libreria.controller;

import com.libreria.dto.ApiModel.ErrorVista;
import com.libreria.service.ReglaNegocio;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.dao.ConcurrencyFailureException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.ServletRequestBindingException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class ErroresApi {
    @ExceptionHandler(ReglaNegocio.class)
    ResponseEntity<ErrorVista> negocio(ReglaNegocio error) {
        return ResponseEntity.status(error.estado()).body(new ErrorVista(error.codigo(), error.getMessage(), Map.of()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ErrorVista> campos(MethodArgumentNotValidException error) {
        var campos = new LinkedHashMap<String, String>();
        for (var campo : error.getBindingResult().getFieldErrors()) campos.putIfAbsent(campo.getField(), campo.getDefaultMessage());
        return ResponseEntity.badRequest().body(new ErrorVista("VALIDACION", "Revisa los datos indicados.", campos));
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, ServletRequestBindingException.class,
            MethodArgumentTypeMismatchException.class, HandlerMethodValidationException.class})
    ResponseEntity<ErrorVista> formato() {
        return ResponseEntity.badRequest().body(new ErrorVista("FORMATO", "Revisa el formato de los datos enviados.", Map.of()));
    }

    @ExceptionHandler(ConcurrencyFailureException.class)
    ResponseEntity<ErrorVista> concurrencia() {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new ErrorVista("CONCURRENCIA",
                "Otra operación trabaja con estos datos. Actualiza y vuelve a intentar.", Map.of()));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    ResponseEntity<ErrorVista> integridad() {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new ErrorVista("INTEGRIDAD",
                "Los datos coinciden con otro registro o exceden el límite admitido.", Map.of()));
    }
}
