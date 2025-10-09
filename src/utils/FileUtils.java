package src.utils;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class FileUtils {
    private static final String BASE_DIR = "resources";
    private static final Set<String> SUPPORTED_TYPES = new HashSet<>(Arrays.asList(
        "html", "txt", "png", "jpg", "jpeg"
    ));
    private static final Set<String> BINARY_TYPES = new HashSet<>(Arrays.asList(
        "txt", "png", "jpg", "jpeg"
    ));

    /**
     * Get a file safely, preventing path traversal attacks
     */
    public static File getSafeFile(String path) throws IOException {
        File baseDir = new File(BASE_DIR).getCanonicalFile();
        File file = new File(BASE_DIR, path).getCanonicalFile();
        
        if (!file.getPath().startsWith(baseDir.getPath())) {
            throw new SecurityException("Path traversal detected: " + path);
        }
        
        return file;
    }

    /**
     * Read file as binary
     */
    public static byte[] readFile(File file) throws IOException {
        return Files.readAllBytes(file.toPath());
    }

    /**
     * Get file extension
     */
    public static String getFileExtension(String filename) {
        int lastDot = filename.lastIndexOf('.');
        if (lastDot == -1) return "";
        return filename.substring(lastDot + 1).toLowerCase();
    }

    /**
     * Check if file type is supported
     */
    public static boolean isSupportedType(String extension) {
        return SUPPORTED_TYPES.contains(extension.toLowerCase());
    }

    /**
     * Check if file should be sent as binary download (with Content-Disposition)
     */
    public static boolean isBinaryDownload(String filename) {
        String extension = getFileExtension(filename);
        return BINARY_TYPES.contains(extension);
    }

    /**
     * Get appropriate Content-Type for file
     */
    public static String getContentType(String filename) {
        String extension = getFileExtension(filename);
        
        switch (extension) {
            case "html":
                return "text/html; charset=utf-8";
            case "txt":
            case "png":
            case "jpg":
            case "jpeg":
                return "application/octet-stream";
            default:
                return "application/octet-stream";
        }
    }
}