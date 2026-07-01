package not_needed;

import java.io.IOException;
import java.io.OutputStream;

import server.RequestParser;
import servlets.Servlet;

public class TestServlet implements Servlet {

    @Override
    public void handle(RequestParser.RequestInfo ri, OutputStream toClient) throws IOException {
        // Simple response: echo parameters
        String msg = "OK:" + ri.getParameters().toString();
        toClient.write(msg.getBytes());
        toClient.flush();
    }

    @Override
    public void close() throws IOException {
        // nothing to close
    }
}

