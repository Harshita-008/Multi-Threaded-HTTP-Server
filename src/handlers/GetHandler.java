package src.handlers;

import src.config.ServerConfig;
import src.http.*;
import src.utils.FileUtils;
import src.utils.Logger;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

public class GetHandler {   
    public static HttpResponse handle(HttpRequest request, ServerConfig config, String threadName) {
        try {
            String resourcePath = request.getPath().equals("/") ? "/index.html" : request.getPath();
            
            // Security: Path traversal check
            File file;
            try {
                file = FileUtils.getSafeFile(resourcePath);
            } catch (SecurityException e) {
                Logger.error(threadName + " Security: Blocked path traversal attempt: " + resourcePath);
                return ErrorHandler.forbidden();
            }

            // Check if file exists
            if (!file.exists()) {
                Logger.error(threadName + " File not found: " + resourcePath);
                return ErrorHandler.notFound();
            }

            // Check if file type is supported
            String extension = FileUtils.getFileExtension(file.getName());
            if (!FileUtils.isSupportedType(extension)) {
                Logger.error(threadName + " Unsupported file type: " + extension);
                return ErrorHandler.unsupportedMedia();
            }

            // Read file
            byte[] fileBytes = FileUtils.readFile(file);
            String contentType = FileUtils.getContentType(file.getName());
            boolean isBinary = FileUtils.isBinaryDownload(file.getName());

            Map<String, String> extraHeaders = new HashMap<>();
            
            // Add Content-Disposition for binary files (triggers download)
            if (isBinary) {
                extraHeaders.put("Content-Disposition", "attachment; filename=\"" + file.getName() + "\"");
                Logger.info(threadName + " Sending binary file: " + file.getName() + " (" + fileBytes.length + " bytes)");
            } else {
                Logger.info(threadName + " Serving HTML file: " + file.getName() + " (" + fileBytes.length + " bytes)");
            }

            HttpResponse response = ResponseBuilder.build(StatusCode.OK, contentType, fileBytes, extraHeaders);
            Logger.info(threadName + " Response: 200 OK (" + fileBytes.length + " bytes transferred)");
            
            return response;
            
        } catch (Exception e) {
            Logger.error("Internal error in GetHandler: " + e.getMessage());
            return ErrorHandler.internalServerError();
        }
    }
}