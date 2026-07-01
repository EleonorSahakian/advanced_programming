package servlets;

import server.RequestParser;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

public class HtmlLoader implements Servlet {

    // Folder containing the HTML files to serve
    private final String htmlFolder;

    public HtmlLoader(String htmlFolder) {
        // Store the folder path
        this.htmlFolder = htmlFolder;
    }

    @Override
    public void handle(RequestParser.RequestInfo ri, OutputStream toClient) throws IOException {

        // Get URI path segments
        String[] segments = ri.getUriSegments();


        // Check that a filename was provided in the request
        if (segments.length < 2) {
            sendNotFound(toClient, "No file specified.");
            return;
        }


        // Extract requested filename
        String filename = segments[1];


        // Create a file object inside the HTML folder
        File file = new File(htmlFolder, filename);


        // Check if the requested file exists
        if (!file.exists()) {
            sendNotFound(toClient, "File " + filename + " not found.");
            return;
        }


        // Read the HTML file contents
        String body = Files.readString(file.toPath());


        // Convert response body to bytes
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);


        // Create HTTP success response header
        String header =
                "HTTP/1.1 200 OK\r\n" +
                        "Content-Type: text/html; charset=UTF-8\r\n" +
                        "Content-Length: " + bytes.length + "\r\n" +
                        "\r\n";


        // Send response header and HTML content
        toClient.write(header.getBytes());
        toClient.write(bytes);
    }


    private void sendNotFound(OutputStream out, String msg) throws IOException {

        // Create simple HTML error page
        String body =
                "<html><body><h2>" + msg + "</h2></body></html>";


        // Convert body to bytes
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);


        // Create HTTP 404 response header
        String header =
                "HTTP/1.1 404 Not Found\r\n" +
                        "Content-Type: text/html; charset=UTF-8\r\n" +
                        "Content-Length: " + bytes.length + "\r\n" +
                        "\r\n";


        // Send error response
        out.write(header.getBytes());
        out.write(bytes);
    }


    @Override
    public void close() {
        // No resources need to be released
    }
}