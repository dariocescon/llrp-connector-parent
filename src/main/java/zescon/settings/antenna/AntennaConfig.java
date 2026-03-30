package main.java.zescon.settings.antenna;

public class AntennaConfig {
	private double rxSensitivityinDbm;
	private double txPowerinDbm;
	private Boolean isMaxRxSensitivity;
	private Boolean isMaxTxPower;
	private boolean enabled;
	private short portNumber;
	private String portName;
	private double readerActualMaxSensitivityCapability;
	private double readerActualMaxTxPowerCapability;

	public AntennaConfig(Number newPortNumber) {
		this.portNumber = newPortNumber.shortValue();
		this.portName = "Antenna Port " + this.portNumber;
		this.enabled = true;
		this.isMaxRxSensitivity = Boolean.valueOf(true);
		this.isMaxTxPower = Boolean.valueOf(true);
	}

	public double getRxSensitivityinDbm() {
		return this.rxSensitivityinDbm;
	}

	public void setRxSensitivityinDbm(double rxSensitivityinDbm) {
		this.rxSensitivityinDbm = rxSensitivityinDbm;
		this.isMaxRxSensitivity = Boolean.valueOf(
				(rxSensitivityinDbm == 0.0D || this.readerActualMaxSensitivityCapability == rxSensitivityinDbm));
	}

	public double getTxPowerinDbm() {
		return this.txPowerinDbm;
	}

	public void setTxPowerinDbm(double txPowerinDbm) {
		this.txPowerinDbm = txPowerinDbm;

		this.isMaxTxPower = Boolean
				.valueOf((txPowerinDbm == 0.0D || txPowerinDbm == this.readerActualMaxTxPowerCapability));
	}

	public Boolean getIsMaxRxSensitivity() {
		return this.isMaxRxSensitivity;
	}

	public void setIsMaxRxSensitivity(Boolean maxRxSensitivity) {
		this.isMaxRxSensitivity = maxRxSensitivity;

		if (this.isMaxRxSensitivity.booleanValue()) {
			this.rxSensitivityinDbm = this.readerActualMaxSensitivityCapability;
		}
	}

	public Boolean getIsMaxTxPower() {
		return this.isMaxTxPower;
	}

	public void setIsMaxTxPower(Boolean maxTxPower) {
		this.isMaxTxPower = maxTxPower;

		if (this.isMaxTxPower.booleanValue()) {
			this.txPowerinDbm = this.readerActualMaxTxPowerCapability;
		}
	}

	protected double getReaderMaxSensitivityCapability() {
		return this.readerActualMaxSensitivityCapability;
	}

	protected void setReaderMaxSensitivityCapability(double readerActualMaxSensitivityCapability) {
		this.readerActualMaxSensitivityCapability = readerActualMaxSensitivityCapability;
	}

	protected double getReaderMaxTxPowerCapability() {
		return this.readerActualMaxTxPowerCapability;
	}

	protected void setReaderMaxTxPowerCapability(double readerActualMaxTxPowerCapability) {
		this.readerActualMaxTxPowerCapability = readerActualMaxTxPowerCapability;
	}

	public short getPortNumber() {
		return this.portNumber;
	}

	public void setPortNumber(short portNumber) {
		this.portNumber = portNumber;
	}

	public boolean isEnabled() {
		return this.enabled;
	}

	public void setEnabled(boolean enabled) {
		this.enabled = enabled;
	}

	public String getPortName() {
		return this.portName;
	}

	public void setPortName(String portName) {
		this.portName = portName;
	}
}