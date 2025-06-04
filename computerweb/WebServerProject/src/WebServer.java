import java.io.BufferedOutputStream;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.StringTokenizer;

public class WebServer {
    private static final int PORT = 8080;
    private static final String WEB_ROOT = System.getProperty("user.dir") + File.separator + "webroot";
    private static final String DEFAULT_FILE = "index.html";
    private static final String FILE_NOT_FOUND = "404.html";
    private static final String METHOD_NOT_SUPPORTED = "not_supported.html";

    public static void main(String[] args) {
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("Web服务器启动在端口: " + PORT);
            System.out.println("Web根目录: " + WEB_ROOT);

            while (true) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("接收到来自 " + clientSocket.getInetAddress() + ":" + clientSocket.getPort() + " 的连接");
                
                // 为每个客户端请求创建一个新线程处理
                Thread clientHandler = new Thread(new ClientHandler(clientSocket));
                clientHandler.start();
            }
        } catch (IOException e) {
            System.err.println("服务器启动失败，端口可能被占用: " + PORT);
            e.printStackTrace();
        }
    }

    private static class ClientHandler implements Runnable {
        private final Socket clientSocket;

        public ClientHandler(Socket socket) {
            this.clientSocket = socket;
        }

        @Override
        public void run() {
            try (
                PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true);
                BufferedOutputStream dataOut = new BufferedOutputStream(clientSocket.getOutputStream());
                BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()))
            ) {
                // 读取HTTP请求的第一行 (例如: GET /index.html HTTP/1.1)
                String inputLine = in.readLine();
                if (inputLine == null) {
                    return;
                }
                
                StringTokenizer tokenizer = new StringTokenizer(inputLine);
                String method = tokenizer.nextToken().toUpperCase(); // 获取HTTP方法
                String requestedFile = tokenizer.nextToken(); // 获取请求的文件

                // 处理请求
                if (method.equals("GET") || method.equals("HEAD")) {
                    // 提取请求的文件路径
                    String filePath = WEB_ROOT;
                    if (requestedFile.equals("/")) {
                        filePath += File.separator + DEFAULT_FILE;
                    } else {
                        filePath += requestedFile;
                    }
                    
                    File file = new File(filePath);
                    if (file.exists()) {
                        // 文件存在，返回200 OK响应
                        sendFileResponse(file, method, out, dataOut);
                    } else {
                        // 文件不存在，返回404 Not Found响应
                        sendErrorResponse(404, FILE_NOT_FOUND, out, dataOut);
                    }
                } else {
                    // 不支持的HTTP方法，返回501 Not Implemented响应
                    sendErrorResponse(501, METHOD_NOT_SUPPORTED, out, dataOut);
                }

                // 关闭客户端连接
                System.out.println("关闭与 " + clientSocket.getInetAddress() + " 的连接");
            } catch (IOException e) {
                System.err.println("处理客户端请求时发生错误: " + e.getMessage());
            } finally {
                try {
                    clientSocket.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }

        private void sendFileResponse(File file, String method, PrintWriter out, BufferedOutputStream dataOut) throws IOException {
            // 获取文件的MIME类型
            String contentType = "text/html";
            if (file.getName().endsWith(".jpg") || file.getName().endsWith(".jpeg")) {
                contentType = "image/jpeg";
            } else if (file.getName().endsWith(".png")) {
                contentType = "image/png";
            } else if (file.getName().endsWith(".css")) {
                contentType = "text/css";
            } else if (file.getName().endsWith(".js")) {
                contentType = "application/javascript";
            }

            // 准备HTTP响应头
            StringBuilder header = new StringBuilder();
            header.append("HTTP/1.1 200 OK\r\n");
            header.append("Date: ").append(new java.util.Date()).append("\r\n");
            header.append("Server: SimpleJavaWebServer/1.0\r\n");
            header.append("Content-Type: ").append(contentType).append("\r\n");
            header.append("Content-Length: ").append(file.length()).append("\r\n");
            header.append("Connection: close\r\n");
            header.append("\r\n"); // 空行表示头信息结束

            // 发送响应头
            out.print(header.toString());
            out.flush();

            // 如果是GET方法，发送文件内容
            if (method.equals("GET")) {
                try (FileInputStream fis = new FileInputStream(file)) {
                    byte[] buffer = new byte[4096];
                    int bytesRead;
                    while ((bytesRead = fis.read(buffer)) != -1) {
                        dataOut.write(buffer, 0, bytesRead);
                    }
                }
                dataOut.flush();
            }

            System.out.println("文件 " + file.getName() + " 已发送，大小: " + file.length() + " 字节");
        }

        private void sendErrorResponse(int statusCode, String errorPage, PrintWriter out, BufferedOutputStream dataOut) throws IOException {
            File errorFile = new File(WEB_ROOT + File.separator + errorPage);
            
            String statusLine;
            String statusMessage;
            
            switch (statusCode) {
                case 404:
                    statusLine = "HTTP/1.1 404 Not Found";
                    statusMessage = "404 Not Found";
                    break;
                case 501:
                    statusLine = "HTTP/1.1 501 Not Implemented";
                    statusMessage = "501 Not Implemented";
                    break;
                default:
                    statusLine = "HTTP/1.1 500 Internal Server Error";
                    statusMessage = "500 Internal Server Error";
                    break;
            }

            // 准备HTTP响应头
            StringBuilder header = new StringBuilder();
            header.append(statusLine).append("\r\n");
            header.append("Date: ").append(new java.util.Date()).append("\r\n");
            header.append("Server: SimpleJavaWebServer/1.0\r\n");
            header.append("Content-Type: text/html\r\n");
            if (errorFile.exists()) {
                header.append("Content-Length: ").append(errorFile.length()).append("\r\n");
            } else {
                header.append("Content-Length: 0\r\n");
            }
            header.append("Connection: close\r\n");
            header.append("\r\n"); // 空行表示头信息结束

            // 发送响应头
            out.print(header.toString());
            out.flush();

            // 如果错误页面存在，发送错误页面内容
            if (errorFile.exists()) {
                try (FileInputStream fis = new FileInputStream(errorFile)) {
                    byte[] buffer = new byte[4096];
                    int bytesRead;
                    while ((bytesRead = fis.read(buffer)) != -1) {
                        dataOut.write(buffer, 0, bytesRead);
                    }
                }
                dataOut.flush();
            }

            System.out.println("发送 " + statusMessage + " 响应");
        }
    }
}    