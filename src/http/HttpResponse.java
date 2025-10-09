package src.http;

import java.nio.charset.StandardCharsets;
import java.util.*;

public class HttpResponse {
    private String statusLine;
    private final Map<String, String> headers = new LinkedHashMap<>();
    private byte[] body;

    public void setStatus(String status) { this.statusLine = status; }
    public void addHeader(String key, String value) { headers.put(key, value); }
    public void setBody(String body) { this.body = body.getBytes(StandardCharsets.UTF_8); }
    public void setBody(byte[] body) { this.body = body; }

    public byte[] toBytes() {
        StringBuilder response = new StringBuilder();
        response.append(statusLine).append("\r\n");
        for (Map.Entry<String, String> entry : headers.entrySet()) {
            response.append(entry.getKey()).append(": ").append(entry.getValue()).append("\r\n");
        }
        response.append("\r\n");

        byte[] headerBytes = response.toString().getBytes(StandardCharsets.UTF_8);
        byte[] responseBytes = new byte[headerBytes.length + (body != null ? body.length : 0)];

        System.arraycopy(headerBytes, 0, responseBytes, 0, headerBytes.length);
        if (body != null) {
            System.arraycopy(body, 0, responseBytes, headerBytes.length, body.length);
        }
        return responseBytes;
    }
}