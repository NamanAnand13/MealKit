package com.mealbox.common.error;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

class ApiExceptionHandlerTests {

	private MockMvc mockMvc;

	@BeforeEach
	void setUp() {
		mockMvc = MockMvcBuilders.standaloneSetup(new TestController())
				.setControllerAdvice(new ApiExceptionHandler())
				.build();
	}

	@Test
	void serializesTheDocumentedErrorEnvelopeWithNoFieldErrors() throws Exception {
		mockMvc.perform(get("/test/serialized-response"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.error.code").value("NOT_FOUND"))
				.andExpect(jsonPath("$.error.message").value("The requested resource was not found."))
				.andExpect(jsonPath("$.error.correlationId").value("correlation-id"))
				.andExpect(jsonPath("$.error.fieldErrors").isArray())
				.andExpect(jsonPath("$.error.fieldErrors").isEmpty());
	}

	@Test
	void returnsSafeFieldErrorsForInvalidRequestBodies() throws Exception {
		mockMvc.perform(post("/test/validation")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"password\":\"\"}"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.error.code").value("VALIDATION_ERROR"))
				.andExpect(jsonPath("$.error.message").value("The request contains invalid fields."))
				.andExpect(jsonPath("$.error.fieldErrors[0].field").value("password"))
				.andExpect(jsonPath("$.error.fieldErrors[0].code").value("REQUIRED"))
				.andExpect(jsonPath("$.error.fieldErrors[0].message").value("This field is required."))
				.andExpect(jsonPath("$.error.correlationId").isString());
	}

	@Test
	void returnsConsistentValidationErrorForInvalidParameters() throws Exception {
		mockMvc.perform(get("/test/parameter").param("quantity", "0"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.error.code").value("VALIDATION_ERROR"))
				.andExpect(jsonPath("$.error.fieldErrors[0].code").value("INVALID"));
	}

	@Test
	void returnsSafeValidationErrorForMalformedJson() throws Exception {
		String malformedBody = "{\"password\":\"submitted-secret\",}";

		mockMvc.perform(post("/test/validation")
						.contentType(MediaType.APPLICATION_JSON)
						.content(malformedBody))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.error.code").value("VALIDATION_ERROR"))
				.andExpect(jsonPath("$.error.message").value("The request contains invalid fields."))
				.andExpect(result -> assertFalse(result.getResponse().getContentAsString()
						.contains("submitted-secret")));
	}

	@Test
	void mapsNotFoundAndConflictExceptionsToStableCodes() throws Exception {
		mockMvc.perform(get("/test/not-found"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.error.code").value("NOT_FOUND"))
				.andExpect(jsonPath("$.error.correlationId").isString());

		mockMvc.perform(get("/test/conflict"))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.error.code").value("STATE_CONFLICT"));
	}

	@Test
	void mapsAuthenticationAndAuthorizationExceptions() throws Exception {
		mockMvc.perform(get("/test/unauthenticated"))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.error.code").value("UNAUTHENTICATED"));

		mockMvc.perform(get("/test/forbidden"))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.error.code").value("FORBIDDEN"));
	}

	@Test
	void mapsPaymentProviderFailureAndUnavailabilityAccordingToTheContract() throws Exception {
		mockMvc.perform(get("/test/payment-failed"))
				.andExpect(status().is(422))
				.andExpect(jsonPath("$.error.code").value("PAYMENT_FAILED"));

		mockMvc.perform(get("/test/provider-unavailable"))
				.andExpect(status().isServiceUnavailable())
				.andExpect(jsonPath("$.error.code").value("PAYMENT_PROVIDER_UNAVAILABLE"));
	}

	@Test
	void returnsGenericInternalServerErrorForUnexpectedAndNonProviderOperationalFailures() throws Exception {
		mockMvc.perform(get("/test/unexpected"))
				.andExpect(status().isInternalServerError())
				.andExpect(jsonPath("$.error.code").value("INTERNAL_SERVER_ERROR"))
				.andExpect(jsonPath("$.error.message").value("An unexpected error occurred."))
				.andExpect(result -> assertFalse(result.getResponse().getContentAsString()
						.contains("private-database-detail")));

		mockMvc.perform(get("/test/operational-failure"))
				.andExpect(status().isInternalServerError())
				.andExpect(jsonPath("$.error.code").value("INTERNAL_SERVER_ERROR"))
				.andExpect(jsonPath("$.error.message").value("An unexpected error occurred."))
				.andExpect(result -> assertFalse(result.getResponse().getContentAsString()
						.contains("private operational detail")));
	}

	@Test
	void allErrorCategoriesUseTheSameTopLevelStructure() throws Exception {
		mockMvc.perform(get("/test/not-found"))
				.andExpect(jsonPath("$.error").exists())
				.andExpect(jsonPath("$.error.code").exists())
				.andExpect(jsonPath("$.error.message").exists())
				.andExpect(jsonPath("$.error.correlationId").exists())
				.andExpect(jsonPath("$.error.fieldErrors").isArray());
	}

	@RestController
	static class TestController {

		@GetMapping("/test/serialized-response")
		ApiErrorResponse serializedResponse() {
			return new ApiErrorResponse(new ApiErrorResponse.ErrorDetails(
					"NOT_FOUND", "The requested resource was not found.", "correlation-id", List.of()));
		}

		@PostMapping("/test/validation")
		String validate(@jakarta.validation.Valid @RequestBody ValidationRequest request) {
			return "ok";
		}

		@GetMapping("/test/parameter")
		String validateParameter(@RequestParam("quantity") @Min(1) int quantity) {
			return "ok";
		}

		@GetMapping("/test/not-found")
		void notFound() {
			throw new ApiException(ApiErrorCode.NOT_FOUND);
		}

		@GetMapping("/test/conflict")
		void conflict() {
			throw new ApiException(ApiErrorCode.STATE_CONFLICT);
		}

		@GetMapping("/test/unauthenticated")
		void unauthenticated() {
			throw new ApiException(ApiErrorCode.UNAUTHENTICATED);
		}

		@GetMapping("/test/forbidden")
		void forbidden() {
			throw new ApiException(ApiErrorCode.FORBIDDEN);
		}

		@GetMapping("/test/payment-failed")
		void paymentFailed() {
			throw new ApiException(ApiErrorCode.PAYMENT_FAILED);
		}

		@GetMapping("/test/provider-unavailable")
		void providerUnavailable() {
			throw new ApiException(ApiErrorCode.PAYMENT_PROVIDER_UNAVAILABLE);
		}

		@GetMapping("/test/unexpected")
		void unexpected() {
			throw new IllegalStateException("private-database-detail");
		}

		@GetMapping("/test/operational-failure")
		void operationalFailure() {
			throw new ApiException(ApiErrorCode.INTERNAL_SERVER_ERROR, "private operational detail");
		}

		record ValidationRequest(@NotBlank String password) {
		}
	}
}
