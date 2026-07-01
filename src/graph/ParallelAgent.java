package graph;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

/**
 * Decorator for an Agent that implements the Active Object pattern.
 * Incoming messages are placed in a blocking queue and processed
 * asynchronously by a dedicated worker thread.
 */
public class ParallelAgent implements Agent {

	// The wrapped agent that performs the actual processing
	private Agent agent;

	// Queue of incoming messages waiting to be processed
	private BlockingQueue<MessageWithTopic> msgQueue;

	// Worker thread that consumes messages from the queue
	private Thread t;

	// Indicates whether the worker thread should stop
	private volatile boolean stopped;

	public ParallelAgent(Agent a, int capacity) {
		// Store the wrapped agent
		this.agent = a;

		// Create a bounded blocking queue
		this.msgQueue = new ArrayBlockingQueue<MessageWithTopic>(capacity);

		// Initially, the worker thread is active
		this.stopped = false;

		// Start the worker thread
		this.t = new Thread(() -> {
			while (!this.stopped) {
				try {
					// Wait for the next message and process it
					MessageWithTopic mwt = this.msgQueue.take();
					this.agent.callback(mwt.topic, mwt.message);
				} catch (InterruptedException e) {
					// Exit when interrupted during shutdown
					break;
				}
			}
		});
		this.t.start();
	}

	@Override
	public String getName() {
		// Delegate to the wrapped agent
		return this.agent.getName();
	}

	@Override
	public void reset() {
		// Delegate reset to the wrapped agent
		this.agent.reset();
	}

	@Override
	public void callback(String topic, Message msg) {
		try {
			// Enqueue the incoming message for asynchronous processing
			this.msgQueue.put(new MessageWithTopic(topic, msg));
		} catch (InterruptedException e) {
			// Ignore interruption while waiting to enqueue
		}
	}

	@Override
	public void close() {
		// Stop the worker thread and release resources
		this.stopped = true;
		this.t.interrupt();

		// Close the wrapped agent
		this.agent.close();
	}

	/**
	 * Internal helper class that pairs a message with
	 * the topic it was received on.
	 */
	private static class MessageWithTopic {

		// Topic the message belongs to
		private final String topic;

		// The message itself
		private final Message message;

		MessageWithTopic(String topic, Message message) {
			this.topic = topic;
			this.message = message;
		}
	}
}