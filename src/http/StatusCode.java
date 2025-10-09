package src.http;

public class StatusCode {
    public static final String OK = "HTTP/1.1 200 OK";
    public static final String CREATED = "HTTP/1.1 201 Created";
    public static final String BAD_REQUEST = "HTTP/1.1 400 Bad Request";
    public static final String FORBIDDEN = "HTTP/1.1 403 Forbidden";
    public static final String NOT_FOUND = "HTTP/1.1 404 Not Found";
    public static final String METHOD_NOT_ALLOWED = "HTTP/1.1 405 Method Not Allowed";
    public static final String UNSUPPORTED_MEDIA = "HTTP/1.1 415 Unsupported Media Type";
    public static final String INTERNAL_SERVER_ERROR = "HTTP/1.1 500 Internal Server Error";
    public static final String SERVICE_UNAVAILABLE = "HTTP/1.1 503 Service Unavailable";
}