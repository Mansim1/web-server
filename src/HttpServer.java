
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;

public class HttpServer {

    private ServerSocket serverSocket;

    public void start(int port) throws IOException {
        //create server socket
         //inside infinite loop
          //Wait for a client to connect
          //Accept the socket
          //Pass it to a handler method

          System.out.println("Server Started at Port: " + port);
          serverSocket = new ServerSocket(port);
          while (true) { 
           Socket clientSocket = serverSocket.accept();
           handleClient(clientSocket);   
          }
    }

    private void handleClient(Socket clientSocket) {
        new Thread(() -> {
            try (
                InputStream input = clientSocket.getInputStream();
                OutputStream output = clientSocket.getOutputStream();
                BufferedReader reader = new BufferedReader(new InputStreamReader(input));
            ) {
                // Parse Request Line
                String requestLine = reader.readLine();
                System.out.println("Request: " + requestLine);

                String[] tokens = requestLine.split(" ");
                String method = tokens[0];
                String path = tokens[1];

                File file = new File("public" + path);
                if (file.isDirectory()) file = new File(file, "index.html");

                if (file.exists()) {
                    String contentType = guessContentType(file.getName());
                    byte[] fileBytes = readFileBytes(file);

                    output.write(("HTTP/1.1 200 OK\r\n").getBytes());
                    output.write(("Content-Type: " + contentType + "\r\n").getBytes());
                    output.write(("Content-Length: " + fileBytes.length + "\r\n").getBytes());
                    output.write("\r\n".getBytes());
                    output.write(fileBytes);
                } else {
                    String notFound = "<h1>404 Not Found</h1>";
                    output.write(("HTTP/1.1 404 Not Found\r\n").getBytes());
                    output.write(("Content-Type: text/html\r\n").getBytes());
                    output.write(("Content-Length: " + notFound.length() + "\r\n").getBytes());
                    output.write("\r\n".getBytes());
                    output.write(notFound.getBytes());
                }

                output.flush();
                clientSocket.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    private byte[] readFileBytes(File file) throws IOException {
        return java.nio.file.Files.readAllBytes(file.toPath());
    }

    private String guessContentType(String fileName) {
        if (fileName.endsWith(".html")) return "text/html";
        if (fileName.endsWith(".css")) return "text/css";
        if (fileName.endsWith(".js")) return "application/javascript";
        if (fileName.endsWith(".png")) return "image/png";
        if (fileName.endsWith(".jpg") || fileName.endsWith(".jpeg")) return "image/jpeg";
        return "application/octet-stream";
    }

}
