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

import server.RequestParser.RequestInfo;
import server.HTTPServer;
import servlets.Servlet;


public class MyHTTPServer1 extends Thread implements HTTPServer {
	private int port;
	private ServerSocket serSocket;
    private ExecutorService threadPool;
    private volatile boolean stopped;
	private Map<String, Servlet> getServlets;
    private Map<String, Servlet> postServlets;
    private Map<String, Servlet> deleteServlets;
    

    public MyHTTPServer1(int port,int nThreads){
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
            //System.out.println("Server started on " + port);
            this.serSocket.setSoTimeout(1000);
            while (!stopped) {
                try {
                    // wait for a client
                    Socket client = this.serSocket.accept();
                    System.out.println("Client connected");
                    // give the client to the thread pool
                    this.threadPool.execute(() -> {
                    	try {
                    		System.out.println("Worker started");
                            BufferedReader reader = new BufferedReader(new InputStreamReader(client.getInputStream()));
                            System.out.println("Parsing request");
                            RequestInfo requestInfo = RequestParser1.parseRequest(reader);
                            System.out.println("Got URI: " + requestInfo.getUri());
                            Servlet servlet = findServlet(requestInfo);
                            System.out.println("Servlet: " + servlet);
                            if (servlet != null) {
                            	servlet.handle(requestInfo, client.getOutputStream());
                            	client.getOutputStream().flush();
                            	System.out.println("Servlet finished");
                            }
                            client.close();
                        } catch (Exception e) {
                        	e.printStackTrace();
                        } finally {
                            try {
                                client.close();
                            } catch(IOException e) {
                            	e.printStackTrace();
                            }
                        }
                    });
                } catch (java.net.SocketTimeoutException e) {
                    // timeout every second, just check stopped again
                	System.out.println("Waiting for client...");
                }
            }
        } catch (IOException e) {
        	if (!stopped) {
                e.printStackTrace();
            }
        }
    }
    
    private Servlet findServlet(RequestInfo ri) {
        Map<String, Servlet> map = getServletsMap(ri.getHttpCommand());
        if (map == null)
            return null;
        Servlet best = null;
        int longest = -1;
        for (String uri : map.keySet()) {
            if (ri.getUri().startsWith(uri)) {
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
        }
        catch (IOException e) {
        	e.printStackTrace();
        }
        this.threadPool.shutdownNow();
        
        for(Servlet s : getServlets.values())
            try { s.close(); }
            catch(IOException e){
            	e.printStackTrace();
            }
        for(Servlet s : postServlets.values())
			try {
				s.close();
			} catch (IOException e) {
				e.printStackTrace();
			}

        for(Servlet s : deleteServlets.values())
			try {
				s.close();
			} catch (IOException e) {
				e.printStackTrace();
			}
    }

}
