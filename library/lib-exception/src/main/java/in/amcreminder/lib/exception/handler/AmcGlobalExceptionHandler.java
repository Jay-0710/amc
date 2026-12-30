package in.amcreminder.lib.exception.handler;

import in.amcreminder.lib.exception.model.AmcException;
import in.amcreminder.lib.exception.model.AmcValidationException;
import in.amcreminder.lib.exception.model.ExceptionDetails;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.ArrayList;
import java.util.List;

@ControllerAdvice
@Slf4j
public class AmcGlobalExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler({Exception.class})
    public ResponseEntity<ExceptionDetails> handleGenericException(Exception ex, WebRequest webRequest) {
        log.error("Unhandled Exception: {}", ex.getMessage(), ex);
        ExceptionDetails exceptionDetails = ExceptionDetails.builder()
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .message(ex.getMessage() != null ? ex.getMessage() : "An unexpected internal error occurred")
                .build();
        return new ResponseEntity<>(exceptionDetails, new HttpHeaders(), exceptionDetails.getStatus());
    }

    @ExceptionHandler({AmcException.class})
    public ResponseEntity<ExceptionDetails> handleAmcException(AmcException ex, WebRequest webRequest) {
        log.error("AmcException: {} - {}", ex.getErrorType(), ex.getMessage());
        ExceptionDetails exceptionDetails = ExceptionDetails.builder()
                .status(ex.getErrorType().getHttpStatus())
                .message(ex.getMessage())
                .build();
        return new ResponseEntity<>(exceptionDetails, new HttpHeaders(), exceptionDetails.getStatus());
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        log.error("Validation failed: {}", ex.getMessage());
        List<String> errors = new ArrayList<>();
        for (ObjectError error : ex.getBindingResult().getAllErrors()) {
            if (error instanceof FieldError fieldError) {
                errors.add(fieldError.getField() + " : " + fieldError.getDefaultMessage());
            } else {
                errors.add(error.getObjectName() + " : " + error.getDefaultMessage());
            }
        }
        ExceptionDetails exceptionDetails = ExceptionDetails.builder()
                .status(HttpStatus.BAD_REQUEST)
                .message("Validation failed")
                .errors(errors)
                .build();
        return new ResponseEntity<>(exceptionDetails, new HttpHeaders(), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler({AmcValidationException.class})
    public ResponseEntity<ExceptionDetails> handleAmcValidationException(AmcValidationException ex, WebRequest request) {
        log.error("AmcValidationException: {}", ex.getMessage());
        List<String> errors = new ArrayList<>();
        for (FieldError error : ex.getFieldErrors()) {
            errors.add(error.getField() + " : " + error.getDefaultMessage());
        }
        ExceptionDetails exceptionDetails = ExceptionDetails.builder()
                .status(HttpStatus.BAD_REQUEST)
                .message("Validation failed")
                .errors(errors)
                .build();
        return new ResponseEntity<>(exceptionDetails, new HttpHeaders(), exceptionDetails.getStatus());
    }
}
