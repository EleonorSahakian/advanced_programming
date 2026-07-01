package configs;

import graph.Agent;
import graph.Message;
import graph.Topic;
import graph.TopicManagerSingleton;
import graph.TopicManagerSingleton.TopicManager;

public class PlusAgent implements Agent {
	// First input topic
	private Topic in1;

	// Second input topic
	private Topic in2;

	// Output topic
	private Topic out;

	// Singleton topic manager
	private TopicManager tm;

	// Latest value received from the first input
	private Double x;

	// Latest value received from the second input
	private Double y;

	public PlusAgent(String[] subs, String[] pubs) {
		// Get the shared TopicManager instance
		this.tm = TopicManagerSingleton.get();

		// Subscribe to the first input topic
		this.in1 = this.tm.getTopic(subs[0]);
		this.in1.subscribe(this);

		// Subscribe to the second input topic
		this.in2 = this.tm.getTopic(subs[1]);
		this.in2.subscribe(this);

		// Register as a publisher on the output topic
		this.out = this.tm.getTopic(pubs[0]);
		this.out.addPublisher(this);

		// Initialize stored input values
		this.x = null;
		this.y = null;
	}

	@Override
	public String getName() {
		// Return the agent's name
		return "PlusAgent";
	}

	@Override
	public void reset() {
		// Clear previously received input values
		this.x = null;
		this.y = null;
	}

	@Override
	public void callback(String topic, Message msg) {
		// Update the value corresponding to the topic that sent the message
		if (topic.equals(this.in1.name))
			this.x = msg.asDouble;

		if (topic.equals(this.in2.name))
			this.y = msg.asDouble;

		// Once both inputs are available, publish their sum
		if (this.x != null && this.y != null)
			this.out.publish(new Message(x + y));
	}

	@Override
	public void close() {
		// Unsubscribe from input topics and remove publisher registration
		this.in1.unsubscribe(this);
		this.in2.unsubscribe(this);
		this.out.removePublisher(this);
	}
}