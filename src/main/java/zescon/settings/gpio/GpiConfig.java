package main.java.zescon.settings.gpio;

public class GpiConfig {
	private int portNumber;
	private Boolean isEnabled;
	private long debounceInMs;

	public int getPortNumber() {
		return this.portNumber;
	}

	public void setPortNumber(int portNumber) {
		this.portNumber = portNumber;
	}

	public Boolean getIsEnabled() {
		return this.isEnabled;
	}

	public void setIsEnabled(Boolean isEnabled) {
		this.isEnabled = isEnabled;
	}

	public long getDebounceInMs() {
		return this.debounceInMs;
	}

	public void setDebounceInMs(long debounceInMs) {
		this.debounceInMs = debounceInMs;
	}
}
