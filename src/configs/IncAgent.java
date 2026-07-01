package configs;

import graph.Agent;
import graph.Message;
import graph.Topic;
import graph.TopicManagerSingleton;
import graph.TopicManagerSingleton.TopicManager;

public class IncAgent implements Agent {
	// Topic this agent listens to
	private Topic in;

	// Topic this agent publishes results to
	private Topic out;

	// Singleton topic manager used to retrieve topics
	private TopicManager tm;

	public IncAgent(String[] subs, String[] pubs) {
		// Get the shared TopicManager instance
		this.tm = TopicManagerSingleton.get();

		// Subscribe to the input topic
		this.in = this.tm.getTopic(subs[0]);
		this.in.subscribe(this);

		// Register as a publisher on the output topic
		this.out = this.tm.getTopic(pubs[0]);
		this.out.addPublisher(this);
	}

	@Override
	public String getName() {
		// Return the agent's name
		return "IncAgent";
	}

	@Override
	public void reset() {
		// No internal state to reset
	}

	@Override
	public void callback(String topic, Message msg) {
		// If the message contains a valid numeric value,
		// increment it by 1 and publish the result
		if (!Double.isNaN(msg.asDouble)) {
			this.out.publish(new Message(msg.asDouble + 1));
		}
	}

	@Override
	public void close() {
		// Clean up by unsubscribing and removing publisher registration
		this.in.unsubscribe(this);
		this.out.removePublisher(this);
	}
}