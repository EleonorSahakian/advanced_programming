package configs;

import java.util.function.BinaryOperator;

import graph.Agent;
import graph.Message;
import graph.Topic;
import graph.TopicManagerSingleton;
import graph.TopicManagerSingleton.TopicManager;

/**
 * BinOpAgent performs a binary operation (like +, -, *, /)
 * on two input topics. When both inputs have published values,
 * it applies the operation and publishes the result to an output topic.
 */
public class BinOpAgent implements Agent {

	private String name;                // The agent's name
	private Topic operand1;             // First input topic
	private Topic operand2;             // Second input topic
	private Topic result;               // Output topic
	private BinaryOperator<Double> operation; // The binary math operation

	private TopicManager tm;            // Reference to the TopicManager
	private Double value1;              // Last value received from operand1
	private Double value2;              // Last value received from operand2

	/**
	 * Constructor: creates a binary operation agent.
	 *
	 * @param name            agent name
	 * @param operand1Name    name of first input topic
	 * @param operand2Name    name of second input topic
	 * @param resultName      name of output topic
	 * @param operation       binary operator (e.g., Double::sum)
	 */
	public BinOpAgent(String name, String operand1Name, String operand2Name,
					  String resultName, BinaryOperator<Double> operation) {

		this.name = name;
		this.tm = TopicManagerSingleton.get();

		// Resolve topics by name
		this.operand1 = this.tm.getTopic(operand1Name);
		this.operand2 = this.tm.getTopic(operand2Name);
		this.result   = this.tm.getTopic(resultName);

		// Subscribe to input topics so callback() is triggered
		operand1.subscribe(this);
		operand2.subscribe(this);

		// Register this agent as a publisher to the output topic
		result.addPublisher(this);

		this.operation = operation;

		// No values yet
		this.value1 = null;
		this.value2 = null;
	}

	@Override
	public String getName() {
		return this.name;
	}

	/**
	 * Reset internal stored values so the agent waits for fresh inputs.
	 */
	@Override
	public void reset() {
		this.value1 = null;
		this.value2 = null;
	}

	/**
	 * Called whenever one of the subscribed topics publishes a message.
	 *
	 * @param topic the name of the topic that published
	 * @param msg   the message containing the new value
	 */
	@Override
	public void callback(String topic, Message msg) {

		// If the message came from operand1, store its value
		if (topic.equals(this.operand1.name))
			this.value1 = msg.asDouble;

		// If the message came from operand2, store its value
		if (topic.equals(this.operand2.name))
			this.value2 = msg.asDouble;

		// If both values are available, perform the operation
		if (this.value1 != null && this.value2 != null) {

			// Apply the binary operator (e.g., value1 + value2)
			double output = this.operation.apply(this.value1, this.value2);

			// Publish the result to the output topic
			this.result.publish(new Message(output));

			// Reset so the agent waits for new fresh inputs
			reset();
		}
	}

	/**
	 * Remove this agent from all topics it is connected to.
	 */
	@Override
	public void close() {
		this.operand1.unsubscribe(this);
		this.operand2.unsubscribe(this);
		this.result.removePublisher(this);
	}
}
