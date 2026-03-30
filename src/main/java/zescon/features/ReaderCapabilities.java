package main.java.zescon.features;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.llrp.ltk.generated.interfaces.AirProtocolLLRPCapabilities;
import org.llrp.ltk.generated.interfaces.AirProtocolUHFRFModeTable;
import org.llrp.ltk.generated.messages.GET_READER_CAPABILITIES_RESPONSE;
import org.llrp.ltk.generated.parameters.C1G2LLRPCapabilities;
import org.llrp.ltk.generated.parameters.C1G2UHFRFModeTable;
import org.llrp.ltk.generated.parameters.C1G2UHFRFModeTableEntry;
import org.llrp.ltk.generated.parameters.FrequencyHopTable;
import org.llrp.ltk.generated.parameters.ReceiveSensitivityTableEntry;
import org.llrp.ltk.generated.parameters.TransmitPowerLevelTableEntry;
import org.llrp.ltk.types.UnsignedIntegerArray;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import main.java.zescon.settings.ReaderMode;

public class ReaderCapabilities {
	protected List<Double> txFrequencies;
	private long antennaCount;
	private int gpiCount;
	private int gpoCount;
	private int modelNumber;
	private String modelName;
	private ReaderModel readerModel;
	private String serialNumber;
	private String firmwareVersion;
	private int maxOperationSequences;
	private int maxOperationsPerSequence;
	private CommunicationsStandardType communicationsStandard;
	private boolean tagAccessAvailable;
	private boolean filteringAvailable;
	private boolean gpiDebounceAvailable;
	private boolean linkMonitorAvailable;
	private boolean multiwordBlockWriteAvailable;
	private boolean phaseAngleReportingAvailable;
	private boolean fastIdAvailable;
	private boolean impinjRssiReportingAvailable;
	private List<TxPowerTableEntry> txPowers;
	private List<RxSensitivityTableEntry> rxSensitivities;
	private double readerMaxSensitivityActualDbm;
	@Deprecated
	private List<ReaderMode> readerModes;
	private List<Integer> rfModes;
	private boolean hoppingRegion;
	private int maxNumSelectFiltersPerQuery;

	protected ReaderCapabilities() {
	}

	public ReaderCapabilities(GET_READER_CAPABILITIES_RESPONSE capabilities) {
		this.antennaCount = capabilities.getGeneralDeviceCapabilities().getMaxNumberOfAntennaSupported().toShort();
		this.firmwareVersion = capabilities.getGeneralDeviceCapabilities().getReaderFirmwareVersion().toString();
		this.gpiCount = capabilities.getGeneralDeviceCapabilities().getGPIOCapabilities().getNumGPIs().intValue();
		this.gpoCount = capabilities.getGeneralDeviceCapabilities().getGPIOCapabilities().getNumGPOs().intValue();
		this.maxOperationSequences = capabilities.getLLRPCapabilities().getMaxNumAccessSpecs().intValue();
		this.maxOperationsPerSequence = capabilities.getLLRPCapabilities().getMaxNumOpSpecsPerAccessSpec().intValue();
		this.modelNumber = capabilities.getGeneralDeviceCapabilities().getModelName().intValue();
		this.readerModel = ReaderModel.valueOf(this.modelNumber);
		this.hoppingRegion = capabilities.getRegulatoryCapabilities().getUHFBandCapabilities().getFrequencyInformation()
				.getHopping().toBoolean();
		this.communicationsStandard = CommunicationsStandardType
				.fromIntValue(capabilities.getRegulatoryCapabilities().getCommunicationsStandard().intValue());

		AirProtocolLLRPCapabilities llrpCapabilities = capabilities.getAirProtocolLLRPCapabilities();
		if (llrpCapabilities instanceof C1G2LLRPCapabilities) {

			C1G2LLRPCapabilities gen2LLRPCapabilities = (C1G2LLRPCapabilities) llrpCapabilities;
			this.maxNumSelectFiltersPerQuery = gen2LLRPCapabilities.getMaxNumSelectFiltersPerQuery().intValue();
		}

		this.readerModes = new ArrayList<>();
		this.rfModes = new ArrayList<>();

		List<AirProtocolUHFRFModeTable> modeTableList = capabilities.getRegulatoryCapabilities()
				.getUHFBandCapabilities().getAirProtocolUHFRFModeTableList();
		for (AirProtocolUHFRFModeTable modeTable : modeTableList) {
			if (modeTable instanceof C1G2UHFRFModeTable) {
				C1G2UHFRFModeTable gen2ModeTable = (C1G2UHFRFModeTable) modeTable;
				for (C1G2UHFRFModeTableEntry modeTableEntry : gen2ModeTable.getC1G2UHFRFModeTableEntryList()) {
					int modeIdentifier = modeTableEntry.getModeIdentifier().intValue();
					if (ReaderMode.contains(modeIdentifier).booleanValue()) {
						this.readerModes.add(ReaderMode.valueOf(modeIdentifier));
					}

					this.rfModes.add(Integer.valueOf(modeIdentifier));
				}
			}
		}

//		for (int i = 0; i < capabilities.getCustomList().size(); i++) {
//			if (((Custom) capabilities.getCustomList().get(i)).getClass() == ImpinjDetailedVersion.class) {
//
//				ImpinjDetailedVersion detailedVersion = capabilities.getCustomList().get(i);
//				this.modelName = detailedVersion.getModelName().toString();
//				this.serialNumber = detailedVersion.getSerialNumber().toString();
//			}
//		}

		BuildRxTxTables(capabilities);

		BuildFreqHopTable(capabilities);
	}

	public static ReaderCapabilities load(String path) throws IOException {
		Gson gson = new Gson();
		BufferedReader br = new BufferedReader(new FileReader(path));

		ReaderCapabilities featuresSetObject = (ReaderCapabilities) gson.fromJson(br, ReaderCapabilities.class);

		return featuresSetObject;
	}

	public long getAntennaCount() {
		return this.antennaCount;
	}

	protected void setAntennaCount(long antennaCount) {
		this.antennaCount = antennaCount;
	}

	public int getGpiCount() {
		return this.gpiCount;
	}

	protected void setGpiCount(int gpiCount) {
		this.gpiCount = gpiCount;
	}

	public int getGpoCount() {
		return this.gpoCount;
	}

	protected void setGpoCount(int gpoCount) {
		this.gpoCount = gpoCount;
	}

	public int getModelNumber() {
		return this.modelNumber;
	}

	protected void setModelNumber(int modelNumber) {
		this.modelNumber = modelNumber;
	}

	public ReaderModel getReaderModel() {
		return this.readerModel;
	}

	protected void setReaderModel(ReaderModel readerModel) {
		this.readerModel = readerModel;
	}

	public String getModelName() {
		return this.modelName;
	}

	protected void setModelName(String modelName) {
		this.modelName = modelName;
	}

	public String getSerialNumber() {
		return this.serialNumber;
	}

	protected void setSerialNumber(String serialNumber) {
		this.serialNumber = serialNumber;
	}

	public String getFirmwareVersion() {
		return this.firmwareVersion;
	}

	protected void setFirmwareVersion(String firmwareVersion) {
		this.firmwareVersion = firmwareVersion;
	}

	public int getMaxOperationSequences() {
		return this.maxOperationSequences;
	}

	protected void setMaxOperationSequences(int maxOperationSequences) {
		this.maxOperationSequences = maxOperationSequences;
	}

	public int getMaxOperationsPerSequence() {
		return this.maxOperationsPerSequence;
	}

	protected void setMaxOperationsPerSequence(int maxOperationsPerSequence) {
		this.maxOperationsPerSequence = maxOperationsPerSequence;
	}

	public int getMaxNumSelectFiltersPerQuery() {
		return this.maxNumSelectFiltersPerQuery;
	}

	protected void setMaxNumSelectFiltersPerQuery(int maxNumSelectFiltersPerQuery) {
		this.maxNumSelectFiltersPerQuery = maxNumSelectFiltersPerQuery;
	}

	public boolean isTagAccessAvailable() {
		return this.tagAccessAvailable;
	}

	protected void setTagAccessAvailable(boolean tagAccessAvailable) {
		this.tagAccessAvailable = tagAccessAvailable;
	}

	public boolean isFilteringAvailable() {
		return this.filteringAvailable;
	}

	protected void setFilteringAvailable(boolean filteringAvailable) {
		this.filteringAvailable = filteringAvailable;
	}

	public boolean isGpiDebounceAvailable() {
		return this.gpiDebounceAvailable;
	}

	protected void setGpiDebounceAvailable(boolean gpiDebounceAvailable) {
		this.gpiDebounceAvailable = gpiDebounceAvailable;
	}

	public boolean isLinkMonitorAvailable() {
		return this.linkMonitorAvailable;
	}

	protected void setLinkMonitorAvailable(boolean linkMonitorAvailable) {
		this.linkMonitorAvailable = linkMonitorAvailable;
	}

	public boolean isMultiwordBlockWriteAvailable() {
		return this.multiwordBlockWriteAvailable;
	}

	protected void setMultiwordBlockWriteAvailable(boolean multiwordBlockWriteAvailable) {
		this.multiwordBlockWriteAvailable = multiwordBlockWriteAvailable;
	}

	public boolean isPhaseAngleReportingAvailable() {
		return this.phaseAngleReportingAvailable;
	}

	public void setPhaseAngleReportingAvailable(boolean phaseAngleReportingAvailable) {
		this.phaseAngleReportingAvailable = phaseAngleReportingAvailable;
	}

	public boolean isFastIdAvailable() {
		return this.fastIdAvailable;
	}

	protected void setFastIdAvailable(boolean fastIdAvailable) {
		this.fastIdAvailable = fastIdAvailable;
	}

	public boolean isImpinjRssiReportingAvailable() {
		return this.impinjRssiReportingAvailable;
	}

	protected void setImpinjRssiReportingAvailable(boolean impinjRssiReportingAvailable) {
		this.impinjRssiReportingAvailable = impinjRssiReportingAvailable;
	}

	public List<TxPowerTableEntry> getTxPowers() {
		return this.txPowers;
	}

	protected void setTxPowers(List<TxPowerTableEntry> txPowers) {
		this.txPowers = txPowers;
	}

	public List<RxSensitivityTableEntry> getRxSensitivities() {
		return this.rxSensitivities;
	}

	protected void setRxSensitivities(List<RxSensitivityTableEntry> rxSensitivities) {
		this.rxSensitivities = rxSensitivities;
	}

	public boolean isHoppingRegion() {
		return this.hoppingRegion;
	}

	protected void setHoppingRegion(boolean hoppingRegion) {
		this.hoppingRegion = hoppingRegion;
	}

	@Deprecated
	public List<ReaderMode> getReaderModes() {
		return this.readerModes;
	}

	@Deprecated
	protected void setReaderModes(List<ReaderMode> readerModes) {
		this.readerModes = readerModes;
	}

	public List<Integer> getRfModes() {
		return this.rfModes;
	}

	protected void setRfModes(List<Integer> rfModes) {
		this.rfModes = rfModes;
	}

	public List<Double> getTxFrequencies() {
		return this.txFrequencies;
	}

	protected void setTxFrequencies(List<Double> txFrequencies) {
		this.txFrequencies = txFrequencies;
	}

	public double getReaderMaxSensitivityActualDbm() {
		return this.readerMaxSensitivityActualDbm;
	}

	protected void setReaderMaxSensitivityActualDbm(double readerMaxSensitivityActualDbm) {
		this.readerMaxSensitivityActualDbm = readerMaxSensitivityActualDbm;
	}

	private void BuildFreqHopTable(GET_READER_CAPABILITIES_RESPONSE capabilities) {
		UnsignedIntegerArray freqs;
		this.txFrequencies = new ArrayList<>();

		if (this.hoppingRegion) {
			freqs = ((FrequencyHopTable) capabilities.getRegulatoryCapabilities().getUHFBandCapabilities()
					.getFrequencyInformation().getFrequencyHopTableList().get(0)).getFrequency();
		} else {
			freqs = capabilities.getRegulatoryCapabilities().getUHFBandCapabilities().getFrequencyInformation()
					.getFixedFrequencyTable().getFrequency();
		}

		this.txFrequencies.clear();
		for (int i = 0; i < freqs.size(); i++)
			this.txFrequencies.add(Double.valueOf(freqs.get(i).toInteger().doubleValue() / 1000.0D));
	}

	private void BuildRxTxTables(GET_READER_CAPABILITIES_RESPONSE capabilities) {
		double llrpRxRssiMinimumDbm;
		this.txPowers = new ArrayList<>();
		this.rxSensitivities = new ArrayList<>();

		int len = capabilities.getGeneralDeviceCapabilities().getReceiveSensitivityTableEntryList().size();

		List<ReceiveSensitivityTableEntry> rxEntries = capabilities.getGeneralDeviceCapabilities()
				.getReceiveSensitivityTableEntryList();

		if (getReaderModel() == ReaderModel.R700) {
			llrpRxRssiMinimumDbm = -90.0D;
		} else {
			llrpRxRssiMinimumDbm = -80.0D;
		}
		this.readerMaxSensitivityActualDbm = llrpRxRssiMinimumDbm;

		for (ReceiveSensitivityTableEntry entry : rxEntries) {
			RxSensitivityTableEntry rxEntry = new RxSensitivityTableEntry();
			rxEntry.Dbm = llrpRxRssiMinimumDbm + entry.getReceiveSensitivityValue().toShort();
			rxEntry.Index = entry.getIndex();
			this.rxSensitivities.add(rxEntry);
		}

		this.txPowers.clear();

		len = capabilities.getRegulatoryCapabilities().getUHFBandCapabilities().getTransmitPowerLevelTableEntryList()
				.size();

		List<TransmitPowerLevelTableEntry> txEntries = capabilities.getRegulatoryCapabilities().getUHFBandCapabilities()
				.getTransmitPowerLevelTableEntryList();
		for (TransmitPowerLevelTableEntry entry : txEntries) {
			TxPowerTableEntry txEntry = new TxPowerTableEntry();
			txEntry.Dbm = entry.getTransmitPowerValue().toShort() / 100.0D;
			txEntry.Index = entry.getIndex();
			this.txPowers.add(txEntry);
		}
	}

	public ReaderCapabilities(ReaderCapabilities fs) {
		if (fs != null) {
			this.txFrequencies = (fs.txFrequencies != null) ? new ArrayList<>(fs.txFrequencies) : null;
			this.antennaCount = fs.antennaCount;
			this.gpiCount = fs.gpiCount;
			this.gpoCount = fs.gpoCount;
			this.modelNumber = fs.modelNumber;
			this.modelName = fs.modelName;
			this.readerModel = fs.readerModel;
			this.serialNumber = fs.serialNumber;
			this.firmwareVersion = fs.firmwareVersion;
			this.maxOperationSequences = fs.maxOperationSequences;
			this.maxOperationsPerSequence = fs.maxOperationsPerSequence;
			this.communicationsStandard = fs.communicationsStandard;
			this.tagAccessAvailable = fs.tagAccessAvailable;
			this.filteringAvailable = fs.filteringAvailable;
			this.gpiDebounceAvailable = fs.gpiDebounceAvailable;
			this.linkMonitorAvailable = fs.linkMonitorAvailable;
			this.multiwordBlockWriteAvailable = fs.multiwordBlockWriteAvailable;
			this.phaseAngleReportingAvailable = fs.phaseAngleReportingAvailable;
			this.fastIdAvailable = fs.fastIdAvailable;
			this.impinjRssiReportingAvailable = fs.impinjRssiReportingAvailable;
			this.txPowers = new ArrayList<>();
			for (TxPowerTableEntry txPowerTableEntry : fs.txPowers) {
				this.txPowers.add(new TxPowerTableEntry(txPowerTableEntry));
			}
			this.rxSensitivities = new ArrayList<>();
			for (RxSensitivityTableEntry rxSensitivityTableEntry : fs.rxSensitivities) {
				this.rxSensitivities.add(new RxSensitivityTableEntry(rxSensitivityTableEntry));
			}
			this.readerMaxSensitivityActualDbm = fs.readerMaxSensitivityActualDbm;
			this.readerModes = (this.readerModes != null) ? new ArrayList<>(fs.readerModes) : null;
			this.rfModes = (this.rfModes != null) ? new ArrayList<>(fs.rfModes) : null;
			this.hoppingRegion = fs.hoppingRegion;
			this.maxNumSelectFiltersPerQuery = fs.maxNumSelectFiltersPerQuery;
		}
	}

	public void save(String path) throws IOException {
		Gson gson = (new GsonBuilder()).setPrettyPrinting().create();
		String output = gson.toJson(this);

		File file = new File(path);
		BufferedWriter out = new BufferedWriter(new FileWriter(file));
		out.write(output);
		out.close();
	}
}