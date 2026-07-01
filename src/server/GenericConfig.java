package server;

import java.lang.reflect.Constructor;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import configs.Config;
import graph.Agent;
import graph.ParallelAgent;

public class GenericConfig implements Config {

	// Path to the configuration file
	private String fileName;

	// List of created agents
	private ArrayList<Agent> agents = new ArrayList<>();

	public void setConfFile(String fileName) {
		// Set the configuration file to be loaded
		this.fileName = fileName;
	}

	@Override
	public void create() {
		try {
			// Read all lines from the configuration file
			List<String> lines = Files.readAllLines(Paths.get(fileName));

			// Each agent definition consists of three lines:
			// class name, subscribed topics, and published topics
			if (lines.size() % 3 != 0)
				return;

			for (int i = 0; i < lines.size(); i += 3) {

				// Read the agent definition
				String className = lines.get(i);
				String[] subs = lines.get(i + 1).split(",");
				String[] pubs = lines.get(i + 2).split(",");

				// Load the class dynamically using reflection
				Class<?> c = Class.forName(className);

				// Find the constructor that accepts subscription
				// and publication topic arrays
				Constructor<?> con = c.getConstructor(String[].class, String[].class);

				// Create the agent instance
				Agent agent = (Agent) con.newInstance(subs, pubs);

				// Wrap the agent in a ParallelAgent for asynchronous processing
				ParallelAgent pa = new ParallelAgent(agent, 10);

				// Store the created agent
				this.agents.add(pa);
			}
		} catch (Exception e) {
			// Print any errors that occur while loading the configuration
			e.printStackTrace();
		}
	}

	@Override
	public String getName() {
		// Return the configuration name
		return "GenericConfig";
	}

	@Override
	public int getVersion() {
		// Return the configuration version
		return 1;
	}

	@Override
	public void close() {
		// Close all created agents
		for (Agent a : this.agents)
			a.close();

		// Clear the list of agents
		this.agents.clear();
	}
}