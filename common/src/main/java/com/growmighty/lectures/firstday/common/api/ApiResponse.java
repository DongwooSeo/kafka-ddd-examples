package com.growmighty.lectures.firstday.common.api;

import com.growmighty.lectures.firstday.common.exception.ErrorCode;

/**
 * API 공통 응답 봉투(envelope) — 모든 서비스가 공유한다.
 *
 * <p>모든 API 가 같은 모양으로 응답하면 클라이언트가 일관되게 처리할 수 있다:
 * <pre>
 *  성공: { "success": true,  "data": {...},  "error": null }
 *  실패: { "success": false, "data": null,   "error": { "code": "ORDER-001", "message": "..." } }
 * </pre>
 *
 * <p>공통 응답은 "표현 계층의 언어"다. 유스케이스(응용 계층)는
 * ApiResponse 의 존재를 모른다 — 감싸는 일은 컨트롤러/예외 핸들러의 몫.
 */
public record ApiResponse<T>(
        boolean success,
        T data,
        ApiError error
) {

    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(true, data, null);
    }

    public static ApiResponse<Void> error(ErrorCode errorCode) {
        return new ApiResponse<>(false, null, new ApiError(errorCode.getCode(), errorCode.getMessage()));
    }

    /** 기본 메시지 대신 상세 메시지를 담고 싶을 때 */
    public static ApiResponse<Void> error(ErrorCode errorCode, String message) {
        return new ApiResponse<>(false, null, new ApiError(errorCode.getCode(), message));
    }

    public record ApiError(String code, String message) {
    }
}
