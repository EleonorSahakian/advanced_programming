package configs;

import graph.Agent;
import graph.TopicManagerSingleton;
import graph.Topic;
import graph.Message;

public class IdentityAgent implements Agent {

    private final String input;
    private final String output;

    public IdentityAgent(String input, String output) {
        this.input = input;
        this.output = output;
    }

    @Override
    public String getName() {
        return "IdentityAgent";
    }

    @Override
    public void reset() {
        // No internal state
    }

    @Override
    public void callback(String topicName, Message m) {
        // Forward the message unchanged
        Topic outTopic = TopicManagerSingleton.get().getTopic(output);
        outTopic.publish(new Message(m.asText));
    }

    @Override
    public void close() {
        // Nothing to close
    }
}
