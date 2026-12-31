package com.mealbox.common.error;

import org.springframework.http.HttpStatus;

public enum ApiErrorCode {
	VALIDATION_ERROR(HttpStatus.BAD_REQUEST, "The request contains invalid fields."),
	UNAUTHENTICATED(HttpStatus.UNAUTHORIZED, "Authentication is required or invalid."),
	FORBIDDEN(HttpStatus.FORBIDDEN, "You are not authorized to perform this action."),
	NOT_FOUND(HttpStatus.NOT_FOUND, "The requested resource was not found."),
	IDEMPOTENCY_CONFLICT(HttpStatus.CONFLICT, "The request conflicts with an existing operation."),
	STATE_CONFLICT(HttpStatus.CONFLICT, "The resource state does not allow this operation."),
	CONCURRENCY_CONFLICT(HttpStatus.CONFLICT, "The resource changed before the operation could complete."),
	PAYMENT_FAILED(HttpStatus.UNPROCESSABLE_CONTENT, "The payment could not be completed."),
	PAYMENT_PROVIDER_UNAVAILABLE(HttpStatus.SERVICE_UNAVAILABLE,
			"The payment provider is temporarily unavailable."),
	INTERNAL_SERVER_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred.");

	private final HttpStatus httpStatus;
	private final String defaultMessage;

	ApiErrorCode(HttpStatus httpStatus, String defaultMessage) {
		this.httpStatus = httpStatus;
		this.defaultMessage = defaultMessage;
	}

	public HttpStatus getHttpStatus() {
		return httpStatus;
	}

	public String getDefaultMessage() {
		return defaultMessage;
	}
}
