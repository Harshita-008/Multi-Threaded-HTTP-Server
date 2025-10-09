package src.http;

import java.text.SimpleDateFormat;
import java.util.*;

public class ResponseBuilder {  
    // Method with 3 parameters (backward compatibility)
    public static HttpResponse build(String status, String contentType, byte[] body) {
        return build(status, contentType, body, null);
    }
    
    // Main method with 4 parameters (with extra headers)
    public static HttpResponse build(String status, String contentType, byte[] body, Map<String, String> extraHeaders) {
        HttpResponse response = new HttpResponse();
        response.setStatus(status);
        
        // Standard headers that should be in every response
        response.addHeader("Date", getServerTime());
        response.addHeader("Server", "Multi-threaded HTTP Server");
        response.addHeader("Content-Type", contentType);
        response.addHeader("Content-Length", String.valueOf(body != null ? body.length : 0));
        
        // Add any extra headers (Connection, Keep-Alive, Content-Disposition, etc.)
        if (extraHeaders != null) {
            for (Map.Entry<String, String> entry : extraHeaders.entrySet()) {
                response.addHeader(entry.getKey(), entry.getValue());
            }
        }
        
        response.setBody(body != null ? body : new byte[0]);
        return response;
    }

    public static String getServerTime() {
        SimpleDateFormat dateFormat = new SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss z", Locale.US);
        dateFormat.setTimeZone(TimeZone.getTimeZone("GMT"));
        return dateFormat.format(new Date());
    }
}