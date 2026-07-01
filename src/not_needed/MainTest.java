package not_needed;

import java.io.BufferedReader;
import java.io.InputStreamReader;
//import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;

public class MainTest {

    public static void main(String[] args) throws Exception {
    	ServerSocket s = new ServerSocket(8080);
    	Socket web_client = s.accept();
    	BufferedReader in = new BufferedReader(new InputStreamReader(web_client.getInputStream()));
    	String line;
    	while ((line = in.readLine()) != null)
    		System.out.println(line);
    	in.close();
    	web_client.close();
    	s.close();
    	/*

        MyHTTPServer server = new MyHTTPServer(8080, 2);
        
        server.addServlet("GET", "/api/resource", new Servlet() {
            public void handle(RequestParser.RequestInfo ri, OutputStream out)
                    throws IOException {

                out.write(
                    ("id=" + ri.getParameters().get("id") +
                     " name=" + ri.getParameters().get("name"))
                     .getBytes()
                );
            }

            public void close() {}
        });
        
        //server.removeServlet("GET", "/api/resource");

        server.addServlet("GET", "/calc", new Servlet() {

            public void handle(RequestParser.RequestInfo ri, OutputStream out)
                    throws IOException {

                String a = ri.getParameters().get("a");
                String b = ri.getParameters().get("b");

                int result = Integer.parseInt(a) + Integer.parseInt(b);

                out.write(
                    ("result=" + result).getBytes()
                );
            }

            public void close() throws IOException {
            }
        });


        // starts your server thread
        server.start();


        // give it time to start
        Thread.sleep(500);


        // create a client
        Socket socket = new Socket("localhost", 8080);


        PrintWriter writer =
            new PrintWriter(socket.getOutputStream());

        String request = "GET /api/resource?id=123&name=test HTTP/1.1\n" + 
                "Host: example.com\n" + 
                "Content-Length: 5\n"+ 
                "\n" + 
                "filename=\"hello_world.txt\"\n"+ 
                "\n" + 
                "hello world!\n"+ 
                "\n" ; 
        writer.print(request);
        /*
        writer.print(
        	    "GET /calc?a=5&b=7 HTTP/1.1\n" +
        	    "Host: localhost\n" +
        	    "\n"
        	);
        
        writer.flush();

        BufferedReader reader =
            new BufferedReader(
                new InputStreamReader(socket.getInputStream())
            );


        String line;

        while ((line = reader.readLine()) != null) {
            System.out.println("SERVER: " + line);
        }


        socket.close();

        server.close();
        */
    }
}
