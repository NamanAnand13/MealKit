package com.mealbox.common.error;

import java.util.Objects;

public class ApiException extends RuntimeException {

	private final ApiErrorCode errorCode;

	public ApiException(ApiErrorCode errorCode) {
		this(errorCode, Objects.requireNonNull(errorCode).getDefaultMessage());
	}

	public ApiException(ApiErrorCode errorCode, String safeMessage) {
		super(Objects.requireNonNull(safeMessage));
		this.errorCode = Objects.requireNonNull(errorCode);
	}

	public ApiErrorCode getErrorCode() {
		return errorCode;
	}
}
