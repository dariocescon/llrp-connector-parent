package main.java.zescon.settings.gpio;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import main.java.zescon.exception.OctaneSdkException;

public class GpiConfigGroup implements Iterable<GpiConfig> {
	static final int GPI_PORT_START_INDEX = 1;
	private List<GpiConfig> gpiConfigs = new ArrayList<>();
	private boolean gpiCollectionCreatedBySerializer = false;

	public GpiConfigGroup() {
		this.gpiCollectionCreatedBySerializer = true;
	}

	public GpiConfigGroup(int numGpis) {
		this.gpiCollectionCreatedBySerializer = false;

		for (int i = 0; i < numGpis; i++) {
			this.gpiConfigs.add(new GpiConfig());
		}
	}

	public GpiConfig get(int i) {
		return this.gpiConfigs.get(i);
	}

	public void set(int i, GpiConfig newValue) {
		this.gpiConfigs.set(i, newValue);
	}

	public void add(Object config) throws OctaneSdkException {
		if (false == this.gpiCollectionCreatedBySerializer) {
			throw new OctaneSdkException("Illegal operation - cannot Add to GPIConfigGroup object!");
		}

		this.gpiConfigs.add((GpiConfig) config);
	}

	public void enableAll() {
		for (int i = 0; i < this.gpiConfigs.size(); i++) {
			((GpiConfig) this.gpiConfigs.get(i)).setIsEnabled(Boolean.valueOf(true));
		}
	}

	public void disableAll() {
		for (int i = 0; i < this.gpiConfigs.size(); i++) {
			((GpiConfig) this.gpiConfigs.get(i)).setIsEnabled(Boolean.valueOf(false));
		}
	}

	protected GpiConfig getGpi(short portNumber) throws OctaneSdkException {
		for (GpiConfig gpi : this.gpiConfigs) {
			if (gpi.getPortNumber() == portNumber) {
				return gpi;
			}
		}
		throw new OctaneSdkException("Invalid GPI port number specified.");
	}

	public Iterator<GpiConfig> iterator() {
		return this.gpiConfigs.iterator();
	}
}
