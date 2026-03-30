package main.java.zescon.inventory;

import java.util.ArrayList;
import java.util.List;

import main.java.zescon.settings.tag.TagData;

public class Tag {
	private TagData epc = new TagData();
	private TagData xpc = new TagData();
	private long firstSeenTime = 0;
	private long lastSeenTime = 0;
	private TagData tid = new TagData();
//	private GpsCoordinates gpsCoodinates = new GpsCoordinates();
	private List<TagReadOpResult> readOperationResults = new ArrayList<>();
	private TagModelDetails modelDetails = new TagModelDetails();
	private boolean antennaPortNumberPresent = false;
	private boolean channelInMhzPresent = false;
	private boolean firstSeenTimePresent = false;
	private boolean lastSeenTimePresent = false;
	private boolean peakRssiInDbmPresent = false;
	private boolean fastIdPresent = false;
	private boolean rfPhaseAnglePresent = false;
	private boolean seenCountPresent = false;
	private boolean crcPresent = false;
	private boolean pcBitsPresent = false;
	private boolean rfDopplerFrequencyPresent = false;
	private boolean gpsCoordinatesPresent = false;
	private boolean xpcWordsPresent = false;
	private boolean txPowerPresent = false;
	private short antennaPortNumber;
	private double channelInMhz;
	private double peakRssiInDbm;
	private short tagSeenCount;
	private double rfDopplerFrequency;
	private double phaseAngleInRadians;
	private short crc;
	private short pcBits;
	private short txPower;

	public TagData getEpc() {
		return this.epc;
	}

	public void setEpc(TagData epc) {
		this.epc = epc;
	}

	public TagData getXpc() {
		return this.xpc;
	}

	protected void setXpc(TagData xpc) {
		this.xpc = xpc;
	}

	public short getAntennaPortNumber() {
		return this.antennaPortNumber;
	}

	public  void setAntennaPortNumber(short antennaPortNumber) {
		this.antennaPortNumber = antennaPortNumber;
	}

	public double getChannelInMhz() {
		return this.channelInMhz;
	}

	public void setChannelInMhz(double channelInMhz) {
		this.channelInMhz = channelInMhz;
	}

	public long getFirstSeenTime() {
		return this.firstSeenTime;
	}

	public void setFirstSeenTime(long firstSeenTime) {
		this.firstSeenTime = firstSeenTime;
	}

	public long getLastSeenTime() {
		return this.lastSeenTime;
	}

	public void setLastSeenTime(long lastSeenTime) {
		this.lastSeenTime = lastSeenTime;
	}

	public double getPeakRssiInDbm() {
		return this.peakRssiInDbm;
	}

	public void setPeakRssiInDbm(double peakRssiInDbm) {
		this.peakRssiInDbm = peakRssiInDbm;
	}

	public short getTagSeenCount() {
		return this.tagSeenCount;
	}

	public void setTagSeenCount(short tagSeenCount) {
		this.tagSeenCount = tagSeenCount;
	}

	public TagData getTid() {
		return this.tid;
	}

	protected void setTid(TagData tid) {
		this.tid = tid;
	}

	public double getRfDopplerFrequency() {
		return this.rfDopplerFrequency;
	}

	protected void setRfDopplerFrequency(double rfDopplerFrequency) {
		this.rfDopplerFrequency = rfDopplerFrequency;
	}

	public double getPhaseAngleInRadians() {
		return this.phaseAngleInRadians;
	}

	protected void setPhaseAngleInRadians(double phaseAngleInRadians) {
		this.phaseAngleInRadians = phaseAngleInRadians;
	}

	public short getCrc() {
		return this.crc;
	}

	public void setCrc(short crc) {
		this.crc = crc;
	}

	public short getPcBits() {
		return this.pcBits;
	}

	public void setPcBits(short pcBits) {
		this.pcBits = pcBits;
	}

	public short getTxPower() {
		return this.txPower;
	}

	protected void setTxPower(short txPower) {
		this.txPower = txPower;
	}

//	public GpsCoordinates getGpsCoodinates() {
//		return this.gpsCoodinates;
//	}
//
//	protected void setGpsCoodinates(GpsCoordinates gpsCoodinates) {
//		this.gpsCoodinates = gpsCoodinates;
//	}

	public TagModelDetails getModelDetails() {
		return this.modelDetails;
	}

	protected void setModelDetails(TagModelDetails modelDetails) {
		this.modelDetails = modelDetails;
	}

	public List<TagReadOpResult> getReadOperationResults() {
		return this.readOperationResults;
	}

	protected void setReadOperationResults(List<TagReadOpResult> readOperationResults) {
		this.readOperationResults = readOperationResults;
	}

	public boolean isAntennaPortNumberPresent() {
		return this.antennaPortNumberPresent;
	}

	public void setAntennaPortNumberPresent(boolean antennaPortNumberPresent) {
		this.antennaPortNumberPresent = antennaPortNumberPresent;
	}

	public boolean isChannelInMhzPresent() {
		return this.channelInMhzPresent;
	}

	public void setChannelInMhzPresent(boolean channelInMhzPresent) {
		this.channelInMhzPresent = channelInMhzPresent;
	}

	public boolean isFirstSeenTimePresent() {
		return this.firstSeenTimePresent;
	}

	public void setFirstSeenTimePresent(boolean firstSeenTimePresent) {
		this.firstSeenTimePresent = firstSeenTimePresent;
	}

	public boolean isLastSeenTimePresent() {
		return this.lastSeenTimePresent;
	}

	public void setLastSeenTimePresent(boolean lastSeenTimePresent) {
		this.lastSeenTimePresent = lastSeenTimePresent;
	}

	public boolean isPeakRssiInDbmPresent() {
		return this.peakRssiInDbmPresent;
	}

	public void setPeakRssiInDbmPresent(boolean peakRssiInDbmPresent) {
		this.peakRssiInDbmPresent = peakRssiInDbmPresent;
	}

	public boolean isFastIdPresent() {
		return this.fastIdPresent;
	}

	public void setFastIdPresent(boolean fastIdPresent) {
		this.fastIdPresent = fastIdPresent;
	}

	public boolean isRfPhaseAnglePresent() {
		return this.rfPhaseAnglePresent;
	}

	public void setRfPhaseAnglePresent(boolean rfPhaseAnglePresent) {
		this.rfPhaseAnglePresent = rfPhaseAnglePresent;
	}

	public boolean isSeenCountPresent() {
		return this.seenCountPresent;
	}

	public void setSeenCountPresent(boolean seenCountPresent) {
		this.seenCountPresent = seenCountPresent;
	}

	public boolean isCrcPresent() {
		return this.crcPresent;
	}

	public void setCrcPresent(boolean crcPresent) {
		this.crcPresent = crcPresent;
	}

	public boolean isPcBitsPresent() {
		return this.pcBitsPresent;
	}

	public void setPcBitsPresent(boolean pcBitsPresent) {
		this.pcBitsPresent = pcBitsPresent;
	}

	public boolean isRfDopplerFrequencyPresent() {
		return this.rfDopplerFrequencyPresent;
	}

	public void setRfDopplerFrequencyPresent(boolean rfDopplerFrequencyPresent) {
		this.rfDopplerFrequencyPresent = rfDopplerFrequencyPresent;
	}

	public boolean isGpsCoordinatesPresent() {
		return this.gpsCoordinatesPresent;
	}

	public void setGpsCoordinatesPresent(boolean gpsCoordinatesPresent) {
		this.gpsCoordinatesPresent = gpsCoordinatesPresent;
	}

	public boolean isXpcWordsPresent() {
		return this.xpcWordsPresent;
	}

	public void setXpcWordsPresent(boolean xpcWordsPresent) {
		this.xpcWordsPresent = xpcWordsPresent;
	}

	public boolean isTxPowerPresent() {
		return this.txPowerPresent;
	}

	public void setTxPowerPresent(boolean txPowerPresent) {
		this.txPowerPresent = txPowerPresent;
	}
}