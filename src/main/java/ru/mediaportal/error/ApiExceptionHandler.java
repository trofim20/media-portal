package ru.mediaportal.error;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {
    public record ApiError(int status, String message, Map<String, String> fields) {}

    @ExceptionHandler(MissingContent.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ApiError missing(MissingContent ex) {
        return new ApiError(404, ex.getMessage(), Map.of());
    }

    @ExceptionHandler({DuplicateEpisode.class, DataIntegrityViolationException.class})
    @ResponseStatus(HttpStatus.CONFLICT)
    public ApiError conflict(Exception ex) {
        return new ApiError(409, ex instanceof DuplicateEpisode ? ex.getMessage() : "Конфликт данных", Map.of());
    }

    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception ex, Object body, HttpHeaders headers,
                                                            HttpStatusCode status, WebRequest request) {
        Map<String, String> fields = new LinkedHashMap<>();
        String message = status.value() == 400 ? "Некорректный запрос" : "Ошибка обработки запроса";
        if (ex instanceof MethodArgumentNotValidException validation) {
            validation.getBindingResult().getFieldErrors()
                    .forEach(error -> fields.putIfAbsent(error.getField(), error.getDefaultMessage()));
        }
        return new ResponseEntity<>(new ApiError(status.value(), message, fields), headers, status);
    }
}
