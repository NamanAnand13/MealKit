package com.mealbox.common.error;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.metadata.ConstraintDescriptor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.MessageSourceResolvable;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@RestControllerAdvice
public class ApiExceptionHandler {

	private static final Logger logger = LoggerFactory.getLogger(ApiExceptionHandler.class);
	private static final String VALIDATION_MESSAGE = "The request contains invalid fields.";

	@ExceptionHandler(ApiException.class)
	public ResponseEntity<ApiErrorResponse> handleApiException(ApiException exception) {
		ApiErrorCode errorCode = exception.getErrorCode();
		if (errorCode == ApiErrorCode.INTERNAL_SERVER_ERROR) {
			logger.error("Application operation failed", exception);
		}
		String message = errorCode == ApiErrorCode.INTERNAL_SERVER_ERROR
				? errorCode.getDefaultMessage()
				: exception.getMessage();
		return response(errorCode, message, List.of());
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ApiErrorResponse> handleInvalidRequestBody(MethodArgumentNotValidException exception) {
		List<ApiErrorResponse.FieldError> fieldErrors = exception.getBindingResult().getFieldErrors().stream()
				.map(ApiExceptionHandler::toFieldError)
				.sorted(Comparator.comparing(ApiErrorResponse.FieldError::field))
				.toList();
		return response(ApiErrorCode.VALIDATION_ERROR, VALIDATION_MESSAGE, fieldErrors);
	}

	@ExceptionHandler(HandlerMethodValidationException.class)
	public ResponseEntity<ApiErrorResponse> handleInvalidMethodParameters(
			HandlerMethodValidationException exception) {
		if (exception.isForReturnValue()) {
			logger.error("Response validation failed", exception);
			return response(ApiErrorCode.INTERNAL_SERVER_ERROR,
					ApiErrorCode.INTERNAL_SERVER_ERROR.getDefaultMessage(), List.of());
		}
		List<ApiErrorResponse.FieldError> fieldErrors = exception.getParameterValidationResults().stream()
				.flatMap(result -> result.getResolvableErrors().stream()
						.map(error -> toFieldError(parameterName(result.getMethodParameter().getParameterName()), error)))
				.sorted(Comparator.comparing(ApiErrorResponse.FieldError::field))
				.toList();
		return response(ApiErrorCode.VALIDATION_ERROR, VALIDATION_MESSAGE, fieldErrors);
	}

	@ExceptionHandler(ConstraintViolationException.class)
	public ResponseEntity<ApiErrorResponse> handleConstraintViolations(ConstraintViolationException exception) {
		List<ApiErrorResponse.FieldError> fieldErrors = exception.getConstraintViolations().stream()
				.map(ApiExceptionHandler::toFieldError)
				.sorted(Comparator.comparing(ApiErrorResponse.FieldError::field))
				.toList();
		return response(ApiErrorCode.VALIDATION_ERROR, VALIDATION_MESSAGE, fieldErrors);
	}

	@ExceptionHandler({
			HttpMessageNotReadableException.class,
			MethodArgumentTypeMismatchException.class,
			MissingServletRequestParameterException.class
	})
	public ResponseEntity<ApiErrorResponse> handleMalformedRequest(Exception exception) {
		return response(ApiErrorCode.VALIDATION_ERROR, VALIDATION_MESSAGE, List.of());
	}

	@ExceptionHandler({NoHandlerFoundException.class, NoResourceFoundException.class})
	public ResponseEntity<ApiErrorResponse> handleMissingResource(Exception exception) {
		return response(ApiErrorCode.NOT_FOUND, ApiErrorCode.NOT_FOUND.getDefaultMessage(), List.of());
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<ApiErrorResponse> handleUnexpectedException(Exception exception) {
		logger.error("Unhandled exception while processing API request", exception);
		return response(ApiErrorCode.INTERNAL_SERVER_ERROR,
				ApiErrorCode.INTERNAL_SERVER_ERROR.getDefaultMessage(), List.of());
	}

	private static ApiErrorResponse.FieldError toFieldError(FieldError fieldError) {
		return toFieldError(fieldError.getField(), fieldError);
	}

	private static ApiErrorResponse.FieldError toFieldError(String field, MessageSourceResolvable error) {
		String code = validationCode(error.getCodes());
		return new ApiErrorResponse.FieldError(field, code, validationMessage(code));
	}

	private static ApiErrorResponse.FieldError toFieldError(ConstraintViolation<?> violation) {
		String field = violation.getPropertyPath().toString();
		int lastDot = field.lastIndexOf('.');
		if (lastDot >= 0) {
			field = field.substring(lastDot + 1);
		}
		ConstraintDescriptor<?> descriptor = violation.getConstraintDescriptor();
		String code = validationCode(descriptor.getAnnotation().annotationType().getSimpleName());
		return new ApiErrorResponse.FieldError(field, code, validationMessage(code));
	}

	private static String validationCode(String... codes) {
		for (String code : codes) {
			if (code.contains("NotBlank") || code.contains("NotNull") || code.contains("NotEmpty")) {
				return "REQUIRED";
			}
		}
		return "INVALID";
	}

	private static String validationMessage(String code) {
		return "REQUIRED".equals(code) ? "This field is required." : "This field is invalid.";
	}

	private static String parameterName(String parameterName) {
		return parameterName == null || parameterName.isBlank() ? "parameter" : parameterName;
	}

	private static ResponseEntity<ApiErrorResponse> response(
			ApiErrorCode errorCode,
			String message,
			List<ApiErrorResponse.FieldError> fieldErrors) {
		ApiErrorResponse body = new ApiErrorResponse(new ApiErrorResponse.ErrorDetails(
				errorCode.name(), message, UUID.randomUUID().toString(), fieldErrors));
		return ResponseEntity.status(errorCode.getHttpStatus()).body(body);
	}
}
