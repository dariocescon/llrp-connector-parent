package main.java.zescon.settings;

public class KeepaliveConfig {
	private Boolean enabled;
	private long periodInMs;
	private Boolean enableLinkMonitorMode;
	private int linkDownThreshold;

	public Boolean getEnabled() {
		return this.enabled;
	}

	public void setEnabled(Boolean enabled) {
		this.enabled = enabled;
	}

	public long getPeriodInMs() {
		return this.periodInMs;
	}

	public void setPeriodInMs(long periodInMs) {
		this.periodInMs = periodInMs;
	}

	public Boolean getEnableLinkMonitorMode() {
		return this.enableLinkMonitorMode;
	}

	public void setEnableLinkMonitorMode(Boolean enableLinkMonitorMode) {
		this.enableLinkMonitorMode = enableLinkMonitorMode;
	}

	public int getLinkDownThreshold() {
		return this.linkDownThreshold;
	}

	public void setLinkDownThreshold(int linkDownThreshold) {
		this.linkDownThreshold = linkDownThreshold;
	}
}