package dev.mps.common.response;

import dev.mps.common.exception.ErrorCode;
import lombok.Getter;
import org.springframework.http.ResponseEntity;

@Getter
public class ApiResponse<T> {

    private final boolean success;
    private final int code;
    private final String message;
    private final T data;

    private ApiResponse(boolean success, int code, String message, T data) {
        this.success = success;
        this.code = code;
        this.message = message;
        this.data = data;
    }

    // 성공
    public static <T> ResponseEntity<ApiResponse<T>> success(SuccessCode successCode, T data) {
        ApiResponse<T> response = new ApiResponse<>(true, successCode.getCode(), successCode.getMessage(), data);
        return ResponseEntity.status(successCode.getHttpStatus()).body(response);
    }

    // 실패
    public static ResponseEntity<ApiResponse<Void>> error(ErrorCode errorCode) {
        ApiResponse<Void> response = new ApiResponse<>(false, errorCode.getCode(), errorCode.getMessage(), null);
        return ResponseEntity.status(errorCode.getHttpStatus()).body(response);
    }

    public static ResponseEntity<ApiResponse<Void>> error(ErrorCode errorCode, String message) {
        ApiResponse<Void> response = new ApiResponse<>(false, errorCode.getCode(), message, null);
        return ResponseEntity.status(errorCode.getHttpStatus()).body(response);
    }

    public static <T> ResponseEntity<ApiResponse<T>> validationError(ErrorCode errorCode, T data) {
        ApiResponse<T> response = new ApiResponse<>(false, errorCode.getCode(), errorCode.getMessage(), data);
        return ResponseEntity.status(errorCode.getHttpStatus()).body(response);
    }

    public static ApiResponse<Void> buildErrorBody(ErrorCode errorCode) {
        return new ApiResponse<>(false, errorCode.getCode(), errorCode.getMessage(), null);
    }

}
