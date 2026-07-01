package not_needed;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RequestParser2 {
    public static RequestInfo parseRequest(BufferedReader reader) throws IOException {
        // 1. Read the first request line
        String requestLine = reader.readLine();
        if (requestLine == null || requestLine.isEmpty())
            return null;

        String[] firstLine = requestLine.split(" ");
        if (firstLine.length < 2) 
            return null;
            
        String httpCommand = firstLine[0];
        String uri = firstLine[1];

        // 2. Read headers and extract Content-Length if it exists
        String line;
        int contentLength = 0;
        while ((line = reader.readLine()) != null && !line.isEmpty()) {
            if (line.toLowerCase().startsWith("content-length:")) {
                try {
                    contentLength = Integer.parseInt(line.substring(line.indexOf(':') + 1).trim());
                } catch (NumberFormatException e) {
                    contentLength = 0;
                }
            }
        }

        // 3. Parse URI and query parameters (?id=123&name=test)
        Map<String, String> parameters = new HashMap<>();
        String path = uri;
        int questionMark = uri.indexOf('?');

        if (questionMark != -1) {
            path = uri.substring(0, questionMark);
            String query = uri.substring(questionMark + 1);

            for (String pair : query.split("&")) {
                String[] kv = pair.split("=", 2);
                if (kv.length == 2)
                    parameters.put(kv[0], kv[1]);
            }
        }

        // 4. Parse URI segments (split by '/')
        String[] rawSegments = path.split("/");
        List<String> segments = new ArrayList<>();
        for (String s : rawSegments) {
            if (!s.isEmpty())
                segments.add(s);
        }
        String[] uriSegments = segments.toArray(new String[0]);

        // 5. Read extra parameters (if they exist)
        while ((line = reader.readLine()) != null && !line.isEmpty()) {
            int equals = line.indexOf('=');
            if (equals != -1) {
                String key = line.substring(0, equals).trim();
                String value = line.substring(equals + 1).trim();
                parameters.put(key, value);
            }
        }

        // 6. Read content strictly based on stream availability and format
        StringBuilder bodyBuilder = new StringBuilder();
        int ch;
        while ((ch = reader.read()) != -1) {
            bodyBuilder.append((char) ch);
        }

        byte[] content = bodyBuilder.toString().getBytes();

        return new RequestInfo(httpCommand, uri, uriSegments, parameters, content);
    }
    
    public static class RequestInfo {
        private final String httpCommand;
        private final String uri;
        private final String[] uriSegments;
        private final Map<String, String> parameters;
        private final byte[] content;

        public RequestInfo(String httpCommand, String uri, String[] uriSegments, Map<String, String> parameters, byte[] content) {
            this.httpCommand = httpCommand;
            this.uri = uri;
            this.uriSegments = uriSegments;
            this.parameters = parameters;
            this.content = content;
        }

        public String getHttpCommand() { return httpCommand; }
        public String getUri() { return uri; }
        public String[] getUriSegments() { return uriSegments; }
        public Map<String, String> getParameters() { return parameters; }
        public byte[] getContent() { return content; }
    }
}
