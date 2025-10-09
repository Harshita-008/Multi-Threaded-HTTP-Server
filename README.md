# Multi-Threaded HTTP Server

A high-performance, multi-threaded HTTP server implemented in Java with support for concurrent client connections, HTTP/1.1 protocol, and file serving capabilities.

## 🚀 Project Overview

This HTTP server is designed to handle multiple concurrent client connections efficiently using a thread pool architecture. It supports both GET and POST requests, serves static files from a resources directory, and implements HTTP/1.1 features including persistent connections (keep-alive).

### Key Features

- **Multi-threading**: Concurrent request handling with configurable thread pool
- **HTTP/1.1 Support**: Full protocol compliance with persistent connections
- **File Serving**: Static file serving with MIME type detection and security
- **JSON Upload**: POST endpoint for JSON data upload and storage
- **Security**: Path traversal protection and host header validation
- **Monitoring**: Real-time thread pool status and connection monitoring
- **Error Handling**: Comprehensive HTTP status code support
- **Logging**: Detailed request/response logging with timestamps

## 📁 Project Structure

```
Multi-Threaded HTTP Server/
├── src/                          # Source code directory
│   ├── config/                   # Server configuration
│   │   └── ServerConfig.java     # Configuration management
│   ├── handlers/                 # HTTP request handlers
│   │   ├── GetHandler.java       # GET request handler
│   │   ├── PostHandler.java      # POST request handler
│   │   └── ErrorHandler.java     # Error response handler
│   ├── http/                     # HTTP protocol components
│   │   ├── HttpRequest.java      # HTTP request model
│   │   ├── HttpResponse.java     # HTTP response model
│   │   ├── RequestParser.java    # HTTP request parser
│   │   ├── ResponseBuilder.java  # HTTP response builder
│   │   └── StatusCode.java       # HTTP status codes
│   ├── server/                   # Core server components
│   │   ├── HttpServer.java       # Main server class
│   │   ├── ClientHandler.java    # Client connection handler
│   │   ├── ThreadPool.java       # Thread pool management
│   │   └── ConnectionQueue.java  # Connection queue (if needed)
│   ├── utils/                    # Utility classes
│   │   ├── FileUtils.java        # File operations and security
│   │   ├── JsonUtils.java        # JSON validation
│   │   └── Logger.java           # Logging utility
│   └── Main.java                 # Application entry point
├── resources/                    # Static files served by server
│   ├── index.html               # Default homepage
│   ├── about.html               # About page
│   ├── contact.html             # Contact page
│   ├── *.png, *.jpg            # Image files
│   ├── *.txt                   # Text files
│   └── uploads/                 # Directory for uploaded JSON files
│       └── file.json           # Example uploaded file
└── bin/                         # Compiled class files
```

## 🛠️ Installation & Setup

### Prerequisites

- **Java Development Kit (JDK) 8 or higher**
- **Command line interface** (Terminal/Command Prompt)
- **Text editor** (optional, for code modifications)

### Step-by-Step Installation

1. **Clone or Download the Project**
   ```bash
   # If using Git
   git clone <repository-url>
   cd "Multi-Threaded HTTP Server"
   
   # Or simply navigate to the project directory
   cd "C:\Users\harsh\Documents\Projects\Server\Multi-Threaded HTTP Server"
   ```

2. **Verify Java Installation**
   ```bash
   java -version
   javac -version
   ```
   Ensure both commands show Java 8 or higher.

3. **Compile the Project**
   ```bash
   # Compile all Java files
   javac -d bin src/**/*.java
   
   # Alternative: Compile from src directory
   cd src
   javac -d ../bin **/*.java
   cd ..
   ```

4. **Verify Compilation**
   ```bash
   # Check if class files were created
   dir bin\src
   ```

## 🚀 Running the Server

### Basic Usage

```bash
# Run with default settings (port 8080, host 127.0.0.1, 10 threads)
java -cp bin src.Main

# Run with custom port
java -cp bin src.Main 9000

# Run with custom port and host
java -cp bin src.Main 9000 0.0.0.0

# Run with custom port, host, and thread count
java -cp bin src.Main 9000 0.0.0.0 20
```

### Command Line Arguments

| Argument | Description | Default | Example |
|----------|-------------|---------|---------|
| `port` | Server port number | 8080 | 9000 |
| `host` | Server host address | 127.0.0.1 | 0.0.0.0 |
| `maxThreads` | Maximum thread pool size | 10 | 20 |

### Example Commands

```bash
# Development server (localhost only)
java -cp bin src.Main

# Production server (accessible from network)
java -cp bin src.Main 8080 0.0.0.0 25

# High-performance server
java -cp bin src.Main 80 0.0.0.0 50
```

## 📖 API Documentation

### Supported HTTP Methods

#### GET Request
- **Purpose**: Retrieve static files from the server
- **Supported Files**: HTML, TXT, PNG, JPG, JPEG
- **Security**: Path traversal protection enabled
- **Binary Files**: Served with `Content-Disposition: attachment` header

**Example:**
```bash
curl http://localhost:8080/
curl http://localhost:8080/index.html
curl http://localhost:8080/photo1.jpg
```

#### POST Request
- **Purpose**: Upload JSON data to the server
- **Content-Type**: Must be `application/json`
- **Response**: JSON confirmation with file path
- **Storage**: Files saved in `resources/uploads/` directory

**Example:**
```bash
curl -X POST http://localhost:8080/ \
  -H "Content-Type: application/json" \
  -d '{"name": "John", "age": 30}'
```

### HTTP Status Codes

| Code | Status | Description |
|------|--------|-------------|
| 200 | OK | Request successful |
| 201 | Created | File created successfully |
| 400 | Bad Request | Invalid request format |
| 403 | Forbidden | Access denied (host mismatch/path traversal) |
| 404 | Not Found | File not found |
| 405 | Method Not Allowed | Unsupported HTTP method |
| 415 | Unsupported Media Type | Invalid content type |
| 500 | Internal Server Error | Server error |
| 503 | Service Unavailable | Server overloaded |

### Response Headers

The server automatically includes these headers in responses:

- `Date`: Server timestamp (GMT)
- `Server`: "Multi-threaded HTTP Server"
- `Content-Type`: MIME type of the content
- `Content-Length`: Size of the response body
- `Connection`: Connection management (keep-alive/close)
- `Keep-Alive`: Connection timeout and max requests (for persistent connections)
- `Content-Disposition`: Attachment for binary files

## 🔧 Configuration

### Server Configuration

The server can be configured through command line arguments or by modifying `ServerConfig.java`:

```java
// Default configuration
private int port = 8080;
private String host = "127.0.0.1";
private int maxThreads = 10;

// Custom configuration
ServerConfig config = new ServerConfig(new String[]{"9000", "0.0.0.0", "20"});
```

### File Type Support

Supported file extensions and their MIME types:

| Extension | MIME Type | Binary Download |
|-----------|-----------|-----------------|
| .html | text/html; charset=utf-8 | No |
| .txt | application/octet-stream | Yes |
| .png | application/octet-stream | Yes |
| .jpg/.jpeg | application/octet-stream | Yes |

### Thread Pool Settings

- **Default Thread Pool Size**: 10 threads
- **Queue Management**: Automatic overflow handling
- **Monitoring**: Real-time status logging every 5 seconds
- **Connection Timeout**: 30 seconds for keep-alive connections
- **Max Persistent Requests**: 100 requests per connection

## 🔒 Security Features

### Path Traversal Protection
- Prevents access to files outside the `resources/` directory
- Canonical path validation to block `../` attacks
- Security exceptions logged for monitoring

### Host Header Validation
- Validates `Host` header matches server configuration
- Prevents host header injection attacks
- Returns 403 Forbidden for invalid hosts

### File Type Restrictions
- Only serves predefined file types
- Blocks execution of unsupported files
- Binary files served with attachment headers

## 📊 Monitoring & Logging

### Log Format
```
[2024-01-15 14:30:25] INFO: HTTP Server started on http://127.0.0.1:8080
[2024-01-15 14:30:25] INFO: Thread pool size: 10
[2024-01-15 14:30:25] INFO: Serving files from 'resources' directory
[2024-01-15 14:30:30] INFO: Connection from /127.0.0.1:54321
[2024-01-15 14:30:30] INFO: [Thread-Thread[pool-1-thread-1,5,main]] Request: GET / HTTP/1.1
```

### Thread Pool Monitoring
- Active thread count tracking
- Queue length monitoring
- Automatic status reporting every 5 seconds
- Connection timeout notifications

## 🧪 Testing the Server

### Basic Functionality Tests

1. **Start the server:**
   ```bash
   java -cp bin src.Main
   ```

2. **Test GET requests:**
   ```bash
   # Test homepage
   curl http://localhost:8080/
   
   # Test specific files
   curl http://localhost:8080/about.html
   curl http://localhost:8080/logo.png
   ```

3. **Test POST requests:**
   ```bash
   # Upload JSON data
   curl -X POST http://localhost:8080/ \
     -H "Content-Type: application/json" \
     -d '{"test": "data", "number": 42}'
   ```

4. **Test error handling:**
   ```bash
   # Test 404 error
   curl http://localhost:8080/nonexistent.html
   
   # Test unsupported method
   curl -X PUT http://localhost:8080/
   ```

### Load Testing

For concurrent connection testing:

```bash
# Using Apache Bench (if available)
ab -n 1000 -c 10 http://localhost:8080/

# Using curl in a loop (basic test)
for i in {1..50}; do curl http://localhost:8080/ & done
```

## 🐛 Troubleshooting

### Common Issues

1. **Port Already in Use**
   ```
   Error: Address already in use
   Solution: Use a different port or kill the process using the port
   ```

2. **Compilation Errors**
   ```
   Error: Cannot find symbol
   Solution: Ensure all files are in the correct package structure
   ```

3. **File Not Found (404)**
   ```
   Error: File not found
   Solution: Check file exists in resources/ directory with correct name
   ```

4. **Thread Pool Saturation**
   ```
   Warning: Thread pool saturated, queuing connection
   Solution: Increase maxThreads parameter or optimize request handling
   ```

### Performance Optimization

1. **Increase Thread Pool Size**
   ```bash
   java -cp bin src.Main 8080 127.0.0.1 25
   ```

2. **Monitor Resource Usage**
   - Check CPU usage during high load
   - Monitor memory consumption
   - Watch for connection timeouts

3. **File System Optimization**
   - Use SSD storage for better file I/O
   - Keep resources directory organized
   - Consider file caching for frequently accessed files

## 🔄 Development

### Adding New Features

1. **New HTTP Methods**: Add handlers in `src/handlers/`
2. **File Types**: Update `FileUtils.java` with new MIME types
3. **Security**: Enhance validation in respective handler classes
4. **Monitoring**: Extend `Logger.java` for additional metrics

### Code Structure Guidelines

- **Separation of Concerns**: Each class has a specific responsibility
- **Error Handling**: Comprehensive error responses for all scenarios
- **Logging**: Detailed logging for debugging and monitoring
- **Thread Safety**: All components designed for concurrent access

## 📝 License

This project is created for educational and development purposes. Feel free to modify and extend according to your needs.