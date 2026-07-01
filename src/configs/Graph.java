package configs;

import java.util.ArrayList;
import java.util.HashMap;

import graph.Agent;
import graph.Topic;
import graph.TopicManagerSingleton;
import graph.TopicManagerSingleton.TopicManager;

/**
 * Graph represents the *live computation graph* of the system.
 *
 * It extends ArrayList<Node>, meaning the graph is simply a list of Node objects.
 * Each Node represents either:
 *   - a Topic (named "T<topicName>")
 *   - an Agent (named "A<agentName>")
 *
 * Edges represent directed connections:
 *   - Topic → Agent   (topic publishes to agent)
 *   - Agent → Topic   (agent publishes to topic)
 *
 * This class builds the graph structure dynamically from the TopicManager.
 */
public class Graph extends ArrayList<Node> {

	private TopicManager tm;                 // Reference to the global TopicManager
	private static final long serialVersionUID = 1L;

	/**
	 * Constructor: retrieves the global TopicManager.
	 */
	public Graph() {
		this.tm = TopicManagerSingleton.get();
	}

	/**
	 * Checks whether the graph contains any cycles.
	 *
	 * It delegates the cycle detection to each Node.
	 * If any node reports a cycle, the whole graph is considered cyclic.
	 */
	public boolean hasCycles() {
		for (Node n : this)
			if (n.hasCycles())
				return true;
		return false;
	}

	/**
	 * Builds the graph structure from all topics in the TopicManager.
	 *
	 * For each Topic:
	 *   - Create a Node representing the topic ("T" + topicName)
	 *   - For each subscriber Agent:
	 *         Add an edge: TopicNode → AgentNode
	 *   - For each publisher Agent:
	 *         Add an edge: AgentNode → TopicNode
	 *
	 * The method ensures nodes are not duplicated by storing them in a HashMap.
	 */
	public void createFromTopics() {

		this.clear();                         // Remove old graph contents
		HashMap<String, Node> exists = new HashMap<>();

		// Iterate over all topics in the system
		for (Topic t : tm.getTopics()) {

			// Create or retrieve the Node representing this topic
			Node topicNode = exists.computeIfAbsent("T" + t.name, n -> new Node(n));

			// For each agent subscribed to this topic:
			// Add edge: Topic → Agent
			for (Agent a : t.getSubs()) {
				String aName = "A" + a.getName();
				Node agentNode = exists.computeIfAbsent(aName, n -> new Node(n));
				topicNode.addEdge(agentNode);
			}

			// For each agent publishing to this topic:
			// Add edge: Agent → Topic
			for (Agent a : t.getPubs()) {
				String aName = "A" + a.getName();
				Node agentNode = exists.computeIfAbsent(aName, n -> new Node(n));
				agentNode.addEdge(topicNode);
			}
		}

		// Add all created nodes to the graph list
		this.addAll(exists.values());
	}
}
