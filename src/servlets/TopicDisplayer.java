package servlets;

import server.RequestParser.RequestInfo;
import graph.Topic;
import graph.TopicManagerSingleton;
import graph.Message;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public class TopicDisplayer implements Servlet {

    @Override
    public void handle(RequestInfo ri, OutputStream toClient) throws IOException {

        // Get topic name and message content from request parameters
        String topicName = ri.getParameters().get("topic");
        String msgText   = ri.getParameters().get("message");


        // Check that both required parameters exist
        if (topicName == null || msgText == null) {
            writeHtml(toClient, "<h3>Missing parameters</h3>");
            return;
        }


        // Retrieve the requested topic from the TopicManager
        Topic t = TopicManagerSingleton.get().getTopic(topicName);


        // Create a message from the received text
        Message m = new Message(msgText);


        // Publish the message to the topic
        // This will notify all subscribed agents
        t.publish(m);



        // Create HTML response
        StringBuilder sb = new StringBuilder();

        sb.append("<html><body>");

        sb.append("<h2>Topic Values</h2>");

        // Create table showing all topics and their latest messages
        sb.append("<table border='1'>");

        sb.append("<tr><th>Topic</th><th>Last Value</th></tr>");


        // Iterate over all existing topics
        for (Topic topic : TopicManagerSingleton.get().getTopics()) {

            sb.append("<tr>");

            // Display topic name
            sb.append("<td>")
                    .append(topic.name)
                    .append("</td>");


            // Get the last published message
            Message last = topic.getLastMessage();


            // Display message text, or empty if no message exists
            String value = (last == null ? "" : last.asText);

            sb.append("<td>")
                    .append(value)
                    .append("</td>");


            sb.append("</tr>");
        }


        sb.append("</table>");

        sb.append("</body></html>");


        // Send generated HTML response
        writeHtml(toClient, sb.toString());
    }



    private void writeHtml(OutputStream out, String body) throws IOException {

        // Convert HTML content to bytes
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);


        // Create HTTP response header
        String header =
                "HTTP/1.1 200 OK\r\n" +
                        "Content-Type: text/html; charset=UTF-8\r\n" +
                        "Content-Length: " + bytes.length + "\r\n" +
                        "\r\n";


        // Write response header and body
        out.write(header.getBytes());
        out.write(bytes);
    }


    @Override
    public void close() {
        // No resources need to be released
    }
}