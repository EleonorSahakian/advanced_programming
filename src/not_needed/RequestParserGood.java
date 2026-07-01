package not_needed;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RequestParserGood {
	public static RequestInfo parseRequest(BufferedReader reader) throws IOException {
	    // Read request line
	    String requestLine = reader.readLine();
	    if (requestLine == null)
	        return null;

	    String[] firstLine = requestLine.split(" ");
	    String httpCommand = firstLine[0];
	    String uri = firstLine[1];

	    // Read headers (ignore them)
	    String line;
	    while ((line = reader.readLine()) != null && !line.isEmpty()) {
	        // Skip headers
	    }

	    // Parse URI and query parameters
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

	    // Parse URI segments
	    String[] rawSegments = path.split("/");
	    List<String> segments = new ArrayList<>();

	    for (String s : rawSegments) {
	        if (!s.isEmpty())
	            segments.add(s);
	    }

	    String[] uriSegments = segments.toArray(new String[0]);

	    // Read extra parameters (filename=...)
	    while ((line = reader.readLine()) != null && !line.isEmpty()) {

	        int equals = line.indexOf('=');

	        if (equals != -1) {
	            String key = line.substring(0, equals).trim();
	            String value = line.substring(equals + 1).trim();

	            parameters.put(key, value);
	        }
	    }

	    // Read content
	    StringBuilder body = new StringBuilder();
	    while ((line = reader.readLine()) != null) {
	        body.append(line);
	        if (reader.ready())
	            body.append("\n");
	    }

	    byte[] content = body.toString().getBytes();
	    return new RequestInfo(httpCommand, uri, uriSegments, parameters, content);
	}
	
	// RequestInfo given internal class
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

        public String getHttpCommand() {
            return httpCommand;
        }

        public String getUri() {
            return uri;
        }

        public String[] getUriSegments() {
            return uriSegments;
        }

        public Map<String, String> getParameters() {
            return parameters;
        }

        public byte[] getContent() {
            return content;
        }
    }
}
