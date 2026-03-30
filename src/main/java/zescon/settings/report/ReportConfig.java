package main.java.zescon.settings.report;

import java.util.ArrayList;

import main.java.zescon.settings.tag.TagReadOp;

public class ReportConfig {
	private ReportMode mode;
	private Boolean includeAntennaPortNumber;
	private Boolean includeChannel;
	private Boolean includeFirstSeenTime;
	private Boolean includeLastSeenTime;
	private Boolean includePeakRssi;
	private Boolean includeSeenCount;
	private Boolean includeFastId;
	private Boolean includePhaseAngle;
	private Boolean includeDopplerFrequency;
	private Boolean includeGpsCoordinates;
	private Boolean includePcBits;
	private Boolean includeCrc;
	private ArrayList<TagReadOp> optimizedReadOps = new ArrayList<>();

	private Boolean includeXpcWords;

	private Boolean includeTxPower;

	public ArrayList<TagReadOp> getOptimizedReadOps() {
		return this.optimizedReadOps;
	}

	protected void setOptimizedReadOps(ArrayList<TagReadOp> optimizedReadOps) {
		this.optimizedReadOps = optimizedReadOps;
	}

	public Boolean getIncludeAntennaPortNumber() {
		return this.includeAntennaPortNumber;
	}

	public void setIncludeAntennaPortNumber(Boolean includeAntennaPortNumber) {
		this.includeAntennaPortNumber = includeAntennaPortNumber;
	}

	public Boolean getIncludeChannel() {
		return this.includeChannel;
	}

	public void setIncludeChannel(Boolean includeChannel) {
		this.includeChannel = includeChannel;
	}

	public Boolean getIncludeFirstSeenTime() {
		return this.includeFirstSeenTime;
	}

	public void setIncludeFirstSeenTime(Boolean includeFirstSeenTime) {
		this.includeFirstSeenTime = includeFirstSeenTime;
	}

	public Boolean getIncludeLastSeenTime() {
		return this.includeLastSeenTime;
	}

	public void setIncludeLastSeenTime(Boolean includeLastSeenTime) {
		this.includeLastSeenTime = includeLastSeenTime;
	}

	public Boolean getIncludePeakRssi() {
		return this.includePeakRssi;
	}

	public void setIncludePeakRssi(Boolean includePeakRssi) {
		this.includePeakRssi = includePeakRssi;
	}

	public Boolean getIncludeSeenCount() {
		return this.includeSeenCount;
	}

	public void setIncludeSeenCount(Boolean includeSeenCount) {
		this.includeSeenCount = includeSeenCount;
	}

	public Boolean getIncludeFastId() {
		return this.includeFastId;
	}

	public void setIncludeFastId(Boolean includeFastId) {
		this.includeFastId = includeFastId;
	}

	public Boolean getIncludePhaseAngle() {
		return this.includePhaseAngle;
	}

	public void setIncludePhaseAngle(Boolean includePhaseAngle) {
		this.includePhaseAngle = includePhaseAngle;
	}

	public Boolean getIncludeDopplerFrequency() {
		return this.includeDopplerFrequency;
	}

	public void setIncludeDopplerFrequency(Boolean includeDopplerFrequency) {
		this.includeDopplerFrequency = includeDopplerFrequency;
	}

	public Boolean getIncludeGpsCoordinates() {
		return this.includeGpsCoordinates;
	}

	public void setIncludeGpsCoordinates(Boolean includeGpsCoordinates) {
		this.includeGpsCoordinates = includeGpsCoordinates;
	}

	public Boolean getIncludePcBits() {
		return this.includePcBits;
	}

	public void setIncludePcBits(Boolean includePcBits) {
		this.includePcBits = includePcBits;
	}

	public Boolean getIncludeCrc() {
		return this.includeCrc;
	}

	public void setIncludeCrc(Boolean includeCrc) {
		this.includeCrc = includeCrc;
	}

	public ReportMode getMode() {
		return this.mode;
	}

	public void setMode(ReportMode mode) {
		this.mode = mode;
	}

	public Boolean getIncludeXpcWords() {
		return this.includeXpcWords;
	}

	public void setIncludeXpcWords(Boolean includeXpcWords) {
		this.includeXpcWords = includeXpcWords;
	}

	public Boolean getIncludeTxPower() {
		return this.includeTxPower;
	}

	public void setIncludeTxPower(Boolean includeTxPower) {
		this.includeTxPower = includeTxPower;
	}
 }
