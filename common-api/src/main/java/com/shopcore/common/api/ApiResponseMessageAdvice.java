package com.shopcore.common.api;

import lombok.RequiredArgsConstructor;
import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

/** ApiResponse icindeki mesaj anahtarini istegin diline cevirir. */
@RestControllerAdvice
@RequiredArgsConstructor
public class ApiResponseMessageAdvice implements ResponseBodyAdvice<Object> {

    private final Messages messages;

    @Override
    public boolean supports(MethodParameter returnType,
                            Class<? extends HttpMessageConverter<?>> converterType) {
        return true;
    }

    @Override
    public Object beforeBodyWrite(Object body, MethodParameter returnType,
        MediaType selectedContentType,
        Class<? extends HttpMessageConverter<?>> selectedConverterType,
        ServerHttpRequest request, ServerHttpResponse response) {
            if (body instanceof ApiResponse<?> apiResponse && apiResponse.message() != null) {
                return apiResponse.withMessage(messages.resolve(apiResponse.message()));
            }
            return body;
    }
}