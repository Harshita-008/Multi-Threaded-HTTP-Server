package src.http;

import java.io.BufferedReader;
import java.io.IOException;

public class RequestParser {
    public static HttpRequest parse(BufferedReader reader) throws IOException {
        HttpRequest request = new HttpRequest();
        String line = reader.readLine();

        if (line == null || line.isBlank()) throw new IOException("Empty request");

        String[] requestLine = line.split(" ");
        request.setMethod(requestLine[0]);
        request.setPath(requestLine[1]);
        request.setVersion(requestLine[2]);

        while (!(line = reader.readLine()).isBlank()) {
            String[] header = line.split(":", 2);
            if (header.length == 2) {
                request.addHeader(header[0].trim(), header[1].trim());
            }
        }

        if ("POST".equalsIgnoreCase(request.getMethod())) {
            int contentLength = Integer.parseInt(request.getHeaders().getOrDefault("Content-Length", "0"));
            if (contentLength > 0) {
                char[] bodyChars = new char[contentLength];
                reader.read(bodyChars, 0, contentLength);
                request.setBody(new String(bodyChars));
            }
        }
        return request;
    }
}