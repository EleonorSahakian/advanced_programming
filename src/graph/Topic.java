package graph;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a topic that agents can subscribe to and publish messages on.
 */
public class Topic {

    // Name of the topic
    public final String name;

    // Agents registered as publishers
    private List<Agent> pubs;

    // Agents subscribed to receive messages
    private List<Agent> subs;

    // Most recently published message
    private Message lastMessage;

    Topic(String name) {
        this.name = name;
        this.pubs = new ArrayList<Agent>();
        this.subs = new ArrayList<Agent>();
    }

    public Message getLastMessage() {
        // Return the latest message published on this topic
        return lastMessage;
    }

    public void subscribe(Agent a) {
        // Add the agent as a subscriber if not already subscribed
        if (!this.subs.contains(a))
            this.subs.add(a);
    }

    public void unsubscribe(Agent a) {
        // Remove the agent from the subscriber list
        this.subs.remove(a);
    }

    public void publish(Message m) {
        // Store the published message
        this.lastMessage = m;

        // Notify all subscribed agents
        for (Agent sub : this.subs)
            sub.callback(name, m);
    }

    public void addPublisher(Agent a) {
        // Register the agent as a publisher if not already registered
        if (!this.pubs.contains(a))
            this.pubs.add(a);
    }

    public void removePublisher(Agent a) {
        // Remove the agent from the publisher list
        this.pubs.remove(a);
    }

    public List<Agent> getPubs() {
        // Return a copy of the publisher list
        return new ArrayList<>(this.pubs);
    }

    public List<Agent> getSubs() {
        // Return a copy of the subscriber list
        return new ArrayList<>(this.subs);
    }
}