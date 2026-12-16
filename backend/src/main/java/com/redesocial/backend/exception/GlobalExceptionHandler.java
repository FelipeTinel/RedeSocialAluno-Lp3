package com.redesocial.backend.exception;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.core.PropertyReferenceException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingPathVariableException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import jakarta.validation.ConstraintViolationException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // trata recurso não encontrado
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleResourceNotFound(ResourceNotFoundException ex) {
        return buildResponse(
            HttpStatus.NOT_FOUND,
            messageOrDefault(ex.getMessage(), "Recurso não encontrado"),
            null
        );
    }

    // trata conflito de dados
    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<ApiErrorResponse> handleConflict(ConflictException ex) {
        return buildResponse(
            HttpStatus.CONFLICT,
            messageOrDefault(ex.getMessage(), "Conflito ao processar a requisição"),
            null
        );
    }

    // trata ação sem permissão
    @ExceptionHandler(ForbiddenActionException.class)
    public ResponseEntity<ApiErrorResponse> handleForbiddenAction(ForbiddenActionException ex) {
        return buildResponse(
            HttpStatus.FORBIDDEN,
            messageOrDefault(ex.getMessage(), "Você não tem permissão para realizar esta ação"),
            null
        );
    }

    // trata requisição não autenticada
    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<ApiErrorResponse> handleUnauthorized(UnauthorizedException ex) {
        return buildResponse(
            HttpStatus.UNAUTHORIZED,
            messageOrDefault(ex.getMessage(), "Autenticação necessária"),
            null
        );
    }

    // trata erro de validação do corpo
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            fieldErrors.putIfAbsent(fieldError.getField(), fieldError.getDefaultMessage());
        }

        return buildResponse(HttpStatus.BAD_REQUEST, "Dados inválidos na requisição", fieldErrors);
    }

    // trata violação de restrição
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiErrorResponse> handleConstraintViolation(ConstraintViolationException ex) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        ex.getConstraintViolations().forEach(violation -> {
            String path = violation.getPropertyPath().toString();
            String field = path.contains(".") ? path.substring(path.lastIndexOf('.') + 1) : path;
            fieldErrors.putIfAbsent(field, violation.getMessage());
        });

        return buildResponse(HttpStatus.BAD_REQUEST, "Parâmetro inválido na requisição", fieldErrors);
    }

    // trata validação de parâmetros
    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<ApiErrorResponse> handleMethodValidation(HandlerMethodValidationException ex) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        ex.getParameterValidationResults().forEach(result -> {
            String paramName = result.getMethodParameter().getParameterName();
            String key = (paramName != null) ? paramName : "param";
            result.getResolvableErrors().forEach(err -> {
                if (err.getDefaultMessage() != null) {
                    fieldErrors.putIfAbsent(key, err.getDefaultMessage());
                }
            });
        });

        return buildResponse(
            HttpStatus.BAD_REQUEST,
            "Parâmetro inválido na requisição",
            fieldErrors.isEmpty() ? null : fieldErrors
        );
    }

    // trata json ausente ou inválido
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiErrorResponse> handleMessageNotReadable(HttpMessageNotReadableException ex) {
        return buildResponse(HttpStatus.BAD_REQUEST, "Corpo da requisição ausente ou malformado", null);
    }

    // trata tipo de parâmetro inválido
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiErrorResponse> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        String message = String.format("Parâmetro '%s' possui valor inválido", ex.getName());
        return buildResponse(HttpStatus.BAD_REQUEST, message, null);
    }

    // trata parâmetro obrigatório ausente
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ApiErrorResponse> handleMissingParam(MissingServletRequestParameterException ex) {
        String message = String.format("Parâmetro obrigatório ausente: '%s'", ex.getParameterName());
        return buildResponse(HttpStatus.BAD_REQUEST, message, null);
    }

    // trata variável de caminho ausente
    @ExceptionHandler(MissingPathVariableException.class)
    public ResponseEntity<ApiErrorResponse> handleMissingPathVariable(MissingPathVariableException ex) {
        String message = String.format("Variável de caminho ausente: '%s'", ex.getVariableName());
        return buildResponse(HttpStatus.BAD_REQUEST, message, null);
    }

    // trata campo de ordenação inválido
    @ExceptionHandler(PropertyReferenceException.class)
    public ResponseEntity<ApiErrorResponse> handleInvalidSortProperty(PropertyReferenceException ex) {
        String message = String.format("Campo de ordenação inválido: '%s'", ex.getPropertyName());
        return buildResponse(HttpStatus.BAD_REQUEST, message, null);
    }

    // trata argumento inválido
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiErrorResponse> handleIllegalArgument(IllegalArgumentException ex) {
        return buildResponse(
            HttpStatus.BAD_REQUEST,
            messageOrDefault(ex.getMessage(), "Argumento inválido na requisição"),
            null
        );
    }

    // trata endpoint não encontrado
    @ExceptionHandler({NoResourceFoundException.class, NoHandlerFoundException.class})
    public ResponseEntity<ApiErrorResponse> handleNotFound(Exception ex) {
        return buildResponse(HttpStatus.NOT_FOUND, "Endpoint não encontrado", null);
    }

    // trata método http não suportado
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiErrorResponse> handleMethodNotSupported(HttpRequestMethodNotSupportedException ex) {
        String message = String.format("Método HTTP '%s' não suportado para este endpoint", ex.getMethod());
        return buildResponse(HttpStatus.METHOD_NOT_ALLOWED, message, null);
    }

    // trata tipo de mídia não suportado
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ApiErrorResponse> handleMediaTypeNotSupported(HttpMediaTypeNotSupportedException ex) {
        return buildResponse(
            HttpStatus.UNSUPPORTED_MEDIA_TYPE,
            "Tipo de mídia (Content-Type) não suportado",
            null
        );
    }

    // trata falha de autenticação
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ApiErrorResponse> handleAuthentication(AuthenticationException ex) {
        return buildResponse(HttpStatus.UNAUTHORIZED, "Autenticação necessária", null);
    }

    // trata acesso negado
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiErrorResponse> handleAccessDenied(AccessDeniedException ex) {
        return buildResponse(HttpStatus.FORBIDDEN, "Acesso negado", null);
    }

    // trata violação de integridade no banco
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiErrorResponse> handleDataIntegrity(DataIntegrityViolationException ex) {
        log.warn("Violação de integridade de dados: {}", ex.getMostSpecificCause().getMessage());
        return buildResponse(
            HttpStatus.CONFLICT,
            "A operação viola uma restrição de integridade dos dados",
            null
        );
    }

    // trata exceção com status http
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ApiErrorResponse> handleResponseStatus(ResponseStatusException ex) {
        HttpStatus status = HttpStatus.resolve(ex.getStatusCode().value());
        String reasonPhrase = (status != null) ? status.getReasonPhrase() : "Error";
        String message = messageOrDefault(ex.getReason(), "Erro ao processar a requisição");

        ApiErrorResponse body = new ApiErrorResponse(
            ex.getStatusCode().value(),
            reasonPhrase,
            message,
            null,
            LocalDateTime.now()
        );
        return ResponseEntity.status(ex.getStatusCode()).body(body);
    }

    // trata erro interno inesperado
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> handleUnexpected(Exception ex) {
        log.error("Erro interno inesperado ao processar requisição", ex);
        return buildResponse(
            HttpStatus.INTERNAL_SERVER_ERROR,
            "Ocorreu um erro interno inesperado",
            null
        );
    }

    private ResponseEntity<ApiErrorResponse> buildResponse(
        HttpStatus status,
        String message,
        Map<String, String> fieldErrors
    ) {
        ApiErrorResponse body = new ApiErrorResponse(
            status.value(),
            status.getReasonPhrase(),
            message,
            fieldErrors,
            LocalDateTime.now()
        );
        return ResponseEntity.status(status).body(body);
    }

    private String messageOrDefault(String message, String defaultMessage) {
        return (message != null && !message.isBlank()) ? message : defaultMessage;
    }
}
