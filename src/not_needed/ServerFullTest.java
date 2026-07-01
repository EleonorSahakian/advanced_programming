package not_needed;

import java.io.*;
import java.net.Socket;

import server.MyHTTPServer;


public class ServerFullTest {

    public static void main(String[] args) throws Exception {

        int port = 8088;

        // Count threads before starting
        int beforeThreads = Thread.activeCount();

        // Start server
        MyHTTPServer server = new MyHTTPServer(port, 5);
        server.addServlet("GET", "/test", new TestServlet());
        server.start();

        // Allow server thread to start
        Thread.sleep(300);

        // Count threads after starting
        int afterThreads = Thread.activeCount();

        if (afterThreads - beforeThreads != 1) {
            System.out.println("Server did not start exactly one thread (-10)");
        }

        // Create client
        Socket client = new Socket("localhost", port);

        OutputStream out = client.getOutputStream();
        InputStream in = client.getInputStream();

        // Send request
        String req =
                "GET /test?x=5&y=7 HTTP/1.1\r\n" +
                "Host: localhost\r\n" +
                "\r\n";

        out.write(req.getBytes());
        out.flush();

        // Read response
        BufferedReader br = new BufferedReader(new InputStreamReader(in));
        String response = br.readLine();

        if (response == null || !response.contains("OK")) {
            System.out.println("Server did not respond correctly (-20)");
        }

        if (!response.contains("x=5") || !response.contains("y=7")) {
            System.out.println("Parameters not parsed correctly (-20)");
        }

        client.close();

        // Close server
        server.close();

        // Wait for threads to die
        Thread.sleep(2000);

        int finalThreads = Thread.activeCount();

        if (finalThreads != beforeThreads) {
            System.out.println("Server threads did not close (-20)");
        }

        System.out.println("Full test completed.");
    }
}
