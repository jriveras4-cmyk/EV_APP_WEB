package com.mercado.inventario.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {
    private boolean success;
    private T data;
    private String message;
    private Object meta;
    private List<ErrorItem> errors; // solo se llena en 400

    public ApiResponse(boolean success, T data, String message, Object meta) {
        this.success = success;
        this.data = data;
        this.message = message;
        this.meta = meta;
    }

    public static <T> ApiResponse<T> ok(T data, String message, Object meta) {
        return new ApiResponse<>(true, data, message, meta);
    }

    public static <T> ApiResponse<T> error(String message) {
        return new ApiResponse<>(false, null, message, null);
    }

    public static ApiResponse<Object> validationError(String message, List<ErrorItem> errors) {
        ApiResponse<Object> r = new ApiResponse<>(false, null, message, null);
        r.setErrors(errors);
        return r;
    }

    public boolean isSuccess() { return success; }
    public T getData() { return data; }
    public String getMessage() { return message; }
    public Object getMeta() { return meta; }
    public List<ErrorItem> getErrors() { return errors; }
    public void setErrors(List<ErrorItem> errors) { this.errors = errors; }

    public record ErrorItem(String field, String message) {}
}
