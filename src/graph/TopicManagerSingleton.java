package graph;

import java.util.Collection;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Provides access to the singleton TopicManager instance.
 */
public class TopicManagerSingleton {

	// Returns the shared TopicManager instance
	public static TopicManager get() {
		return TopicManager.instance;
	}

	/**
	 * Manages all topics in the system.
	 * Responsible for creating, retrieving, and clearing topics.
	 */
	public static class TopicManager {

		// The singleton TopicManager instance
		private static final TopicManager instance = new TopicManager();

		// Maps topic names to their corresponding Topic objects
		private ConcurrentHashMap<String, Topic> topics;

		private TopicManager() {
			// Initialize the topic storage
			this.topics = new ConcurrentHashMap<String, Topic>();
		}

		public Topic getTopic(String name) {
			// Return the existing topic or create it if it doesn't exist
			return this.topics.computeIfAbsent(name, n -> new Topic(n));
		}

		public Collection<Topic> getTopics() {
			// Return all currently managed topics
			return this.topics.values();
		}

		public void clear() {
			// Remove all topics from the manager
			this.topics.clear();
		}
	}
}