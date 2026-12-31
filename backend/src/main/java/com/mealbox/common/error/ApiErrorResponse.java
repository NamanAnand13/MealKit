package com.mealbox.common.error;

import java.util.List;

public record ApiErrorResponse(ErrorDetails error) {

	public record ErrorDetails(String code, String message, String correlationId, List<FieldError> fieldErrors) {
	}

	public record FieldError(String field, String code, String message) {
	}
}
