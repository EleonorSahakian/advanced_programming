package not_needed;

import java.io.*;
import java.net.Socket;

import server.MyHTTPServer;
import server.RequestParser;
import servlets.Servlet;

public class ServerDiagnosticTest {

    public static void main(String[] args) throws Exception {

        int port = 8080;

        System.out.println("Starting server...");
        MyHTTPServer server = new MyHTTPServer(port, 8081);

        server.addServlet("GET", "/test", new DiagnosticServlet());
        server.start();

        Thread.sleep(300);
        System.out.println("Server started.");

        System.out.println("Connecting client...");
        Socket client = new Socket("localhost", port);
        System.out.println("Client connected.");

        OutputStream out = client.getOutputStream();
        InputStream in = client.getInputStream();

        String req =
                "GET /test?x=5 HTTP/1.1\r\n" +
                "Host: localhost\r\n" +
                "\r\n";

        System.out.println("Sending request...");
        out.write(req.getBytes());
        out.flush();
        System.out.println("Request sent.");

        BufferedReader br = new BufferedReader(new InputStreamReader(in));

        System.out.println("Waiting for response...");
        String response = br.readLine();
        System.out.println("Response: " + response);

        client.close();
        server.close();
        Thread.sleep(1000);

        System.out.println("Diagnostic test finished.");
    }

    public static class DiagnosticServlet implements Servlet {

        @Override
        public void handle(RequestParser.RequestInfo ri, OutputStream toClient) throws IOException {
            System.out.println("Servlet invoked.");
            toClient.write("OK\n".getBytes());
            toClient.flush();
            System.out.println("Servlet wrote response.");
        }

        @Override
        public void close() throws IOException {
            System.out.println("Servlet closed.");
        }
    }
}
