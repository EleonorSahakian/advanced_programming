package views;

import configs.Graph;
import configs.Node;
import graph.Topic;
import graph.TopicManagerSingleton;

import java.util.ArrayList;
import java.util.List;

public class HtmlGraphWriter {

    public static List<String> getGraphHTML(Graph g) {

        // List that stores every generated HTML line
        List<String> html = new ArrayList<>();


        // Create HTML document structure
        html.add("<html>");
        html.add("<head>");

        // Import vis.js library for drawing interactive graphs
        html.add("<script type=\"text/javascript\" src=\"https://unpkg.com/vis-network/standalone/umd/vis-network.min.js\"></script>");

        html.add("<style>");

        // Style for the graph container
        html.add("#mynetwork { width: 100%; height: 600px; border: 1px solid lightgray; }");

        html.add("</style>");

        html.add("</head>");
        html.add("<body>");


        // Page title and graph container
        html.add("<h2>Live Graph</h2>");
        html.add("<div id=\"mynetwork\"></div>");


        // Start JavaScript section
        html.add("<script>");



        // -------------------------
        // BUILD NODES
        // -------------------------

        // Create vis.js nodes collection
        html.add("var nodes = new vis.DataSet([");


        // Add every graph node
        for (Node n : g) {

            // Get node identifier
            String id = n.getName();

            // Default label is the node id
            String label = id;


            // Topic nodes begin with "T"
            if (id.startsWith("T")) {

                // Remove the prefix
                String topicName = id.substring(1);


                // Retrieve the matching topic
                Topic t = TopicManagerSingleton.get()
                        .getTopic(topicName);


                // Get latest message value if available
                String value = "";

                if (t.getLastMessage() != null)
                    value = t.getLastMessage().asText;


                // Display topic name and current value
                label = topicName + "\\n" + value;


                // Add topic node with box shape
                html.add(String.format(
                        "{ id: '%s', label: '%s', shape: 'box', color: '#ffd27f' },",
                        id,
                        label
                ));
            }


            // Agent nodes begin with "A"
            else if (id.startsWith("A")) {

                // Remove the prefix from the displayed name
                label = id.substring(1);


                // Add agent node with circle shape
                html.add(String.format(
                        "{ id: '%s', label: '%s', shape: 'circle', color: '#7fb3ff' },",
                        id,
                        label
                ));
            }
        }


        html.add("]);");



        // -------------------------
        // BUILD EDGES
        // -------------------------

        // Create vis.js edges collection
        html.add("var edges = new vis.DataSet([");


        // Add all connections between nodes
        for (Node n : g) {

            for (Node target : n.getEdges()) {

                html.add(String.format(
                        "{ from: '%s', to: '%s', arrows: 'to' },",
                        n.getName(),
                        target.getName()
                ));
            }
        }


        html.add("]);");



        // -------------------------
        // BUILD NETWORK
        // -------------------------

        // Get graph display container
        html.add("var container = document.getElementById('mynetwork');");


        // Combine nodes and edges into graph data
        html.add("var data = { nodes: nodes, edges: edges };");


        // Configure graph appearance and behavior
        html.add(
                "var options = { physics: { enabled: true }, edges: { smooth: true } };"
        );


        // Create interactive network visualization
        html.add(
                "var network = new vis.Network(container, data, options);"
        );


        // Close JavaScript and HTML
        html.add("</script>");
        html.add("</body>");
        html.add("</html>");


        // Return generated HTML lines
        return html;
    }
}