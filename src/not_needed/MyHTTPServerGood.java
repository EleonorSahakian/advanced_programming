package not_needed;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import server.HTTPServer;
import server.RequestParser;
import servlets.Servlet;


public class MyHTTPServerGood extends Thread implements HTTPServer {
    private final int port;
    private ServerSocket serSocket;
    private final ExecutorService threadPool;
    private volatile boolean stopped;
    private final Map<String, Servlet> getServlets;
    private final Map<String, Servlet> postServlets;
    private final Map<String, Servlet> deleteServlets;

    public MyHTTPServerGood(int port, int nThreads) {
        this.port = port;
        this.serSocket = null;
        this.threadPool = Executors.newFixedThreadPool(nThreads);
        this.stopped = false;
        this.getServlets = new ConcurrentHashMap<>();
        this.postServlets = new ConcurrentHashMap<>();
        this.deleteServlets = new ConcurrentHashMap<>();
    }

    public void addServlet(String httpCommand, String uri, Servlet s) {
        Map<String, Servlet> map = getServletsMap(httpCommand);
        if (map != null)
            map.put(uri, s);
    }

    public void removeServlet(String httpCommand, String uri) {
        Map<String, Servlet> map = getServletsMap(httpCommand);
        if (map != null)
            map.remove(uri);
    }

    public void run() {
        try {
            this.serSocket = new ServerSocket(this.port);
            this.serSocket.setSoTimeout(1000);
            while (!stopped) {
                try {
                    Socket client = this.serSocket.accept();
                    this.threadPool.execute(() -> {
                        try {
                            BufferedReader reader = new BufferedReader(new InputStreamReader(client.getInputStream()));
                            RequestParser.RequestInfo requestInfo = RequestParser.parseRequest(reader);
                            
                            if (requestInfo != null) {
                                Servlet servlet = findServlet(requestInfo);
                                if (servlet != null) {
                                    servlet.handle(requestInfo, client.getOutputStream());
                                    client.getOutputStream().flush();
                                }
                            }
                        } catch (Exception e) {
                            // Suppress or log responsibly for production
                        } finally {
                            try {
                                client.close();
                            } catch (IOException e) {
                                // Ignore closure exceptions
                            }
                        }
                    });
                } catch (java.net.SocketTimeoutException e) {
                    // Check stopped condition on timeout
                }
            }
        } catch (IOException e) {
            if (!stopped) {
                // Server socket error handling
            }
        }
    }

    private Servlet findServlet(RequestParser.RequestInfo ri) {
        Map<String, Servlet> map = getServletsMap(ri.getHttpCommand());
        if (map == null)
            return null;

        // Clean the URI from query parameters for prefix matching
        String requestPath = ri.getUri();
        int qMark = requestPath.indexOf('?');
        if (qMark != -1) {
            requestPath = requestPath.substring(0, qMark);
        }

        Servlet best = null;
        int longest = -1;
        for (String uri : map.keySet()) {
            if (requestPath.startsWith(uri)) {
                if (uri.length() > longest) {
                    longest = uri.length();
                    best = map.get(uri);
                }
            }
        }
        return best;
    }

    private Map<String, Servlet> getServletsMap(String name) {
        switch (name) {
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

    public void close() {
        this.stopped = true;
        try {
            if (this.serSocket != null)
                this.serSocket.close();
        } catch (IOException e) {
            // Ignore
        }
        this.threadPool.shutdownNow();

        for (Servlet s : getServlets.values())
            try { s.close(); } catch (IOException e) { }
        for (Servlet s : postServlets.values())
            try { s.close(); } catch (IOException e) { }
        for (Servlet s : deleteServlets.values())
            try { s.close(); } catch (IOException e) { }
    }
}
