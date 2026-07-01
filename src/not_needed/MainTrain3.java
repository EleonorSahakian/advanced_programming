package not_needed;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

import server.MyHTTPServer;
import server.RequestParser;
import server.RequestParser.RequestInfo;
import servlets.Servlet;


public class MainTrain3 { // RequestParser
    

    private static void testParseRequest() {
        // Test data
        String request = "GET /api/resource?id=123&name=test HTTP/1.1\n" +
                            "Host: example.com\n" +
                            "Content-Length: 5\n"+
                            "\n" +
                            "filename=\"hello_world.txt\"\n"+
                            "\n" +
                            "hello world!\n"+
                            "\n" ;

        BufferedReader input=new BufferedReader(new InputStreamReader(new ByteArrayInputStream(request.getBytes())));
        try {
            RequestParser.RequestInfo requestInfo = RequestParser.parseRequest(input);

            // Test HTTP command
            if (!requestInfo.getHttpCommand().equals("GET")) {
                System.out.println("HTTP command test failed (-5)");
            }

            // Test URI
            if (!requestInfo.getUri().equals("/api/resource?id=123&name=test")) {
                System.out.println("URI test failed (-5)");
            }

            // Test URI segments
            String[] expectedUriSegments = {"api", "resource"};
            if (!Arrays.equals(requestInfo.getUriSegments(), expectedUriSegments)) {
                System.out.println("URI segments test failed (-5)");
                for(String s : requestInfo.getUriSegments()){
                    System.out.println(s);
                }
            } 
            // Test parameters
            Map<String, String> expectedParams = new HashMap<>();
            expectedParams.put("id", "123");
            expectedParams.put("name", "test");
            expectedParams.put("filename","\"hello_world.txt\"");
            if (!requestInfo.getParameters().equals(expectedParams)) {
                System.out.println("Parameters test failed (-5)");
            }

            // Test content
            byte[] expectedContent = "hello world!\n".getBytes();
            if (!Arrays.equals(requestInfo.getContent(), expectedContent)) {
                System.out.println("Content test failed (-5)");
            } 
            input.close();
        } catch (IOException e) {
            System.out.println("Exception occurred during parsing: " + e.getMessage() + " (-5)");
        }        
    }


    public static void testServer() throws Exception {

        MyHTTPServer server = new MyHTTPServer(8080, 2);

        server.addServlet("GET", "/app", new Servlet() {
            @Override
            public void handle(RequestInfo ri, OutputStream out) throws IOException {
                out.write("APP".getBytes());
            }

            @Override
            public void close() throws IOException {}
        });

        server.addServlet("GET", "/app/download", new Servlet() {
            @Override
            public void handle(RequestInfo ri, OutputStream out) throws IOException {
                out.write("DOWNLOAD".getBytes());
            }

            @Override
            public void close() throws IOException {}
        });

        server.start();
        Thread.sleep(500);

        Socket socket = new Socket("localhost", 8080);

        PrintWriter writer = new PrintWriter(socket.getOutputStream());

        writer.print(
            "GET /app/download/user?id=7 HTTP/1.1\n" +
            "Host: localhost\n" +
            "\n"
        );
        writer.flush();
        socket.shutdownOutput();

        BufferedReader reader =
            new BufferedReader(new InputStreamReader(socket.getInputStream()));

        System.out.println(reader.readLine());

        socket.close();
        server.close();
    }
    
    public static void testRemoveServlet() throws Exception {

        MyHTTPServer server = new MyHTTPServer(8080, 2);

        server.addServlet("GET", "/calc", new Servlet() {

            @Override
            public void handle(RequestInfo ri, OutputStream out) throws IOException {
                out.write("SHOULD NOT BE CALLED".getBytes());
            }

            @Override
            public void close() throws IOException {
            }
        });

        // Remove it immediately
        server.removeServlet("GET", "/calc");

        server.start();
        Thread.sleep(500);

        Socket socket = new Socket("localhost", 8080);

        PrintWriter writer = new PrintWriter(socket.getOutputStream());

        writer.print(
            "GET /calc HTTP/1.1\n" +
            "Host: localhost\n" +
            "\n"
        );

        writer.flush();
        socket.shutdownOutput();

        BufferedReader reader =
            new BufferedReader(new InputStreamReader(socket.getInputStream()));

        String line = reader.readLine();

        if (line == null) {
            System.out.println("PASS - servlet was removed.");
        } else {
            System.out.println("FAIL - received: " + line);
        }

        socket.close();
        server.close();
    }
    
    public static void testServletMaps() throws Exception {

        MyHTTPServer server = new MyHTTPServer(8081, 2);

        Servlet getServlet = new Servlet() {
            public void handle(RequestParser.RequestInfo ri, OutputStream out) throws IOException {
                out.write("GET".getBytes());
            }

            public void close() {}
        };

        Servlet postServlet = new Servlet() {
            public void handle(RequestParser.RequestInfo ri, OutputStream out) throws IOException {
                out.write("POST".getBytes());
            }

            public void close() {}
        };

        Servlet deleteServlet = new Servlet() {
            public void handle(RequestParser.RequestInfo ri, OutputStream out) throws IOException {
                out.write("DELETE".getBytes());
            }

            public void close() {}
        };


        server.addServlet("GET", "/test", getServlet);
        server.addServlet("POST", "/test", postServlet);
        server.addServlet("DELETE", "/test", deleteServlet);


        server.start();
        Thread.sleep(300);


        // GET test
        Socket s1 = new Socket("localhost", 8081);

        PrintWriter w1 = new PrintWriter(s1.getOutputStream());

        w1.print(
            "GET /test HTTP/1.1\n" +
            "Host: localhost\n" +
            "\n"
        );

        w1.flush();
        s1.shutdownOutput();


        BufferedReader r1 =
            new BufferedReader(new InputStreamReader(s1.getInputStream()));

        String answer1 = r1.readLine();

        if (!"GET".equals(answer1)) {
            System.out.println("GET map failed");
        }


        // POST test
        Socket s2 = new Socket("localhost", 8081);

        PrintWriter w2 = new PrintWriter(s2.getOutputStream());

        w2.print(
            "POST /test HTTP/1.1\n" +
            "Host: localhost\n" +
            "\n"
        );

        w2.flush();
        s2.shutdownOutput();


        BufferedReader r2 =
            new BufferedReader(new InputStreamReader(s2.getInputStream()));

        String answer2 = r2.readLine();

        if (!"POST".equals(answer2)) {
            System.out.println("POST map failed");
        }


        // DELETE test
        Socket s3 = new Socket("localhost", 8081);

        PrintWriter w3 = new PrintWriter(s3.getOutputStream());

        w3.print(
            "DELETE /test HTTP/1.1\n" +
            "Host: localhost\n" +
            "\n"
        );

        w3.flush();
        s3.shutdownOutput();


        BufferedReader r3 =
            new BufferedReader(new InputStreamReader(s3.getInputStream()));

        String answer3 = r3.readLine();

        if (!"DELETE".equals(answer3)) {
            System.out.println("DELETE map failed");
        }


        System.out.println("map test done");

        s1.close();
        s2.close();
        s3.close();

        server.close();
    }
    
    public static void firstLine() throws Exception{
    	String request =
    	        "POST /upload HTTP/1.1\n" +
    	        "Host: localhost\n" +
    	        "Content-Length: 12\n" +
    	        "\n" +
    	        "filename=\"a.txt\"\n" +
    	        "\n" +
    	        "hello world!\n" +
    	        "\n";


    	BufferedReader br =
    	    new BufferedReader(
    	        new InputStreamReader(
    	            new ByteArrayInputStream(request.getBytes())
    	        )
    	    );


    	RequestParser.RequestInfo ri =
    	    RequestParser.parseRequest(br);


    	System.out.println(
    	    new String(ri.getContent())
    	);
    }
    
    public static void main(String[] args) {
        testParseRequest(); // 40 points
        try{
            testServer(); // 60
            testRemoveServlet();
            testServletMaps();
            firstLine();
        }catch(Exception e){
            System.out.println("your server throwed an exception (-60)");
        }
        System.out.println("done");
    }

}
