package configs;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import graph.Message;

public class Node {
	// Name/identifier of the node
	private String name;

	// List of outgoing edges to neighboring nodes
	private List<Node> edges;

	// Message currently associated with this node
	private Message msg;

	public Node(String name) {
		this.name = name;
		this.edges = new ArrayList<Node>();
		this.msg = null;
	}

	public String getName() {
		return this.name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public List<Node> getEdges() {
		return this.edges;
	}

	public void setEdges(List<Node> edges) {
		this.edges = edges;
	}

	public Message getMsg() {
		return this.msg;
	}

	public void setMsg(Message msg) {
		this.msg = msg;
	}

	public void addEdge(Node n) {
		// Add an outgoing edge if it does not already exist
		if (!this.edges.contains(n))
			this.edges.add(n);
	}

	public boolean hasCycles() {
		// Stores all nodes reached so far
		HashSet<Node> reachedNodes = new HashSet<>();

		// Start with the immediate neighbors
		HashSet<Node> newNodes = new HashSet<>(this.edges);

		// Continue exploring until no new nodes are discovered
		while (!reachedNodes.containsAll(newNodes)) {
			reachedNodes.addAll(newNodes);
			newNodes = findAllNeighbors(reachedNodes);

			// If this node can be reached again, a cycle exists
			if (newNodes.contains(this))
				return true;
		}
		return false;
	}

	private HashSet<Node> findAllNeighbors(HashSet<Node> nodes) {
		// Collect all neighbors of the given set of nodes
		HashSet<Node> neighbors = new HashSet<>();
		for (Node n : nodes)
			neighbors.addAll(n.edges);
		return neighbors;
	}
}