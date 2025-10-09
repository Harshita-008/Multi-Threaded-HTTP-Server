package src.handlers;

import src.config.ServerConfig;
import src.http.*;
import src.utils.JsonUtils;
import src.utils.Logger;

import java.io.File;
import java.io.FileWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class PostHandler {   
    public static HttpResponse handle(HttpRequest request, ServerConfig config) {
        try {
            String contentType = request.getHeaders().getOrDefault("Content-Type", "").toLowerCase();
            
            // Check Content-Type
            if (!contentType.contains("application/json")) {
                Logger.error("Unsupported Content-Type for POST: " + contentType);
                return ErrorHandler.unsupportedMedia();
            }

            // Validate JSON
            if (!JsonUtils.isValidJson(request.getBody())) {
                Logger.error("Invalid JSON in POST request body");
                return ErrorHandler.badRequest();
            }

            // Create filename with timestamp and random ID
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String randomId = UUID.randomUUID().toString().substring(0, 4);
            String filename = "upload_" + timestamp + "_" + randomId + ".json";
            
            // Ensure uploads directory exists
            File uploadDir = new File("resources/uploads");
            if (!uploadDir.exists()) {
                uploadDir.mkdirs();
            }
            
            File file = new File(uploadDir, filename);

            // Write JSON to file
            try (FileWriter fw = new FileWriter(file, StandardCharsets.UTF_8)) {
                fw.write(request.getBody());
            }
            
            Logger.info("Created upload file: " + filename + " (" + request.getBody().length() + " bytes)");

            // Create response JSON
            String responseJson = String.format(
                "{ \"status\": \"success\", \"message\": \"File created successfully\", \"filepath\": \"/uploads/%s\" }",
                filename
            );

            Map<String, String> extraHeaders = new HashMap<>();
            HttpResponse response = ResponseBuilder.build(
                StatusCode.CREATED, 
                "application/json",
                responseJson.getBytes(StandardCharsets.UTF_8),
                extraHeaders
            );
            
            Logger.info("Response: 201 Created - " + filename);
            return response;

        } catch (Exception e) {
            Logger.error("Error in PostHandler: " + e.getMessage());
            return ErrorHandler.internalServerError();
        }
    }
}