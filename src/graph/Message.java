package graph;

import java.util.Date;

/**
 * Represents an immutable message.
 * Stores the message as text, as a double (when possible),
 * as a byte array, and records its creation time.
 */
public class Message {

	// Message content as raw bytes
	public final byte[] data;

	// Message content as a String
	public final String asText;

	// Numeric representation of the message (NaN if not numeric)
	public final double asDouble;

	// Timestamp indicating when the message was created
	public final Date date;

	public Message(String data) {
		// Store the message as a defensive copy of its bytes
		this.data = data.getBytes().clone();

		// Store the original text
		this.asText = data;

		// Try to convert the text to a double
		double tempDouble;
		try {
			tempDouble = Double.parseDouble(data);
		}
		catch (NumberFormatException e) {
			// If parsing fails, store NaN
			tempDouble = Double.NaN;
		}
		this.asDouble = tempDouble;

		// Record the creation time
		this.date = new Date();
	}

	public Message(double doubleData) {
		// Convert the number to a String and delegate
		this(Double.toString(doubleData));
	}

	public Message(byte[] byteData) {
		// Convert the byte array to a String and delegate
		this(new String(byteData));
	}
}