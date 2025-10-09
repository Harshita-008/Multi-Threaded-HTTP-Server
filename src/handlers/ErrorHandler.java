package src.handlers;

import java.nio.charset.StandardCharsets;
import src.http.*;

public class ErrorHandler {
    public static HttpResponse badRequest() {
        return simpleResponse(StatusCode.BAD_REQUEST, "400 Bad Request");
    }

    public static HttpResponse forbidden() {
        return simpleResponse(StatusCode.FORBIDDEN, "403 Forbidden");
    }

    public static HttpResponse notFound() {
        return simpleResponse(StatusCode.NOT_FOUND, "404 Not Found");
    }

    public static HttpResponse methodNotAllowed() {
        return simpleResponse(StatusCode.METHOD_NOT_ALLOWED, "405 Method Not Allowed");
    }

    public static HttpResponse unsupportedMedia() {
        return simpleResponse(StatusCode.UNSUPPORTED_MEDIA, "415 Unsupported Media Type");
    }

    public static HttpResponse internalServerError() {
        return simpleResponse(StatusCode.INTERNAL_SERVER_ERROR, "500 Internal Server Error");
    }

    public static HttpResponse serviceUnavailable() {
        HttpResponse response = simpleResponse(StatusCode.SERVICE_UNAVAILABLE, "503 Service Unavailable");
        response.addHeader("Retry-After", "5");
        return response;
    }

    private static HttpResponse simpleResponse(String status, String message) {
        byte[] body = message.getBytes(StandardCharsets.UTF_8);
        return ResponseBuilder.build(status, "text/plain; charset=utf-8", body);
    }
}