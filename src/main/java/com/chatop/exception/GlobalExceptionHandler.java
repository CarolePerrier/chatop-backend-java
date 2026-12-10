package com.chatop.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.chatop.dto.ErrorResponse;

@RestControllerAdvice
public class GlobalExceptionHandler {

        private static final Logger LOGGER = LoggerFactory.getLogger(GlobalExceptionHandler.class);

        @ExceptionHandler(InvalidCredentialsException.class)
        public ResponseEntity<ErrorResponse> handleInvalidCredentials(
                        InvalidCredentialsException exception) {

                return ResponseEntity
                                .status(HttpStatus.UNAUTHORIZED)
                                .body(new ErrorResponse("error"));
        }

        @ExceptionHandler(InvalidRequestException.class)
        public ResponseEntity<ErrorResponse> handleInvalidRequest(
                        InvalidRequestException exception) {

                return ResponseEntity
                                .badRequest()
                                .body(new ErrorResponse(exception.getMessage()));
        }

        @ExceptionHandler(MethodArgumentNotValidException.class)
        public ResponseEntity<ErrorResponse> handleValidation(
                        MethodArgumentNotValidException exception) {

                LOGGER.debug("Validation des données échouée : errorCount={}",
                                exception.getBindingResult().getErrorCount());

                return ResponseEntity
                                .badRequest()
                                .body(new ErrorResponse("Données invalides"));
        }

        @ExceptionHandler(HttpMessageNotReadableException.class)
        public ResponseEntity<ErrorResponse> handleUnreadableMessage(
                        HttpMessageNotReadableException exception) {

                LOGGER.debug("Corps de requête illisible ou invalide");

                return ResponseEntity
                                .badRequest()
                                .body(new ErrorResponse("Corps de requête invalide"));
        }

        @ExceptionHandler(DataIntegrityViolationException.class)
        public ResponseEntity<ErrorResponse> handleDataIntegrity(
                        DataIntegrityViolationException exception) {

                LOGGER.warn("Opération refusée : violation d'une contrainte d'intégrité des données");

                return ResponseEntity
                                .badRequest()
                                .body(new ErrorResponse("Données non conformes"));
        }

        @ExceptionHandler(ResourceNotFoundException.class)
        public ResponseEntity<ErrorResponse> handleResourceNotFound(
                        ResourceNotFoundException exception) {

                return ResponseEntity
                                .status(HttpStatus.NOT_FOUND)
                                .body(new ErrorResponse(exception.getMessage()));
        }

        @ExceptionHandler(ForbiddenOperationException.class)
        public ResponseEntity<ErrorResponse> handleForbiddenOperation(
                        ForbiddenOperationException exception) {

                return ResponseEntity
                                .status(HttpStatus.FORBIDDEN)
                                .body(new ErrorResponse(exception.getMessage()));
        }

        @ExceptionHandler(FileStorageException.class)
        public ResponseEntity<ErrorResponse> handleFileStorage(
                        FileStorageException exception) {

                return ResponseEntity
                                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                                .body(new ErrorResponse("Impossible de traiter l'image"));
        }
}
