package server;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class RequestParser {

    public static RequestInfo parseRequest(BufferedReader reader) throws IOException {

        // Read the first line of the HTTP request
        // Format: METHOD URI VERSION
        String requestLine = reader.readLine();

        // No request was received
        if (requestLine == null)
            return null;

        // Split request line into its parts
        String[] firstLine = requestLine.split(" ");

        // HTTP method (GET, POST, DELETE, etc.)
        String httpCommand = firstLine[0];

        // Requested URI
        String uri = firstLine[1];


        // Read HTTP headers
        int contentLength = 0;
        String line;

        while ((line = reader.readLine()) != null && !line.isEmpty()) {

            // Find body size if provided
            if (line.startsWith("Content-Length:")) {
                contentLength = Integer.parseInt(
                        line.substring("Content-Length:".length()).trim()
                );
            }
        }


        // Extract parameters from the URI query string
        Map<String,String> parameters = new HashMap<>();

        String path = uri;
        int qm = uri.indexOf('?');

        if (qm != -1) {

            // Keep only the path part
            path = uri.substring(0, qm);

            // Parse query parameters
            String query = uri.substring(qm + 1);

            for (String pair : query.split("&")) {

                String[] kv = pair.split("=", 2);

                if (kv.length == 2) {
                    parameters.put(kv[0], kv[1]);
                }
            }
        }


        // Split URI into path segments
        String[] uriSegments = path.substring(1).split("/");


        // Store request body
        byte[] content = new byte[0];


        // Read body if Content-Length exists
        if (contentLength > 0) {

            char[] buf = new char[contentLength];

            int read = reader.read(buf, 0, contentLength);

            if (read > 0) {

                // Convert body to bytes
                String bodyText = new String(buf, 0, read);

                content = bodyText.getBytes(StandardCharsets.UTF_8);


                // Parse POST body parameters
                for (String pair : bodyText.split("&")) {

                    String[] kv = pair.split("=", 2);

                    if (kv.length == 2) {
                        parameters.put(kv[0], kv[1]);
                    }
                }
            }
        }


        // Create and return parsed request information
        return new RequestInfo(
                httpCommand,
                uri,
                uriSegments,
                parameters,
                content
        );
    }


    /**
     * Stores all parsed HTTP request information.
     */
    public static class RequestInfo {

        // HTTP method
        private final String httpCommand;

        // Full requested URI
        private final String uri;

        // URI split into separate path parts
        private final String[] uriSegments;

        // Query/body parameters
        private final Map<String, String> parameters;

        // Request body content
        private final byte[] content;


        public RequestInfo(
                String httpCommand,
                String uri,
                String[] uriSegments,
                Map<String, String> parameters,
                byte[] content
        ) {

            // Save request data
            this.httpCommand = httpCommand;
            this.uri = uri;
            this.uriSegments = uriSegments;
            this.parameters = parameters;
            this.content = content;
        }


        public String getHttpCommand() {
            // Return HTTP method
            return httpCommand;
        }


        public String getUri() {
            // Return requested URI
            return uri;
        }


        public String[] getUriSegments() {
            // Return URI path segments
            return uriSegments;
        }


        public Map<String, String> getParameters() {
            // Return request parameters
            return parameters;
        }


        public byte[] getContent() {
            // Return request body
            return content;
        }
    }
}