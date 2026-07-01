package server;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import servlets.Servlet;

public class MyHTTPServer extends Thread implements HTTPServer {

    // Port number the server listens on
    private final int port;

    // Server socket used to accept client connections
    private ServerSocket serSocket;

    // Thread pool used to handle multiple client requests concurrently
    private final ExecutorService threadPool;

    // Indicates whether the server should stop running
    private volatile boolean stopped;

    // Maps HTTP methods to their registered servlets
    private final Map<String, Servlet> getServlets;
    private final Map<String, Servlet> postServlets;
    private final Map<String, Servlet> deleteServlets;

    public MyHTTPServer(int port, int nThreads) {
        this.port = port;
        this.serSocket = null;

        // Create a fixed-size thread pool
        this.threadPool = Executors.newFixedThreadPool(nThreads);

        this.stopped = false;

        // Initialize servlet maps
        this.getServlets = new ConcurrentHashMap<>();
        this.postServlets = new ConcurrentHashMap<>();
        this.deleteServlets = new ConcurrentHashMap<>();
    }

    @Override
    public void addServlet(String httpCommanmd, String uri, Servlet s) {
        // Find the correct servlet map according to HTTP method
        Map<String, Servlet> map = getServletsMap(httpCommanmd);

        // Add servlet if all values are valid
        if (map != null && uri != null && s != null) {
            map.put(uri, s);
        }
    }

    @Override
    public void removeServlet(String httpCommanmd, String uri) {
        // Find the correct servlet map
        Map<String, Servlet> map = getServletsMap(httpCommanmd);

        // Remove servlet if the map exists
        if (map != null && uri != null) {
            map.remove(uri);
        }
    }

    @Override
    public void run() {
        try {
            // Open server socket
            this.serSocket = new ServerSocket(this.port);

            // Allow timeout so the loop can check the stopped flag
            this.serSocket.setSoTimeout(1000);

            while (!stopped) {
                try {
                    // Wait for a client connection
                    Socket client = this.serSocket.accept();

                    // Handle the client in a separate thread
                    this.threadPool.execute(() -> {
                        try {

                            // Read HTTP request from client
                            BufferedReader reader =
                                    new BufferedReader(
                                            new InputStreamReader(client.getInputStream())
                                    );

                            // Parse request data
                            RequestParser.RequestInfo requestInfo =
                                    RequestParser.parseRequest(reader);

                            if (requestInfo == null)
                                return;

                            String method = requestInfo.getHttpCommand();
                            String fullUri = requestInfo.getUri();

                            // Remove query parameters from URI
                            String path = fullUri;
                            int qm = path.indexOf('?');

                            if (qm != -1) {
                                path = path.substring(0, qm);
                            }

                            // Find servlet with the longest matching URI prefix
                            Servlet best = null;
                            int longest = -1;

                            Map<String, Servlet> map = getServletsMap(method);

                            if (map != null) {
                                for (String uri : map.keySet()) {

                                    if (path.startsWith(uri)
                                            && uri.length() > longest) {

                                        longest = uri.length();
                                        best = map.get(uri);
                                    }
                                }
                            }

                            // Execute matching servlet
                            if (best != null) {
                                best.handle(
                                        requestInfo,
                                        client.getOutputStream()
                                );

                                client.getOutputStream().flush();
                            }

                        } catch (Exception e) {
                            // Ignore request handling errors
                        } finally {

                            // Close client connection
                            try {
                                if (client != null && !client.isClosed()) {
                                    client.close();
                                }
                            } catch (IOException e) {
                                // Ignore closing errors
                            }
                        }
                    });

                } catch (java.net.SocketTimeoutException e) {
                    // Timeout allows checking if server was stopped
                }
            }

        } catch (IOException e) {
            // Handle server socket shutdown
        }
    }


    // Returns the servlet map matching the HTTP method
    private Map<String, Servlet> getServletsMap(String name) {

        if (name == null)
            return null;

        switch (name.toUpperCase()) {

            case "GET":
                return this.getServlets;

            case "POST":
                return this.postServlets;

            case "DELETE":
                return this.deleteServlets;

            default:
                return null;
        }
    }


    @Override
    public void close() {

        // Stop accepting new connections
        stopped = true;

        try {
            // Close server socket
            if (serSocket != null)
                serSocket.close();

        } catch(IOException e) {
            // Ignore close failure
        }

        // Stop all worker threads
        threadPool.shutdownNow();


        // Close all registered GET servlets
        for(Servlet s : getServlets.values()) {
            try {
                s.close();
            }
            catch(IOException e) {}
        }


        // Close all registered POST servlets
        for(Servlet s : postServlets.values()) {
            try {
                s.close();
            }
            catch(IOException e) {}
        }


        // Close all registered DELETE servlets
        for(Servlet s : deleteServlets.values()) {
            try {
                s.close();
            }
            catch(IOException e) {}
        }
    }
}