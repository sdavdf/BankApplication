package com.devsu.hackerearth.backend.client.exception;

import java.time.LocalDateTime;

import javax.servlet.http.HttpServletRequest;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {
    
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(
        ResourceNotFoundException ex,
        HttpServletRequest request) {
            
            ErrorResponse error = new ErrorResponse(
                LocalDateTime.now(),
                ex.getMessage(), 
                request.getRequestURI());

            return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
        }

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ErrorResponse> handleRequest(
        ResourceNotFoundException ex,
        HttpServletRequest request){
            ErrorResponse error = new ErrorResponse(
                LocalDateTime.now(),
                ex.getMessage(), 
                request.getRequestURI());

            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
        }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneral(
        ResourceNotFoundException ex,
        HttpServletRequest request){
            ErrorResponse error = new ErrorResponse(
                LocalDateTime.now(),
                ex.getMessage(), 
                request.getRequestURI());

            return new ResponseEntity<>(error, HttpStatus.INTERNAL_SERVER_ERROR);
        }

}
