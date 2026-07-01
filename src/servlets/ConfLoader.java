package servlets;

import server.RequestParser.RequestInfo;
import server.GenericConfig;
import configs.Graph;
import graph.TopicManagerSingleton;
import views.HtmlGraphWriter;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public class ConfLoader implements Servlet {

    // Currently active configuration
    private GenericConfig currentConfig = null;

    @Override
    public void handle(RequestInfo ri, OutputStream toClient) throws IOException {

        // Close the currently running configuration before loading a new one
        if (currentConfig != null) {
            currentConfig.close();
        }


        // Retrieve the uploaded configuration text from the request parameters
        String confText = ri.getParameters().get("configText");


        // Check that a configuration was provided
        if (confText == null || confText.isEmpty()) {
            writeHtml(toClient, "<h3>No configuration provided.</h3>");
            return;
        }


        // Decode URL-encoded configuration content
        confText = java.net.URLDecoder.decode(
                confText,
                java.nio.charset.StandardCharsets.UTF_8
        );


        // Create a temporary file to store the configuration
        var tempFile = java.nio.file.Files.createTempFile(
                "uploaded_conf",
                ".conf"
        );


        // Write the configuration text into the temporary file
        java.nio.file.Files.write(
                tempFile,
                confText.getBytes(java.nio.charset.StandardCharsets.UTF_8)
        );


        // Remove all existing topics before loading the new configuration
        TopicManagerSingleton.get().clear();


        // Create and load the new configuration
        currentConfig = new GenericConfig();

        // Set the configuration file path
        currentConfig.setConfFile(tempFile.toString());

        // Create all agents defined in the file
        currentConfig.create();



        // Build a graph representation of the loaded topics
        Graph g = new Graph();

        g.createFromTopics();


        // Convert the graph into HTML representation
        var htmlLines = HtmlGraphWriter.getGraphHTML(g);

        String html = String.join("\n", htmlLines);


        // Send generated HTML back to the client
        writeHtml(toClient, html);
    }



    private void writeHtml(OutputStream out, String body) throws IOException {

        // Convert HTML response into bytes
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);


        // Build HTTP response header
        String header =
                "HTTP/1.1 200 OK\r\n" +
                        "Content-Type: text/html; charset=UTF-8\r\n" +
                        "Content-Length: " + bytes.length + "\r\n" +
                        "\r\n";


        // Send header and response body
        out.write(header.getBytes());
        out.write(bytes);
    }


    @Override
    public void close() throws IOException {

        // Close active configuration when servlet shuts down
        if (currentConfig != null) {
            currentConfig.close();
        }
    }
}