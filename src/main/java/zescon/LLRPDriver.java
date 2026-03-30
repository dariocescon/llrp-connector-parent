package main.java.zescon;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeoutException;
import java.util.logging.Logger;

import org.apache.mina.common.RuntimeIOException;
import org.llrp.ltk.exceptions.InvalidLLRPMessageException;
import org.llrp.ltk.generated.enumerations.AISpecStopTriggerType;
import org.llrp.ltk.generated.enumerations.AirProtocols;
import org.llrp.ltk.generated.enumerations.C1G2StateUnawareAction;
import org.llrp.ltk.generated.enumerations.C1G2TruncateAction;
import org.llrp.ltk.generated.enumerations.GPIPortState;
import org.llrp.ltk.generated.enumerations.GetReaderCapabilitiesRequestedData;
import org.llrp.ltk.generated.enumerations.KeepaliveTriggerType;
import org.llrp.ltk.generated.enumerations.NotificationEventType;
import org.llrp.ltk.generated.enumerations.ROReportTriggerType;
import org.llrp.ltk.generated.enumerations.ROSpecStartTriggerType;
import org.llrp.ltk.generated.enumerations.ROSpecState;
import org.llrp.ltk.generated.enumerations.ROSpecStopTriggerType;
import org.llrp.ltk.generated.enumerations.StatusCode;
import org.llrp.ltk.generated.interfaces.AirProtocolEPCMemorySelector;
import org.llrp.ltk.generated.interfaces.AirProtocolInventoryCommandSettings;
import org.llrp.ltk.generated.interfaces.AirProtocolTagData;
import org.llrp.ltk.generated.interfaces.SpecParameter;
import org.llrp.ltk.generated.messages.ADD_ROSPEC;
import org.llrp.ltk.generated.messages.ADD_ROSPEC_RESPONSE;
import org.llrp.ltk.generated.messages.DELETE_ACCESSSPEC;
import org.llrp.ltk.generated.messages.DELETE_ROSPEC;
import org.llrp.ltk.generated.messages.DISABLE_ROSPEC;
import org.llrp.ltk.generated.messages.ENABLE_ROSPEC;
import org.llrp.ltk.generated.messages.ENABLE_ROSPEC_RESPONSE;
import org.llrp.ltk.generated.messages.ERROR_MESSAGE;
import org.llrp.ltk.generated.messages.GET_READER_CAPABILITIES;
import org.llrp.ltk.generated.messages.GET_READER_CAPABILITIES_RESPONSE;
import org.llrp.ltk.generated.messages.KEEPALIVE;
import org.llrp.ltk.generated.messages.KEEPALIVE_ACK;
import org.llrp.ltk.generated.messages.READER_EVENT_NOTIFICATION;
import org.llrp.ltk.generated.messages.RO_ACCESS_REPORT;
import org.llrp.ltk.generated.messages.SET_READER_CONFIG;
import org.llrp.ltk.generated.messages.SET_READER_CONFIG_RESPONSE;
import org.llrp.ltk.generated.messages.START_ROSPEC;
import org.llrp.ltk.generated.messages.START_ROSPEC_RESPONSE;
import org.llrp.ltk.generated.messages.STOP_ROSPEC;
import org.llrp.ltk.generated.messages.STOP_ROSPEC_RESPONSE;
import org.llrp.ltk.generated.parameters.AISpec;
import org.llrp.ltk.generated.parameters.AISpecStopTrigger;
import org.llrp.ltk.generated.parameters.AntennaConfiguration;
import org.llrp.ltk.generated.parameters.C1G2EPCMemorySelector;
import org.llrp.ltk.generated.parameters.C1G2Filter;
import org.llrp.ltk.generated.parameters.C1G2InventoryCommand;
import org.llrp.ltk.generated.parameters.C1G2RFControl;
import org.llrp.ltk.generated.parameters.C1G2SingulationControl;
import org.llrp.ltk.generated.parameters.C1G2TagInventoryMask;
import org.llrp.ltk.generated.parameters.C1G2TagInventoryStateUnawareFilterAction;
import org.llrp.ltk.generated.parameters.C1G2_CRC;
import org.llrp.ltk.generated.parameters.C1G2_PC;
import org.llrp.ltk.generated.parameters.EPCData;
import org.llrp.ltk.generated.parameters.EPC_96;
import org.llrp.ltk.generated.parameters.EventNotificationState;
import org.llrp.ltk.generated.parameters.EventsAndReports;
import org.llrp.ltk.generated.parameters.GPIPortCurrentState;
import org.llrp.ltk.generated.parameters.GPOWriteData;
import org.llrp.ltk.generated.parameters.GeneralDeviceCapabilities;
import org.llrp.ltk.generated.parameters.InventoryParameterSpec;
import org.llrp.ltk.generated.parameters.KeepaliveSpec;
import org.llrp.ltk.generated.parameters.RFReceiver;
import org.llrp.ltk.generated.parameters.RFTransmitter;
import org.llrp.ltk.generated.parameters.ROBoundarySpec;
import org.llrp.ltk.generated.parameters.ROReportSpec;
import org.llrp.ltk.generated.parameters.ROSpec;
import org.llrp.ltk.generated.parameters.ROSpecStartTrigger;
import org.llrp.ltk.generated.parameters.ROSpecStopTrigger;
import org.llrp.ltk.generated.parameters.ReaderEventNotificationSpec;
import org.llrp.ltk.generated.parameters.TagReportContentSelector;
import org.llrp.ltk.generated.parameters.TagReportData;
import org.llrp.ltk.net.LLRPConnection;
import org.llrp.ltk.net.LLRPConnectionAttemptFailedException;
import org.llrp.ltk.net.LLRPConnector;
import org.llrp.ltk.net.LLRPEndpoint;
import org.llrp.ltk.net.LLRPIoHandlerAdapter;
import org.llrp.ltk.net.LLRPIoHandlerAdapterImpl;
import org.llrp.ltk.types.Bit;
import org.llrp.ltk.types.BitArray_HEX;
import org.llrp.ltk.types.LLRPMessage;
import org.llrp.ltk.types.LLRPParameter;
import org.llrp.ltk.types.TwoBitField;
import org.llrp.ltk.types.UnsignedByte;
import org.llrp.ltk.types.UnsignedInteger;
import org.llrp.ltk.types.UnsignedShort;
import org.llrp.ltk.types.UnsignedShortArray;

import main.java.zescon.exception.OctaneSdkException;
import main.java.zescon.features.ReaderCapabilities;
import main.java.zescon.features.RxSensitivityTableEntry;
import main.java.zescon.features.TxPowerTableEntry;
import main.java.zescon.handlers.KeepAliveHandler;
import main.java.zescon.handlers.MessageHandler;
import main.java.zescon.inventory.Tag;
import main.java.zescon.inventory.TagReport;
import main.java.zescon.listener.KeepaliveEvent;
import main.java.zescon.listener.KeepaliveListener;
import main.java.zescon.listener.KeepaliveTimeoutListener;
import main.java.zescon.listener.TagReportListener;
import main.java.zescon.listener.TagReportListenerImplementation;
import main.java.zescon.settings.SearchMode;
import main.java.zescon.settings.antenna.AntennaConfig;
import main.java.zescon.settings.antenna.AntennaConfigGroup;
import main.java.zescon.settings.filter.FilterSettings;
import main.java.zescon.settings.filter.TagFilter;
import main.java.zescon.settings.filter.TagFilterMode;
import main.java.zescon.settings.filter.TagFilterOp;
import main.java.zescon.settings.filter.TagFilterStateUnawareAction;
import main.java.zescon.settings.filter.TagSelectFilter;
import main.java.zescon.settings.gpio.GpiConfig;
import main.java.zescon.settings.gpio.GpoConfig;
import main.java.zescon.settings.report.ReportConfig;
import main.java.zescon.settings.report.ReportMode;
import main.java.zescon.settings.tag.TagData;

public class LLRPDriver implements LLRPEndpoint, KeepaliveTimeoutListener {

	static final int RO_SPEC_ID = 14150;
	private static final UnsignedShort UNIVERSAL_ANTENNA_ID = new UnsignedShort(0);
	static final int RO_SPEC_INDEX = 0;
	static final int DEFAULT_TIMEOUT_MS = 5000;
	static final int DEFAULT_LLRP_PORT_UNSECURED = 5084;
	static final int DEFAULT_LLRP_PORT_ENCRYPTED = 5085;
	static final int ACCESS_PASSWORD_LENGTH_BITS = 32;
	private final ConcurrentHashMap<Integer, TagData> outstandingAuthenticateRequests = new ConcurrentHashMap<>();

	private final Logger logger = Logger.getLogger("LLRPDriver");

	private MessageHandler messageHandler;
	private KeepAliveHandler keepAliveHandler;

	int messageID;
	LLRPConnection readerConnection;
	int messageTimeout;
	int connectTimeout;
	TagReportListener tagReportListener;
//	TagOpCompleteListener tagOpCompleteListener;
//	DiagnosticsReportListener diagnosticsReportListener;
//	GpiChangeListener gpiChangeListener;
//	AntennaChangeListener antennaChangeListener;
//	AntennaStartListener antennaStartListener;
//	EndOfCycleListener endOfCycleListener;
	KeepaliveListener keepaliveListener;
//	ConnectionLostListener connectionLostListener;
//	ReaderStartListener readerStartListener;
//	ReaderStopListener readerStopListener;
//	BufferWarningListener bufferWarningListener;
//	BufferOverflowListener bufferOverflowListener;
//	ConnectionAttemptListener connectionAttemptListener;
//	ConnectionCloseListener connectionCloseListener;
	KeepaliveTimer keepAliveTimer;
	String name;
	String address;
	int port;
	ReaderCapabilities readerCapabilities = null;

	public static void main(String[] args) throws InterruptedException, OctaneSdkException {
//		String address = "192.168.1.109";
		String address = "FX9600FAD847";
		String name = "FX9600";
		int port = 5084;
		int connTimeout = 2000;
		LLRPDriver driver = null;
		try {
			driver = new LLRPDriver(address, port, connTimeout, name);
			driver.start();
		} catch (OctaneSdkException e) {
			e.printStackTrace();
		}
		Scanner s = new Scanner(System.in);
		s.nextLine();
		System.out.println("Stopping");
		driver.stop();
		driver.disconnect();
		System.err.println("Stopped");
		System.exit(-1);
	}

	private void configure(ReaderConfig config) throws OctaneSdkException {
		ReportConfig report = config.getReport();

		report.setIncludeAntennaPortNumber(true);
		report.setMode(ReportMode.Individual);
		report.setIncludePeakRssi(true);

		config.setRfMode(0);
		config.setSession(1);
		config.setSearchMode(SearchMode.DualTarget);

		for (RxSensitivityTableEntry rxs : this.readerCapabilities.getRxSensitivities()) {
			System.err.println(rxs);
		}
		
		// Enable antenna #1. Disable all others.
		AntennaConfigGroup antennas = config.getAntennas();
		antennas.disableAll();
		antennas.enableById(new short[] { 1 });

		// Set the Transmit Power and
		// Receive Sensitivity to the maximum.
		antennas.getAntenna((short) 1).setIsMaxRxSensitivity(false);
		antennas.getAntenna((short) 1).setIsMaxTxPower(false);
		antennas.getAntenna((short) 1).setTxPowerinDbm(15.5);

	}

	public LLRPDriver(String address, int port, int connTimeout, String name) throws OctaneSdkException {
		this.messageID = 0;
		this.name = name;
		this.keepAliveTimer = null;
		this.messageHandler = null;
		this.keepAliveHandler = null;

		this.connectTimeout = connTimeout;
		this.connectToReader(address, port);

		// get reader capabilities --> creo i settings di default
		retrieveReaderCapabilities();

		final long numberOfAntennas = this.readerCapabilities.getAntennaCount();
		final int numberOfGpis = this.readerCapabilities.getGpiCount();
		final int numberOfGpos = this.readerCapabilities.getGpoCount();
		final String firmware = this.readerCapabilities.getFirmwareVersion();
		ReaderConfig config = this.getDefaultConfig(numberOfAntennas, numberOfGpis, numberOfGpos, firmware);

		this.configure(config);

		startMessageHandler();
		startKeepAliveHandler();
		startKeepAliveTimer(config);

		final SET_READER_CONFIG srcm = this.buildSetReaderConfigMessageLLRP(config);
		final ADD_ROSPEC arm = buildAddROSpecMessage(config);

		this.apply(srcm, arm, false);
		this.setTagReportListener(new TagReportListenerImplementation());
	}

	private void apply(SET_READER_CONFIG srcm, ADD_ROSPEC arm, boolean resetToFactorySettings)
			throws OctaneSdkException {
		if (this.readerConnection != null) {
			this.keepAliveTimer.stop();

			if (resetToFactorySettings) {
				resetToFactoryDefaults();
			}
			this.outstandingAuthenticateRequests.clear();
			deleteRoSpecs();
			deleteAccessSpecs();
			setReaderConfig(srcm);
			addRoSpec(arm);
			enableRoSpec();
		} else {
			String msg = "You must connect to the reader before configuring it.";
			throw new OctaneSdkException(msg);
		}
	}

	public void start() throws OctaneSdkException {
		if (this.readerConnection != null) {
			enableRoSpec();
			startRoSpec();
		} else {
			throw new OctaneSdkException("You must connect to the reader before starting it.");
		}
	}

	public void stop() throws OctaneSdkException {
		if (this.readerConnection != null) {
			disableRoSpec();
		}
	}

	private void connectToReader(String address, int port) throws OctaneSdkException {
		boolean useTLS = false;
		this.connect(address, port, useTLS);
	}

	public void onKeepaliveTimeout() {

	}

	private ReaderConfig getDefaultConfig(long numberOfAntennas, int numberOfGpis, int numberOfGpos,
			String firmwareVersion) {
		ReaderConfig config = new ReaderConfig(numberOfAntennas, numberOfGpis, numberOfGpos, firmwareVersion);
		return config;
	}

	public void connect(String address, int port, boolean useTLS) throws OctaneSdkException {
		LLRPIoHandlerAdapterImpl llrpio = new LLRPIoHandlerAdapterImpl();
		llrpio.setKeepAliveAck(false);
		llrpio.setKeepAliveForward(true);

		if (this.readerConnection == null) {
			this.readerConnection = (LLRPConnection) new LLRPConnector(this, address, (LLRPIoHandlerAdapter) llrpio);
		}

		llrpio.setConnection(this.readerConnection);
		((LLRPConnector) this.readerConnection).setPort(port);

		try {
			((LLRPConnector) this.readerConnection).connect((long) this.connectTimeout);
		} catch (LLRPConnectionAttemptFailedException llrpConnectionAttemptFailedEx) {
			this.readerConnection = null;
			throw new OctaneSdkException(
					"Error connecting to the reader (" + address + ") : " + llrpConnectionAttemptFailedEx.getMessage());
		} catch (RuntimeIOException runtimeIoException) {
			this.readerConnection = null;
			throw new OctaneSdkException(
					"Error connecting to the reader (" + address + ") : " + runtimeIoException.getMessage());
		}

		this.address = address;
		this.port = port;
		this.logger.info("Connected");
	}

	void startKeepAliveHandler() {
		if (this.keepAliveHandler == null || !this.keepAliveHandler.isAlive()) {
			this.keepAliveHandler = new KeepAliveHandler(this);
			this.keepAliveHandler.start();
		}
	}

	void startKeepAliveTimer(ReaderConfig config) {
		this.keepAliveTimer = new KeepaliveTimer();
		this.keepAliveTimer.setKeepaliveTimeoutListener(this);

		if (config.getKeepalives().getEnabled().booleanValue()) {
			this.keepAliveTimer.setInterval((long) (config.getKeepalives().getPeriodInMs() * 1.5D));
			this.keepAliveTimer.start();
		} else {
			this.keepAliveTimer.stop();
		}
	}

	void startMessageHandler() {
		if (this.messageHandler == null || !this.messageHandler.isAlive()) {
			this.messageHandler = new MessageHandler(this);
			this.messageHandler.start();
		}
	}

	public ReaderCapabilities retrieveReaderCapabilities() throws OctaneSdkException {
		final GET_READER_CAPABILITIES_RESPONSE rsp = getReaderCapabilitiesFromDevice();
		final ReaderCapabilities capabilities = new ReaderCapabilities(rsp);
		this.readerCapabilities = new ReaderCapabilities(capabilities);
		return capabilities;
	}

	public void disconnect() {
		if (this.readerConnection != null) {
			this.keepAliveTimer.stop();
			((LLRPConnector) this.readerConnection).disconnect();
			this.readerConnection = null;
			if (this.messageHandler != null) {
				this.messageHandler.interrupt();
			}
			if (this.keepAliveHandler != null) {
				this.keepAliveHandler.interrupt();
			}
			try {
				if (this.messageHandler != null) {
					this.messageHandler.join(5000L);
				}
				if (this.keepAliveHandler != null) {
					this.keepAliveHandler.join(5000L);
				}
			} catch (InterruptedException e) {

				e.printStackTrace();
			}
		}
	}

	UnsignedInteger getUniqueMessageID() {
		return new UnsignedInteger(this.messageID++);
	}

	private SET_READER_CONFIG buildSetReaderConfigMessageLLRP(ReaderConfig config) {

		final SET_READER_CONFIG msg = new SET_READER_CONFIG();
		msg.setMessageID(getUniqueMessageID());
		msg.setResetToFactoryDefault(new Bit(false));

		ROReportSpec roReportSpec = new ROReportSpec();
		TagReportContentSelector tagReportContentSelector = new TagReportContentSelector();
		tagReportContentSelector.setEnableAccessSpecID(new Bit(true));
		tagReportContentSelector.setEnableAntennaID(new Bit(false));
		tagReportContentSelector.setEnableChannelIndex(new Bit(false));
		tagReportContentSelector.setEnableFirstSeenTimestamp(new Bit(false));
		tagReportContentSelector.setEnableInventoryParameterSpecID(new Bit(false));
		tagReportContentSelector.setEnableLastSeenTimestamp(new Bit(false));
		tagReportContentSelector.setEnablePeakRSSI(new Bit(false));
		tagReportContentSelector.setEnableROSpecID(new Bit(false));
		tagReportContentSelector.setEnableSpecIndex(new Bit(false));
		tagReportContentSelector.setEnableTagSeenCount(new Bit(false));
		roReportSpec.setTagReportContentSelector(tagReportContentSelector);
		roReportSpec.setROReportTrigger(new ROReportTriggerType(2));
		roReportSpec.setN(new UnsignedShort(1));
		msg.setROReportSpec(roReportSpec);

		addAntennaConfiguration(msg, config);

		if (config.getKeepalives().getEnabled().booleanValue()) {
			KeepaliveSpec kaSpec = new KeepaliveSpec();
			kaSpec.setKeepaliveTriggerType(new KeepaliveTriggerType(1));
			kaSpec.setPeriodicTriggerValue(new UnsignedInteger(config.getKeepalives().getPeriodInMs()));
			msg.setKeepaliveSpec(kaSpec);
		}
		msg.setGPIPortCurrentStateList(new ArrayList());

		final ReaderEventNotificationSpec readerEventNotificationSpec = new ReaderEventNotificationSpec();

		final EventNotificationState e1 = new EventNotificationState();
		e1.setEventType(new NotificationEventType(1));
		e1.setNotificationState(new Bit(true));
		readerEventNotificationSpec.addToEventNotificationStateList(e1);

		final EventNotificationState e2 = new EventNotificationState();
		e2.setEventType(new NotificationEventType(8));

		e2.setNotificationState(new Bit(true));
		readerEventNotificationSpec.addToEventNotificationStateList(e2);

		final EventNotificationState e3 = new EventNotificationState();
		e3.setEventType(new NotificationEventType(3));

		e3.setNotificationState(new Bit(true));
		readerEventNotificationSpec.addToEventNotificationStateList(e3);

		final EventNotificationState e4 = new EventNotificationState();
		e4.setEventType(new NotificationEventType(2));

		e4.setNotificationState(new Bit(true));
		readerEventNotificationSpec.addToEventNotificationStateList(e4);

		final EventNotificationState e5 = new EventNotificationState();
		e5.setEventType(new NotificationEventType(4));

		e5.setNotificationState(new Bit(true));
		readerEventNotificationSpec.addToEventNotificationStateList(e5);

		msg.setReaderEventNotificationSpec(readerEventNotificationSpec);

		for (GpoConfig gpo : config.getGpos()) {
			final GPOWriteData gpo_llrp = new GPOWriteData();
			gpo_llrp.setGPOPortNumber(new UnsignedShort(gpo.getPortNumber()));
			gpo_llrp.setGPOData(new Bit(false));
			msg.addToGPOWriteDataList(gpo_llrp);
		}

		int index = 0;

		for (GpiConfig gpi : config.getGpis()) {
			final GPIPortCurrentState gpiPortCurrentStateParam = new GPIPortCurrentState();
			gpiPortCurrentStateParam.setGPIPortNum(new UnsignedShort(gpi.getPortNumber()));

			if (gpi.getIsEnabled().booleanValue()) {

				gpiPortCurrentStateParam.setConfig(new Bit(true));
				gpiPortCurrentStateParam.setState(new GPIPortState(0));

			} else {

				gpiPortCurrentStateParam.setConfig(new Bit(false));

				GPIPortState portStateForDisabledGPI = new GPIPortState();
				portStateForDisabledGPI.set(2);
				gpiPortCurrentStateParam.setState(portStateForDisabledGPI);
			}

			msg.addToGPIPortCurrentStateList(gpiPortCurrentStateParam);

			index++;
		}

		EventsAndReports eventsAndReports = new EventsAndReports();
		if (config.getHoldReportsOnDisconnect().booleanValue()) {
			eventsAndReports.setHoldEventsAndReportsUponReconnect(new Bit(true));
		} else {
			eventsAndReports.setHoldEventsAndReportsUponReconnect(new Bit(false));
		}
		msg.setEventsAndReports(eventsAndReports);

		return msg;
	}

	private void addAntennaConfiguration(SET_READER_CONFIG readerConfig, ReaderConfig settings) {

		C1G2InventoryCommand c1G2InventoryCommand = new C1G2InventoryCommand();
		c1G2InventoryCommand.setTagInventoryStateAware(new Bit(false));

		AntennaConfiguration antConfig = new AntennaConfiguration();
		antConfig.setAntennaID(UNIVERSAL_ANTENNA_ID);
		antConfig.getAirProtocolInventoryCommandSettingsList().add(c1G2InventoryCommand);

		List<AntennaConfiguration> antennaConfigList = new ArrayList<>();
		antennaConfigList.add(antConfig);
		readerConfig.setAntennaConfigurationList(antennaConfigList);

	}

	@Override
	public void errorOccured(String arg0) {
		// TODO Auto-generated method stub

	}

	@Override
	public void messageReceived(LLRPMessage message) {
		if (message.getTypeNum() == KEEPALIVE.TYPENUM) {
			if (this.keepAliveHandler != null) {
				this.keepAliveHandler.add(message);
			}
		} else if (this.messageHandler != null) {
			
			this.messageHandler.add(message);
		}
	}

	GET_READER_CAPABILITIES_RESPONSE getReaderCapabilitiesFromDevice() throws OctaneSdkException {
		GET_READER_CAPABILITIES get = new GET_READER_CAPABILITIES();
		GetReaderCapabilitiesRequestedData data = new GetReaderCapabilitiesRequestedData(0);

		get.setRequestedData(data);
		get.setMessageID(getUniqueMessageID());

		try {
			LLRPMessage response = this.readerConnection.transact((LLRPMessage) get, this.messageTimeout);

			GET_READER_CAPABILITIES_RESPONSE gresp = (GET_READER_CAPABILITIES_RESPONSE) response;
			StatusCode status = gresp.getLLRPStatus().getStatusCode();
			if (status.equals(new StatusCode("M_Success"))) {

				GeneralDeviceCapabilities dev_cap = gresp.getGeneralDeviceCapabilities();
				if (dev_cap != null) {
					this.logger.info(dev_cap.getDeviceManufacturerName().toString());
				}
			} else {
				throw new OctaneSdkException("GetCapabilities exception. [status]=[" + status.toXMLString() + "]");
			}
			return gresp;
		} catch (Exception ex) {
			throw new OctaneSdkException("GetCapabilities exception: " + ex.getMessage());
		}
	}

	public void doMessageReceived(LLRPMessage message) {
		if (message.getTypeNum() == RO_ACCESS_REPORT.TYPENUM) {
			RO_ACCESS_REPORT report = (RO_ACCESS_REPORT) message;
			try {
				onTagReportAvailableInternal(report);
			} catch (OctaneSdkException e) {
				this.logger
						.severe("LLRPDriver doMessageReceived RO_ACCESS_REPORT -- error occurred: " + e.getMessage());
				e.printStackTrace();
			}
		} else if (message.getTypeNum() == READER_EVENT_NOTIFICATION.TYPENUM) {
			READER_EVENT_NOTIFICATION readerEventNotification = (READER_EVENT_NOTIFICATION) message;

			try {
				onReaderEventInternal(readerEventNotification); // TODO readerEvent
			} catch (Exception e) {
				this.logger.severe(
						"LLRPDriver doMessageReceived READER_EVENT_NOTIFICATION -- error occurred: " + e.getMessage());
				e.printStackTrace();
			}
		} else if (message.getTypeNum() == KEEPALIVE.TYPENUM) {
			KEEPALIVE keepalive = (KEEPALIVE) message;
			onKeepaliveMessage(keepalive);
		}
	}

	void onKeepaliveMessage(KEEPALIVE msg) {
		this.keepAliveTimer.stop();
		this.keepAliveTimer.start();

		KEEPALIVE_ACK ack = new KEEPALIVE_ACK();
		ack.setMessageID(msg.getMessageID());
		this.readerConnection.send((LLRPMessage) ack);

		if (this.keepaliveListener != null) {
			this.keepaliveListener.onKeepalive(this, new KeepaliveEvent());
		}
	}

	public String getName() {
		return this.name;
	}

	public String getAddress() {
		return this.address;
	}

	public TagReportListener getTagReportListener() {
		return this.tagReportListener;
	}

	public void setTagReportListener(TagReportListener tagReportListener) {
		this.tagReportListener = tagReportListener;
	}

	public void removeTagReportListener() {
		this.tagReportListener = null;
	}

	private void onTagReportAvailableInternal(RO_ACCESS_REPORT msg) throws OctaneSdkException {
		if (msg.getTagReportDataList() != null && msg.getTagReportDataList().size() > 0) {
			TagReport invReport = new TagReport();

			List<TagReportData> tdlist = msg.getTagReportDataList();

			for (TagReportData tr : tdlist) {
				Tag tag = buildTag(tr);
				if (tag != null) {
					invReport.addTag(tag);
				}
			}

			if (invReport.getTags().size() > 0 && this.tagReportListener != null) {
				this.tagReportListener.onTagReported(this, invReport);
			}
		}
	}

	private Tag buildTag(TagReportData tr) throws OctaneSdkException {
		Tag tag = new Tag();

		if (tr.getEPCParameter() != null) {
			LLRPParameter epcParameter = (LLRPParameter) tr.getEPCParameter();

			if (epcParameter.getName().equals("EPC_96")) {
				EPC_96 epc96 = (EPC_96) epcParameter;

				tag.setEpc(TagData.fromHexString(epc96.getEPC().toString()));
			} else if (epcParameter.getName().equals("EPCData")) {
				EPCData epcData = (EPCData) epcParameter;

				tag.setEpc(TagData.fromHexString(epcData.getEPC().toString()));
			}

			if (tr.getAntennaID() != null) {
				tag.setAntennaPortNumber(tr.getAntennaID().getAntennaID().toShort());
				tag.setAntennaPortNumberPresent(true);
			}

			if (tr.getChannelIndex() != null) {
				tag.setChannelInMhz(((Double) this.readerCapabilities.getTxFrequencies()
						.get(tr.getChannelIndex().getChannelIndex().intValue() - 1)).doubleValue());
				tag.setChannelInMhzPresent(true);
			}

			if (tr.getFirstSeenTimestampUTC() != null) {
				tag.setFirstSeenTime(tr.getFirstSeenTimestampUTC().getMicroseconds().toLong());
				tag.setFirstSeenTimePresent(true);
			}else {
				tag.setFirstSeenTime(System.currentTimeMillis());
				tag.setFirstSeenTimePresent(true);
			}

			if (tr.getLastSeenTimestampUTC() != null) {
				tag.setLastSeenTime(tr.getLastSeenTimestampUTC().getMicroseconds().toLong());
				tag.setLastSeenTimePresent(true);
			}else {
				tag.setLastSeenTime(System.currentTimeMillis());
				tag.setLastSeenTimePresent(true);
			}

			if (tr.getTagSeenCount() != null) {
				tag.setTagSeenCount(tr.getTagSeenCount().getTagCount().toShort());
				tag.setSeenCountPresent(true);
			}

			for (AirProtocolTagData airProtocolTagData : tr.getAirProtocolTagDataList()) {
				if (airProtocolTagData instanceof C1G2_CRC) {
					C1G2_CRC crc = (C1G2_CRC) airProtocolTagData;
					tag.setCrc(crc.getCRC().toShort());
					tag.setCrcPresent(true);
					continue;
				}
				if (airProtocolTagData instanceof C1G2_PC) {
					C1G2_PC pc = (C1G2_PC) airProtocolTagData;
					tag.setPcBits(pc.getPC_Bits().toShort());
					tag.setPcBitsPresent(true);
				}
			}
			return tag;
		}
		return null;
	}

	void onReaderEventInternal(READER_EVENT_NOTIFICATION readerEvent) {
		System.err.println(readerEvent.getName());
//		if (readerEvent.getReaderEventNotificationData().getGPIEvent() != null) {
//
//			GpiEvent e = new GpiEvent();
//			e.setPortNumber(readerEvent.getReaderEventNotificationData().getGPIEvent().getGPIPortNumber().toShort());
//			e.setState(readerEvent.getReaderEventNotificationData().getGPIEvent().getGPIEvent().toBoolean());
//
//			if (this.gpiChangeListener != null) {
//				this.gpiChangeListener.onGpiChanged(this, e);
//			}
//		}
//
//		if (readerEvent.getReaderEventNotificationData().getAntennaEvent() != null) {
//
//			AntennaEvent e = new AntennaEvent();
//			e.setPortNumber(readerEvent.getReaderEventNotificationData().getAntennaEvent().getAntennaID().toShort());
//
//			AntennaEventType aet = readerEvent.getReaderEventNotificationData().getAntennaEvent().getEventType();
//			e.setState(AntennaEventType.valueOf(aet.intValue()));
//
//			if (this.antennaChangeListener != null) {
//				this.antennaChangeListener.onAntennaChanged(this, e);
//			}
//		}
//
//		AISpecEvent aiSpecEvent = readerEvent.getReaderEventNotificationData().getAISpecEvent();
//		if (aiSpecEvent != null && aiSpecEvent.getEventType().intValue() == 0) {
//			if (this.endOfCycleListener != null) {
//				this.endOfCycleListener.onEndOfCycle(this);
//			}
//		}
//
//		for (Custom custom : readerEvent.getReaderEventNotificationData().getCustomList()) {
//			if (custom instanceof ImpinjAntennaAttemptEvent) {
//
//				ImpinjAntennaAttemptEvent impinjAntennaAttemptEvent = (ImpinjAntennaAttemptEvent) custom;
//
//				AntennaEvent e = new AntennaEvent();
//				e.setPortNumber(impinjAntennaAttemptEvent.getAntennaID().toShort());
//				e.setState(AntennaEventType.AntennaStarted);
//				if (this.antennaStartListener != null) {
//					this.antennaStartListener.onAntennaStarted(this, e);
//				}
//
//				break;
//			}
//		}
//
//		if (readerEvent.getReaderEventNotificationData().getReportBufferLevelWarningEvent() != null) {
//			BufferWarningEvent e = new BufferWarningEvent();
//
//			e.setPercentFull(readerEvent.getReaderEventNotificationData().getReportBufferLevelWarningEvent()
//					.getReportBufferPercentageFull().toByte());
//
//			if (this.bufferWarningListener != null) {
//				this.bufferWarningListener.onBufferWarning(this, e);
//			}
//		}
//
//		if (readerEvent.getReaderEventNotificationData().getReportBufferOverflowErrorEvent() != null) {
//			BufferOverflowEvent e = new BufferOverflowEvent();
//
//			if (this.bufferOverflowListener != null) {
//				this.bufferOverflowListener.onBufferOverflow(this, e);
//			}
//		}
//
//		if (readerEvent.getReaderEventNotificationData().getROSpecEvent() != null) {
//			ROSpecEvent r = readerEvent.getReaderEventNotificationData().getROSpecEvent();
//
//			if (r.getEventType().intValue() == 0) {
//				if (this.readerStartListener != null) {
//					this.readerStartListener.onReaderStart(this, new ReaderStartEvent());
//				}
//			}
//
//			if (r.getEventType().intValue() == 1 && this.readerStopListener != null) {
//				this.readerStopListener.onReaderStop(this, new ReaderStopEvent());
//			}
//		}
//
//		if (readerEvent.getReaderEventNotificationData().getConnectionAttemptEvent() != null) {
//			ConnectionAttemptEvent re = readerEvent.getReaderEventNotificationData().getConnectionAttemptEvent();
//
//			if (re.getStatus().intValue() == 4 && this.connectionAttemptListener != null) {
//				this.connectionAttemptListener.onConnectionAttempt(this, new ConnectionAttemptEvent());
//			}
//		}
//
//		if (readerEvent.getReaderEventNotificationData().getConnectionCloseEvent() != null
//				&& this.connectionCloseListener != null) {
//			this.connectionCloseListener.onConnectionClose(this, new ConnectionCloseEvent());
//		}
	}

	public ADD_ROSPEC buildAddROSpecMessage(ReaderConfig config) throws OctaneSdkException {
		ADD_ROSPEC addRoSpec = new ADD_ROSPEC();

		ROSpec roSpec = new ROSpec();

		this.outstandingAuthenticateRequests.clear();

		ROSpecState currentState = new ROSpecState();
		currentState.set(0);
		roSpec.setCurrentState(currentState);
		roSpec.setPriority(new UnsignedByte(0));

		UnsignedInteger roSpecId = new UnsignedInteger(14150);
		roSpec.setROSpecID(roSpecId);

		addRoSpec.setMessageID(getUniqueMessageID());

		ROBoundarySpec roBoundarySpec = new ROBoundarySpec();

		ROSpecStartTrigger roSpecStartTrigger = new ROSpecStartTrigger();
		ROSpecStartTriggerType roSpecStartTriggerType = new ROSpecStartTriggerType(0);
		roSpecStartTrigger.setROSpecStartTriggerType(roSpecStartTriggerType);

		ROSpecStopTrigger roSpecStopTrigger = new ROSpecStopTrigger();
		ROSpecStopTriggerType roSpecStopTriggerType = new ROSpecStopTriggerType(0);
		roSpecStopTrigger.setROSpecStopTriggerType(roSpecStopTriggerType);
		roSpecStopTrigger.setDurationTriggerValue(new UnsignedInteger(0));

		roSpec.addToSpecParameterList(getSpecParameter(config));

		ROReportSpec roReportSpec = new ROReportSpec();

		ReportConfig reportConfig = config.getReport();

		if (reportConfig.getMode() == ReportMode.Individual) {
			roReportSpec.setROReportTrigger(new ROReportTriggerType(2));

			roReportSpec.setN(new UnsignedShort(1));
		} else if (reportConfig.getMode() == ReportMode.BatchAfterStop) {
			roReportSpec.setROReportTrigger(new ROReportTriggerType(2));

			roReportSpec.setN(new UnsignedShort(0));
		} else if (reportConfig.getMode() == ReportMode.WaitForQuery) {
			roReportSpec.setROReportTrigger(new ROReportTriggerType(0));

			roReportSpec.setN(new UnsignedShort(0));
		}

		TagReportContentSelector tagReportContentSelector = new TagReportContentSelector();

		tagReportContentSelector.setEnableAccessSpecID(new Bit(true));
		tagReportContentSelector.setEnableAntennaID(new Bit(reportConfig.getIncludeAntennaPortNumber()));
		tagReportContentSelector.setEnableChannelIndex(new Bit(reportConfig.getIncludeChannel()));
		tagReportContentSelector.setEnableFirstSeenTimestamp(new Bit(reportConfig.getIncludeFirstSeenTime()));
		tagReportContentSelector.setEnableLastSeenTimestamp(new Bit(reportConfig.getIncludeLastSeenTime()));

		if ((reportConfig.getIncludeCrc() != null && reportConfig.getIncludeCrc().booleanValue())
				|| (reportConfig.getIncludePcBits() != null && reportConfig.getIncludePcBits().booleanValue())) {
			C1G2EPCMemorySelector memSel = new C1G2EPCMemorySelector();
			memSel.setEnableCRC(new Bit(reportConfig.getIncludeCrc()));
			memSel.setEnablePCBits(new Bit(reportConfig.getIncludePcBits()));

			tagReportContentSelector.addToAirProtocolEPCMemorySelectorList((AirProtocolEPCMemorySelector) memSel);
		}

		tagReportContentSelector.setEnableInventoryParameterSpecID(new Bit(false));

		tagReportContentSelector.setEnablePeakRSSI(new Bit(false));

		tagReportContentSelector.setEnableROSpecID(new Bit(false));

		tagReportContentSelector.setEnableSpecIndex(new Bit(false));

		tagReportContentSelector.setEnableTagSeenCount(new Bit(reportConfig.getIncludeSeenCount()));

		roReportSpec.setTagReportContentSelector(tagReportContentSelector);

		roBoundarySpec.setROSpecStartTrigger(roSpecStartTrigger);
		roBoundarySpec.setROSpecStopTrigger(roSpecStopTrigger);
		roSpec.setROBoundarySpec(roBoundarySpec);
		roSpec.setROReportSpec(roReportSpec);

		addRoSpec.setROSpec(roSpec);
		return addRoSpec;
	}

	public SpecParameter getSpecParameter(ReaderConfig config) throws OctaneSdkException {
		AISpec aISpec = getAiSpec(config);
		SpecParameter outputSpec = null;
		return (SpecParameter) aISpec;
	}

	AISpec getAiSpec(ReaderConfig config) throws OctaneSdkException {
		short numEnabledAntennas = 0;
		short index = 0;

		AISpec aiSpec = new AISpec();

		UnsignedShortArray antennaIDs = new UnsignedShortArray();

		for (AntennaConfig antenna : config.getAntennas()) {
			if (antenna.isEnabled()) {
				antennaIDs.add(new UnsignedShort(antenna.getPortNumber()));
				numEnabledAntennas = (short) (numEnabledAntennas + 1);
			}
		}

		aiSpec.setAntennaIDs(antennaIDs);

		AISpecStopTrigger aiSpecStopTrigger = new AISpecStopTrigger();
		AISpecStopTriggerType aiSpecStopTriggerType = new AISpecStopTriggerType();
		aiSpecStopTriggerType.set(0);
		aiSpecStopTrigger.setAISpecStopTriggerType(aiSpecStopTriggerType);
		aiSpecStopTrigger.setDurationTrigger(new UnsignedInteger(0));
		aiSpec.setAISpecStopTrigger(aiSpecStopTrigger);

		C1G2InventoryCommand c1g2Inv = new C1G2InventoryCommand();

		c1g2Inv.setTagInventoryStateAware(new Bit(false));
		C1G2RFControl c1g2RF = new C1G2RFControl();

		C1G2Filter[] c1g2Filters = getC1G2Filters(config.getFilters());
		if (c1g2Filters != null) {
			c1g2Inv.setC1G2FilterList(Arrays.asList(c1g2Filters));
		}

		if (config.getRfMode() == null) {
			c1g2RF.setModeIndex(new UnsignedShort(config.getReaderMode().getValue()));
		} else {

			c1g2RF.setModeIndex(new UnsignedShort(config.getRfMode()));
		}

		c1g2RF.setTari(new UnsignedShort(0));
		c1g2Inv.setC1G2RFControl(c1g2RF);

		C1G2SingulationControl c1g2Sing = new C1G2SingulationControl();

		c1g2Sing.setSession(twoBitFieldSessionFromInt(config.getSession()));

		c1g2Sing.setTagPopulation(new UnsignedShort(config.getTagPopulationEstimate()));

		c1g2Sing.setTagTransitTime(new UnsignedInteger(0));
		c1g2Inv.setC1G2SingulationControl(c1g2Sing);

		if (config.getSearchMode() == SearchMode.TagFocus && config.getSession() != 1) {
			throw new OctaneSdkException("SearchMode.TagFocus can only be used when Session = 1");
		}

		if (numEnabledAntennas > 0) {
			index = 0;
			InventoryParameterSpec[] inventoryParameterSpec = new InventoryParameterSpec[1];
			inventoryParameterSpec[0] = new InventoryParameterSpec();
			inventoryParameterSpec[0].setInventoryParameterSpecID(new UnsignedShort(123));
			inventoryParameterSpec[0].setProtocolID(new AirProtocols(1));

			inventoryParameterSpec[0].setAntennaConfigurationList(new ArrayList(numEnabledAntennas));

			for (AntennaConfig antenna : config.getAntennas()) {

				if (antenna.isEnabled()) {
					short txIndex, rxIndex;

					if (antenna.getIsMaxRxSensitivity().booleanValue() || antenna.getRxSensitivityinDbm() == 0.0D) {
						rxIndex = 1;
					} else {
						rxIndex = getRxSensitivityIndex(antenna.getRxSensitivityinDbm());
						if (rxIndex == 0) {
							throw new OctaneSdkException("Invalid Rx Sensitivity setting for antenna port " + antenna

									.getPortNumber());
						}
					}

					if (antenna.getIsMaxTxPower().booleanValue() || antenna.getTxPowerinDbm() == 0.0D) {
						txIndex = (short) this.readerCapabilities.getTxPowers().size();
					} else {
						txIndex = getTxPowerIndex(antenna.getTxPowerinDbm());
						if (txIndex == 0) {
							throw new OctaneSdkException("Invalid Tx Power setting for antenna port" + antenna

									.getPortNumber());
						}
					}

					AntennaConfiguration antennaConfiguration = new AntennaConfiguration();
					antennaConfiguration.setAntennaID(new UnsignedShort(antenna.getPortNumber()));
					antennaConfiguration.addToAirProtocolInventoryCommandSettingsList(
							(AirProtocolInventoryCommandSettings) c1g2Inv);
					RFTransmitter rfTransmitter = new RFTransmitter();
					rfTransmitter.setTransmitPower(new UnsignedShort(txIndex));

					rfTransmitter.setHopTableID(new UnsignedShort(1));

					rfTransmitter.setChannelIndex(new UnsignedShort(1));
					antennaConfiguration.setRFTransmitter(rfTransmitter);

					RFReceiver rfReceiver = new RFReceiver();
					rfReceiver.setReceiverSensitivity(new UnsignedShort(rxIndex));
					antennaConfiguration.setRFReceiver(rfReceiver);

					inventoryParameterSpec[0].addToAntennaConfigurationList(antennaConfiguration);

					index = (short) (index + 1);
				}
			}

			aiSpec.addToInventoryParameterSpecList(inventoryParameterSpec[0]);
		}
		return aiSpec;
	}

	C1G2Filter[] getC1G2Filters(FilterSettings filterSettings) throws OctaneSdkException {
		C1G2Filter[] filters = null;

		if (filterSettings.getMode() == TagFilterMode.UseTagSelectFilters) {
			List<TagSelectFilter> tagSelectFilterList = filterSettings.getTagSelectFilterList();
			int maxNumSelectFiltersPerQuery = this.readerCapabilities.getMaxNumSelectFiltersPerQuery();
			int tagSelectFilterListSize = tagSelectFilterList.size();

			if (tagSelectFilterListSize > maxNumSelectFiltersPerQuery) {
				throw new OctaneSdkException("Error parsing tag select filter list. " +

						String.format("The tag select filter list has %d filters, ",
								new Object[] { Integer.valueOf(tagSelectFilterListSize) })
						+ String.format("which is more than the maximum supported by the reader which is %d",
								new Object[] { Integer.valueOf(maxNumSelectFiltersPerQuery) }));
			}

			filters = new C1G2Filter[tagSelectFilterListSize];

			for (int i = 0; i < tagSelectFilterList.size(); i++) {
				TagSelectFilter tagSelectFilter = tagSelectFilterList.get(i);

				filters[i] = new C1G2Filter();
				filters[i].setT(new C1G2TruncateAction(1));

				C1G2TagInventoryMask c1g2TagInventoryMaskFilter = new C1G2TagInventoryMask();
				c1g2TagInventoryMaskFilter.setMB(twoBitFieldFromInt(tagSelectFilter.getMemoryBank().getValue()));
				UnsignedShort bitPointerFilter = new UnsignedShort(tagSelectFilter.getBitPointer());
				c1g2TagInventoryMaskFilter.setPointer(bitPointerFilter);
				c1g2TagInventoryMaskFilter.setTagMask(new BitArray_HEX(tagSelectFilter.getTagMask()));

				filters[i].setC1G2TagInventoryMask(c1g2TagInventoryMaskFilter);

				if (tagSelectFilter.getBitCount() > 0L) {
					filters[i].getC1G2TagInventoryMask().setTagMask(truncateTagMask(
							filters[i].getC1G2TagInventoryMask().getTagMask(), (int) tagSelectFilter.getBitCount()));
				}

				TagFilterStateUnawareAction matchingAction = tagSelectFilter.getMatchingAction();
				TagFilterStateUnawareAction nonMatchingAction = tagSelectFilter.getNonMatchingAction();

				C1G2TagInventoryStateUnawareFilterAction c1g2TagInventoryStateUnawareFilterAction = new C1G2TagInventoryStateUnawareFilterAction();
				C1G2StateUnawareAction c1g2StateUnawareAction = new C1G2StateUnawareAction();
				c1g2StateUnawareAction.set(TagFilterStateUnawareAction.convertToC1G2StateUnawareAction(
						tagSelectFilter.getMatchingAction(), tagSelectFilter.getNonMatchingAction()));

				c1g2TagInventoryStateUnawareFilterAction.setAction(c1g2StateUnawareAction);
				filters[i].setC1G2TagInventoryStateUnawareFilterAction(c1g2TagInventoryStateUnawareFilterAction);
			}
		} else if (filterSettings.getMode() == TagFilterMode.Filter1AndFilter2
				|| filterSettings.getMode() == TagFilterMode.Filter1OrFilter2) {

			filters = new C1G2Filter[2];
			filters[0] = new C1G2Filter();
			filters[1] = new C1G2Filter();

			C1G2TagInventoryMask c1g2TagInventoryMaskFilter1 = new C1G2TagInventoryMask();
			c1g2TagInventoryMaskFilter1
					.setMB(twoBitFieldFromInt(filterSettings.getTagFilter1().getMemoryBank().getValue()));

			UnsignedShort bitPointerFilter1 = new UnsignedShort(filterSettings.getTagFilter1().getBitPointer());
			c1g2TagInventoryMaskFilter1.setPointer(bitPointerFilter1);

			c1g2TagInventoryMaskFilter1.setTagMask(new BitArray_HEX(filterSettings.getTagFilter1().getTagMask()));

			filters[0].setT(new C1G2TruncateAction(1));

			filters[0].setC1G2TagInventoryMask(c1g2TagInventoryMaskFilter1);

			C1G2TagInventoryMask c1g2TagInventoryMaskFilter2 = new C1G2TagInventoryMask();
			c1g2TagInventoryMaskFilter2
					.setMB(twoBitFieldFromInt(filterSettings.getTagFilter2().getMemoryBank().getValue()));

			UnsignedShort bitPointerFilter2 = new UnsignedShort(filterSettings.getTagFilter2().getBitPointer());
			c1g2TagInventoryMaskFilter2.setPointer(bitPointerFilter2);

			c1g2TagInventoryMaskFilter2.setTagMask(new BitArray_HEX(filterSettings.getTagFilter2().getTagMask()));

			filters[1].setT(new C1G2TruncateAction(1));

			filters[1].setC1G2TagInventoryMask(c1g2TagInventoryMaskFilter2);

			if (filterSettings.getTagFilter1().getBitCount() > 0L) {
				filters[0].getC1G2TagInventoryMask()
						.setTagMask(truncateTagMask(filters[0].getC1G2TagInventoryMask().getTagMask(),
								(int) filterSettings.getTagFilter1().getBitCount()));
			}

			if (filterSettings.getTagFilter2().getBitCount() > 0L) {
				filters[1].getC1G2TagInventoryMask()
						.setTagMask(truncateTagMask(filters[1].getC1G2TagInventoryMask().getTagMask(),
								(int) filterSettings.getTagFilter2().getBitCount()));
			}

			C1G2TagInventoryStateUnawareFilterAction c1g2TagInventoryStateUnawareFilterAction = new C1G2TagInventoryStateUnawareFilterAction();

			if (filterSettings.getTagFilter1().getFilterOp() == TagFilterOp.Match) {
				C1G2StateUnawareAction c1g2tateUnawareAction = new C1G2StateUnawareAction();
				c1g2tateUnawareAction.set(0);

				c1g2TagInventoryStateUnawareFilterAction.setAction(c1g2tateUnawareAction);

				filters[0].setC1G2TagInventoryStateUnawareFilterAction(c1g2TagInventoryStateUnawareFilterAction);
			} else {

				C1G2StateUnawareAction c1g2tateUnawareAction = new C1G2StateUnawareAction();
				c1g2tateUnawareAction.set(4);

				c1g2TagInventoryStateUnawareFilterAction.setAction(c1g2tateUnawareAction);

				filters[0].setC1G2TagInventoryStateUnawareFilterAction(c1g2TagInventoryStateUnawareFilterAction);
			}

			C1G2TagInventoryStateUnawareFilterAction c1g2TagInventoryStateUnawareFilterActionFilter2 = new C1G2TagInventoryStateUnawareFilterAction();

			if (filterSettings.getMode() == TagFilterMode.Filter1AndFilter2) {

				if (filterSettings.getTagFilter2().getFilterOp() == TagFilterOp.Match) {

					C1G2StateUnawareAction c1g2tateUnawareAction = new C1G2StateUnawareAction();
					c1g2tateUnawareAction.set(2);

					c1g2TagInventoryStateUnawareFilterActionFilter2.setAction(c1g2tateUnawareAction);

					filters[1].setC1G2TagInventoryStateUnawareFilterAction(
							c1g2TagInventoryStateUnawareFilterActionFilter2);
				} else {

					C1G2StateUnawareAction c1g2tateUnawareAction = new C1G2StateUnawareAction();
					c1g2tateUnawareAction.set(3);

					c1g2TagInventoryStateUnawareFilterActionFilter2.setAction(c1g2tateUnawareAction);

					filters[1].setC1G2TagInventoryStateUnawareFilterAction(
							c1g2TagInventoryStateUnawareFilterActionFilter2);
				}
			} else if (filterSettings.getMode() == TagFilterMode.Filter1OrFilter2) {

				if (filterSettings.getTagFilter2().getFilterOp() == TagFilterOp.Match) {

					C1G2StateUnawareAction c1g2tateUnawareAction = new C1G2StateUnawareAction();
					c1g2tateUnawareAction.set(1);

					c1g2TagInventoryStateUnawareFilterActionFilter2.setAction(c1g2tateUnawareAction);

					filters[1].setC1G2TagInventoryStateUnawareFilterAction(
							c1g2TagInventoryStateUnawareFilterActionFilter2);
				} else {

					C1G2StateUnawareAction c1g2tateUnawareAction = new C1G2StateUnawareAction();
					c1g2tateUnawareAction.set(2);

					c1g2TagInventoryStateUnawareFilterActionFilter2.setAction(c1g2tateUnawareAction);

					filters[1].setC1G2TagInventoryStateUnawareFilterAction(
							c1g2TagInventoryStateUnawareFilterActionFilter2);
				}
			}
		} else if (filterSettings.getMode() != TagFilterMode.None) {
			TagFilter enabledFilter;
			filters = new C1G2Filter[1];
			filters[0] = new C1G2Filter();
			C1G2TagInventoryMask c1g2TagInventoryMask = new C1G2TagInventoryMask();
			C1G2TagInventoryStateUnawareFilterAction c1g2TagInventoryStateUnawareFilterAction = new C1G2TagInventoryStateUnawareFilterAction();
			filters[0].setC1G2TagInventoryMask(c1g2TagInventoryMask);
			filters[0].setC1G2TagInventoryStateUnawareFilterAction(c1g2TagInventoryStateUnawareFilterAction);

			if (filterSettings.getMode() == TagFilterMode.OnlyFilter1) {
				enabledFilter = filterSettings.getTagFilter1();
			} else {
				enabledFilter = filterSettings.getTagFilter2();
			}

			c1g2TagInventoryMask.setMB(twoBitFieldFromInt(enabledFilter.getMemoryBank().getValue()));

			UnsignedShort bitPointerFilter = new UnsignedShort(enabledFilter.getBitPointer());
			c1g2TagInventoryMask.setPointer(bitPointerFilter);

			BitArray_HEX b = new BitArray_HEX(enabledFilter.getTagMask());
			c1g2TagInventoryMask.setTagMask(b);

			filters[0].setC1G2TagInventoryMask(c1g2TagInventoryMask);

			filters[0].setT(new C1G2TruncateAction(1));

			if (enabledFilter.getBitCount() > 0L) {
				filters[0].getC1G2TagInventoryMask().setTagMask(truncateTagMask(
						filters[0].getC1G2TagInventoryMask().getTagMask(), (int) enabledFilter.getBitCount()));
			}

			if (enabledFilter.getFilterOp() == TagFilterOp.Match) {

				C1G2StateUnawareAction c1g2tateUnawareAction = new C1G2StateUnawareAction();
				c1g2tateUnawareAction.set(0);

				c1g2TagInventoryStateUnawareFilterAction.setAction(c1g2tateUnawareAction);

				filters[0].setC1G2TagInventoryStateUnawareFilterAction(c1g2TagInventoryStateUnawareFilterAction);
			} else {

				C1G2StateUnawareAction c1g2tateUnawareAction = new C1G2StateUnawareAction();
				c1g2tateUnawareAction.set(4);

				c1g2TagInventoryStateUnawareFilterAction.setAction(c1g2tateUnawareAction);

				filters[0].setC1G2TagInventoryStateUnawareFilterAction(c1g2TagInventoryStateUnawareFilterAction);
			}
		}
		return filters;
	}

	TwoBitField twoBitFieldFromInt(int value) {
		TwoBitField tb = new TwoBitField();

		if ((value & 0x1) > 0) {
			tb.set(Integer.valueOf(1));
		} else {
			tb.clear(Integer.valueOf(1));
		}

		if ((value & 0x2) > 0) {
			tb.set(Integer.valueOf(0));
		} else {
			tb.clear(Integer.valueOf(0));
		}

		return tb;
	}

	TwoBitField twoBitFieldSessionFromInt(int session) {
		TwoBitField tb = new TwoBitField();
		Bit[] sessionBits = new Bit[2];
		switch (session) {
		case 1:
			sessionBits[0] = new Bit(0);
			sessionBits[1] = new Bit(1);
			tb = new TwoBitField(sessionBits);

			return tb;
		case 2:
			sessionBits[0] = new Bit(1);
			sessionBits[1] = new Bit(0);
			tb = new TwoBitField(sessionBits);
			return tb;
		case 3:
			sessionBits[0] = new Bit(1);
			sessionBits[1] = new Bit(1);
			tb = new TwoBitField(sessionBits);
			return tb;
		}
		sessionBits[0] = new Bit(0);
		sessionBits[1] = new Bit(0);
		tb = new TwoBitField(sessionBits);
		return tb;
	}

	BitArray_HEX truncateTagMask(BitArray_HEX mask, int len) throws OctaneSdkException {
		BitArray_HEX newMask = mask;

		if (len > mask.size()) {
			throw new OctaneSdkException(
					"Error setting the tag mask. The value specified for BitCount is greater than the data provided.");
		}

		if (mask.size() % 8 != 0) {
			throw new OctaneSdkException(
					"Error setting the tag mask. The tag mask bit length must be divisible by 8. From the LLRP Spec: Integer numbers SHALL be encoded in network byte order with the most significant byte of the integer being sent first (big-Endian). Bit arrays are aligned to the most significant bit. Bit arrays are padded to an octet boundary. Pad bits SHALL be ignored by the Reader and Client.");
		}

		if (len < mask.size()) {

			newMask = new BitArray_HEX(len);

			for (int i = 0; i < len; i++) {
				if (mask.get(i).toBoolean()) {
					newMask.set(i);
				}
			}
		}
		return newMask;
	}

	short getTxPowerIndex(double dBm) {
		for (TxPowerTableEntry entry : this.readerCapabilities.getTxPowers()) {
			if (dBm == entry.Dbm) {
				return entry.Index.toShort();
			}
		}
		return 0;
	}

	short getRxSensitivityIndex(double dBm) {
		for (RxSensitivityTableEntry entry : this.readerCapabilities.getRxSensitivities()) {
			if (dBm == entry.Dbm) {
				return entry.Index.toShort();
			}
		}
		return 0;
	}

	void resetToFactoryDefaults() throws OctaneSdkException {
		LLRPMessage rsp;
		ERROR_MESSAGE msgErr = null;
		SET_READER_CONFIG msg = new SET_READER_CONFIG();
		msg.setMessageID(getUniqueMessageID());
		msg.setResetToFactoryDefault(new Bit(true));

		String msgType = "Reset to factory defaults";

		try {
			rsp = this.readerConnection.transact((LLRPMessage) msg, this.messageTimeout);
		} catch (TimeoutException timeoutEx) {
			throw new OctaneSdkException("OctaneSdk timeout exception: " + timeoutEx.getMessage());
		}

		checkForNullReply(msgType, rsp, msgErr);

		StatusCode status = ((SET_READER_CONFIG_RESPONSE) rsp).getLLRPStatus().getStatusCode();
		if (!status.equals(new StatusCode("M_Success"))) {
			throw new OctaneSdkException(msgType + " failures");
		}
	}

	void deleteRoSpecs() throws OctaneSdkException {
		LLRPMessage rsp;
		ERROR_MESSAGE msgErr = null;
		DELETE_ROSPEC msg = new DELETE_ROSPEC();
		msg.setMessageID(getUniqueMessageID());
		msg.setROSpecID(new UnsignedInteger(0));

		String msgType = "DELETE_ROSPEC";

		try {
			rsp = this.readerConnection.transact((LLRPMessage) msg, this.messageTimeout);
		} catch (TimeoutException timeoutEx) {
			throw new OctaneSdkException("OctaneSdk timeout exception: " + timeoutEx.getMessage());
		}

		checkForNullReply(msgType, rsp, msgErr);
	}

	void deleteAccessSpecs() throws OctaneSdkException {
		LLRPMessage rsp;
		ERROR_MESSAGE msgErr = null;
		DELETE_ACCESSSPEC msg = new DELETE_ACCESSSPEC();
		msg.setMessageID(getUniqueMessageID());
		msg.setAccessSpecID(new UnsignedInteger(0));

		String msgType = "DELETE_ACCESSSPEC";

		try {
			rsp = this.readerConnection.transact((LLRPMessage) msg, this.messageTimeout);
		} catch (TimeoutException timeoutEx) {
			throw new OctaneSdkException("OctaneSdk timeout exception: " + timeoutEx.getMessage());
		}

		checkForNullReply(msgType, rsp, msgErr);
	}

	void setReaderConfig(SET_READER_CONFIG msg) throws OctaneSdkException {
		LLRPMessage rsp = null;
		String msgType = "SET_READER_CONFIG";

		try {
			rsp = this.readerConnection.transact((LLRPMessage) msg, this.messageTimeout);
		} catch (TimeoutException e) {
			throwTimeoutException(msgType);
		}

		ERROR_MESSAGE msgErr = null;
		checkForNullReply(msgType, rsp, msgErr);

		StatusCode status = ((SET_READER_CONFIG_RESPONSE) rsp).getLLRPStatus().getStatusCode();
		if (!status.equals(new StatusCode("M_Success"))) {
			throw new OctaneSdkException("SET_READER_CONFIG failures");
		}
	}

	void addRoSpec(ADD_ROSPEC addRoSpec) throws OctaneSdkException {
		LLRPMessage rsp = null;
		String msgType = "ADD_ROSPEC";

		try {
			System.err.println(addRoSpec.toXMLString());
		} catch (InvalidLLRPMessageException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		try {
			rsp = this.readerConnection.transact((LLRPMessage) addRoSpec, this.messageTimeout);
		} catch (TimeoutException e) {
			throwTimeoutException(msgType);
		}

		ERROR_MESSAGE msgErr = null;
		checkForNullReply(msgType, rsp, msgErr);

		StatusCode status = ((ADD_ROSPEC_RESPONSE) rsp).getLLRPStatus().getStatusCode();
		if (!status.equals(new StatusCode("M_Success"))) {
			try {
				String llrMessage = rsp.toXMLString();
				throw new OctaneSdkException("OctaneSdk exception: " + llrMessage);
			} catch (InvalidLLRPMessageException invalidLLRPMessageEx) {
				throw new OctaneSdkException("OctaneSdk exception: " + invalidLLRPMessageEx.getMessage());
			}
		}
	}

	void addRoSpec(ReaderConfig config) throws OctaneSdkException {
		addRoSpec(buildAddROSpecMessage(config));
	}

	void enableRoSpec() throws OctaneSdkException {
		ENABLE_ROSPEC msg = new ENABLE_ROSPEC();
		msg.setROSpecID(new UnsignedInteger(14150));
		msg.setMessageID(getUniqueMessageID());
		ERROR_MESSAGE msgErr = null;

		String msgType = "ENABLE_ROSPEC";
		LLRPMessage rsp = null;
		try {
			rsp = this.readerConnection.transact((LLRPMessage) msg, this.messageTimeout);
		} catch (TimeoutException e) {
			throwTimeoutException(msgType);
		}

		checkForNullReply(msgType, rsp, msgErr);

		StatusCode status = ((ENABLE_ROSPEC_RESPONSE) rsp).getLLRPStatus().getStatusCode();
		if (!status.equals(new StatusCode("M_Success"))) {
			try {
				String llrMessage = rsp.toXMLString();
				throw new OctaneSdkException("OctaneSdk exception: " + llrMessage);
			} catch (InvalidLLRPMessageException invalidLLRPMessageEx) {
				throw new OctaneSdkException("OctaneSdk exception: " + invalidLLRPMessageEx.getMessage());
			}
		}
	}

	void disableRoSpec() throws OctaneSdkException {
		DISABLE_ROSPEC msg = new DISABLE_ROSPEC();
		ERROR_MESSAGE msgErr = null;
		msg.setROSpecID(new UnsignedInteger(14150));
		msg.setMessageID(getUniqueMessageID());

		String msgType = "DISABLE_ROSPEC";
		LLRPMessage rsp = null;
		try {
			rsp = this.readerConnection.transact((LLRPMessage) msg, this.messageTimeout);
		} catch (TimeoutException e) {
			throwTimeoutException(msgType);
		}

		checkForNullReply(msgType, rsp, msgErr);
	}

	void startRoSpec() throws OctaneSdkException {
		START_ROSPEC msg = new START_ROSPEC();
		UnsignedInteger roSpecId = new UnsignedInteger(14150);
		msg.setMessageID(getUniqueMessageID());
		msg.setROSpecID(roSpecId);
		ERROR_MESSAGE msgErr = null;

		LLRPMessage rsp = null;
		try {
			rsp = this.readerConnection.transact((LLRPMessage) msg, this.messageTimeout);
		} catch (TimeoutException timeoutEx) {
			throw new OctaneSdkException("OctaneSdk timeout exception: " + timeoutEx.getMessage());
		}

		String msgType = "START_ROSPEC";

		checkForNullReply(msgType, rsp, msgErr);

		StatusCode status = ((START_ROSPEC_RESPONSE) rsp).getLLRPStatus().getStatusCode();
		if (!status.equals(new StatusCode("M_Success"))) {
			try {
				String llrMessage = rsp.toXMLString();
				throw new OctaneSdkException("OctaneSdk exception: " + llrMessage);
			} catch (InvalidLLRPMessageException invalidLLRPMessageEx) {
				throw new OctaneSdkException("OctaneSdk exception: " + invalidLLRPMessageEx.getMessage());
			}
		}
	}

	void stopRoSpec() throws OctaneSdkException {
		LLRPMessage rsp;
		STOP_ROSPEC msg = new STOP_ROSPEC();
		ERROR_MESSAGE msgErr = null;
		msg.setMessageID(getUniqueMessageID());

		UnsignedInteger roSpecId = new UnsignedInteger(14150);
		msg.setROSpecID(roSpecId);

		try {
			rsp = this.readerConnection.transact((LLRPMessage) msg, this.messageTimeout);
		} catch (TimeoutException timeoutEx) {
			throw new OctaneSdkException("OctaneSdk timeout exception: " + timeoutEx.getMessage());
		}

		String msgType = "STOP_ROSPEC";

		checkForNullReply(msgType, rsp, msgErr);

		StatusCode status = ((STOP_ROSPEC_RESPONSE) rsp).getLLRPStatus().getStatusCode();
		if (!status.equals(new StatusCode("M_Success"))) {
			try {
				String llrMessage = rsp.toXMLString();
				throw new OctaneSdkException("OctaneSdk exception: " + llrMessage);
			} catch (InvalidLLRPMessageException invalidLLRPMessageEx) {
				throw new OctaneSdkException("OctaneSdk exception: " + invalidLLRPMessageEx.getMessage());
			}
		}
	}

	void checkForNullReply(String msgType, LLRPMessage rsp, ERROR_MESSAGE msgErr) throws OctaneSdkException {
		if (rsp == null) {
			if (msgErr == null) {

				throwTimeoutException(msgType);
			} else {

				throwParsingException(msgType, msgErr);
			}
		}
	}

	void throwTimeoutException(String msgType) throws OctaneSdkException {
		String msg = "A timeout occurred while sending the message : " + msgType;
		throw new OctaneSdkException(msg);
	}

	void throwParsingException(String msgType, ERROR_MESSAGE msgErr) throws OctaneSdkException {
		String msg = "A error occurred while parsing the message reply : " + msgType;
		msg = msg + " : " + msgErr.getLLRPStatus().getStatusCode();
		msg = msg + " : " + msgErr.getLLRPStatus().getErrorDescription().toString();
		throw new OctaneSdkException(msg);
	}

//	protected static class MessageHandler extends Thread {
//		final BlockingQueue<LLRPMessage> messages = new LinkedBlockingQueue<>();
//
//		LLRPDriver reader;
//
//		public MessageHandler(LLRPDriver reader) {
//			setName("AsyncMessageHandler");
//			setDaemon(true);
//			this.reader = reader;
//		}
//
//		public void run() {
//			while (!Thread.currentThread().isInterrupted()) {
//				try {
//					LLRPMessage m = this.messages.take();
//					this.reader.doMessageReceived(m);
//				} catch (InterruptedException ex) {
//					Thread.currentThread().interrupt();
//				} catch (Exception ex) {
//					Thread.UncaughtExceptionHandler h = Thread.getDefaultUncaughtExceptionHandler();
//					if (h != null) {
//						h.uncaughtException(this, ex);
//					}
//				}
//			}
//		}
//
//		public void add(LLRPMessage l) {
//			this.messages.add(l);
//		}
//	}

//	protected static class KeepAliveHandler extends Thread {
//		final BlockingQueue<LLRPMessage> keepalives = new LinkedBlockingQueue<>();
//
//		LLRPDriver reader;
//
//		public KeepAliveHandler(LLRPDriver reader) {
//			setName("AsyncKeepAliveHandler");
//			setDaemon(true);
//
//			setPriority(getPriority() + 1);
//			this.reader = reader;
//		}
//
//		public void run() {
//			while (!Thread.currentThread().isInterrupted()) {
//				try {
//					LLRPMessage m = this.keepalives.take();
//					this.reader.doMessageReceived(m);
//				} catch (InterruptedException ex) {
//					Thread.currentThread().interrupt();
//				} catch (Exception ex) {
//					Thread.UncaughtExceptionHandler h = Thread.getDefaultUncaughtExceptionHandler();
//					if (h != null) {
//						h.uncaughtException(this, ex);
//					}
//				}
//			}
//		}
//
//		public void add(LLRPMessage l) {
//			this.keepalives.add(l);
//		}
//	}

}
