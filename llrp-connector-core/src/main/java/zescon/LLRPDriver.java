package zescon;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeoutException;
import java.util.logging.Logger;

import net.enilink.llrp4j.LlrpContext;
import net.enilink.llrp4j.Module;
import net.enilink.llrp4j.net.LlrpClient;
import net.enilink.llrp4j.net.LlrpEndpoint;
import net.enilink.llrp4j.types.LlrpMessage;

import org.llrp.enumerations.AISpecStopTriggerType;
import org.llrp.enumerations.AirProtocols;
import org.llrp.enumerations.C1G2StateUnawareAction;
import org.llrp.enumerations.C1G2TruncateAction;
import org.llrp.enumerations.GPIPortState;
import org.llrp.enumerations.GetReaderCapabilitiesRequestedData;
import org.llrp.enumerations.KeepaliveTriggerType;
import org.llrp.enumerations.NotificationEventType;
import org.llrp.enumerations.ROReportTriggerType;
import org.llrp.enumerations.ROSpecStartTriggerType;
import org.llrp.enumerations.ROSpecState;
import org.llrp.enumerations.ROSpecStopTriggerType;
import org.llrp.enumerations.StatusCode;
import org.llrp.messages.ADD_ROSPEC;
import org.llrp.messages.ADD_ROSPEC_RESPONSE;
import org.llrp.messages.DELETE_ACCESSSPEC;
import org.llrp.messages.DELETE_ROSPEC;
import org.llrp.messages.DISABLE_ROSPEC;
import org.llrp.messages.ENABLE_ROSPEC;
import org.llrp.messages.ENABLE_ROSPEC_RESPONSE;
import org.llrp.messages.GET_READER_CAPABILITIES;
import org.llrp.messages.GET_READER_CAPABILITIES_RESPONSE;
import org.llrp.messages.KEEPALIVE;
import org.llrp.messages.KEEPALIVE_ACK;
import org.llrp.messages.READER_EVENT_NOTIFICATION;
import org.llrp.messages.RO_ACCESS_REPORT;
import org.llrp.messages.SET_READER_CONFIG;
import org.llrp.messages.SET_READER_CONFIG_RESPONSE;
import org.llrp.messages.START_ROSPEC;
import org.llrp.messages.START_ROSPEC_RESPONSE;
import org.llrp.messages.STOP_ROSPEC;
import org.llrp.messages.STOP_ROSPEC_RESPONSE;
import org.llrp.parameters.AISpec;
import org.llrp.parameters.AISpecStopTrigger;
import org.llrp.parameters.AntennaConfiguration;
import org.llrp.parameters.C1G2EPCMemorySelector;
import org.llrp.parameters.C1G2Filter;
import org.llrp.parameters.C1G2InventoryCommand;
import org.llrp.parameters.C1G2RFControl;
import org.llrp.parameters.C1G2SingulationControl;
import org.llrp.parameters.C1G2TagInventoryMask;
import org.llrp.parameters.C1G2TagInventoryStateUnawareFilterAction;
import org.llrp.parameters.C1G2_CRC;
import org.llrp.parameters.C1G2_PC;
import org.llrp.parameters.EPCData;
import org.llrp.parameters.EPC_96;
import org.llrp.parameters.EventNotificationState;
import org.llrp.parameters.EventsAndReports;
import org.llrp.parameters.GPIPortCurrentState;
import org.llrp.parameters.GPOWriteData;
import org.llrp.parameters.GeneralDeviceCapabilities;
import org.llrp.parameters.InventoryParameterSpec;
import org.llrp.parameters.KeepaliveSpec;
import org.llrp.parameters.RFReceiver;
import org.llrp.parameters.RFTransmitter;
import org.llrp.parameters.ROBoundarySpec;
import org.llrp.parameters.ROReportSpec;
import org.llrp.parameters.ROSpec;
import org.llrp.parameters.ROSpecStartTrigger;
import org.llrp.parameters.ROSpecStopTrigger;
import org.llrp.parameters.ReaderEventNotificationSpec;
import org.llrp.parameters.TagReportContentSelector;
import org.llrp.parameters.TagReportData;
import org.llrp.modules.LlrpModule;

import zescon.ManufacturerDetector.Manufacturer;
import zescon.exception.OctaneSdkException;
import zescon.features.ReaderCapabilities;
import zescon.features.RxSensitivityTableEntry;
import zescon.features.TxPowerTableEntry;
import zescon.handlers.KeepAliveHandler;
import zescon.handlers.MessageHandler;
import zescon.inventory.Tag;
import zescon.inventory.TagReport;
import zescon.listener.KeepaliveEvent;
import zescon.listener.KeepaliveListener;
import zescon.listener.KeepaliveTimeoutListener;
import zescon.listener.TagReportListener;
import zescon.listener.TagReportListenerImplementation;
import zescon.settings.SearchMode;
import zescon.settings.antenna.AntennaConfig;
import zescon.settings.antenna.AntennaConfigGroup;
import zescon.settings.filter.FilterSettings;
import zescon.settings.filter.TagFilter;
import zescon.settings.filter.TagFilterMode;
import zescon.settings.filter.TagFilterOp;
import zescon.settings.filter.TagFilterStateUnawareAction;
import zescon.settings.filter.TagSelectFilter;
import zescon.settings.gpio.GpiConfig;
import zescon.settings.gpio.GpoConfig;
import zescon.settings.report.ReportConfig;
import zescon.settings.report.ReportMode;
import zescon.settings.tag.TagData;

/**
 * LLRP reader driver migrated from ltkjava to llrp4j.
 * <p>
 * Uses {@link LlrpClient} (NIO-based) instead of the old MINA-based LLRPConnector.
 * Messages and parameters come from the llrp4j generated classes (org.llrp.*).
 * </p>
 */
public class LLRPDriver implements KeepaliveTimeoutListener {

	static final int RO_SPEC_ID = 14150;
	static final int RO_SPEC_INDEX = 0;
	static final int DEFAULT_TIMEOUT_MS = 5000;
	static final int DEFAULT_LLRP_PORT_UNSECURED = 5084;
	static final int DEFAULT_LLRP_PORT_ENCRYPTED = 5085;
	static final int ACCESS_PASSWORD_LENGTH_BITS = 32;
	private final ConcurrentHashMap<Integer, TagData> outstandingAuthenticateRequests = new ConcurrentHashMap<>();

	private final Logger logger = Logger.getLogger("LLRPDriver");

	private MessageHandler messageHandler;
	private KeepAliveHandler keepAliveHandler;

	/** llrp4j context -- holds modules and codec registry */
	private LlrpContext llrpContext;
	/** Detected reader manufacturer */
	private Manufacturer manufacturer;
	/** Vendor-specific module (may be empty for GENERIC) */
	private Module vendorModule;

	int messageID;
	/** llrp4j NIO client -- replaces old LLRPConnector / LLRPConnection */
	LlrpClient readerClient;
	int messageTimeout;
	int connectTimeout;
	TagReportListener tagReportListener;
	KeepaliveListener keepaliveListener;
	KeepaliveTimer keepAliveTimer;
	String name;
	String address;
	int port;
	ReaderCapabilities readerCapabilities = null;

	// -----------------------------------------------------------------------
	// Main (for quick testing)
	// -----------------------------------------------------------------------

	public static void main(String[] args) throws InterruptedException, OctaneSdkException {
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

	// -----------------------------------------------------------------------
	// Constructor
	// -----------------------------------------------------------------------

	public LLRPDriver(String address, int port, int connTimeout, String name) throws OctaneSdkException {
		this.messageID = 0;
		this.name = name;
		this.keepAliveTimer = null;
		this.messageHandler = null;
		this.keepAliveHandler = null;
		this.connectTimeout = connTimeout;

		// Initialize llrp4j context with the standard LLRP module
		this.llrpContext = LlrpContext.create(new LlrpModule());

		this.connectToReader(address, port);

		// Get reader capabilities and detect manufacturer
		retrieveReaderCapabilities();

		// Detect manufacturer and load vendor module
		detectAndLoadVendorModule();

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

	// -----------------------------------------------------------------------
	// Manufacturer detection & vendor module loading
	// -----------------------------------------------------------------------

	/**
	 * Detects the reader manufacturer from previously retrieved capabilities
	 * and loads the corresponding llrp4j vendor module into the context.
	 */
	private void detectAndLoadVendorModule() {
		if (this.readerCapabilities != null) {
			// TODO: verify how to get deviceManufacturerName from ReaderCapabilities in the migrated code
			int vendorId = this.readerCapabilities.getDeviceManufacturerName();
			this.manufacturer = ManufacturerDetector.detect(vendorId);
			this.vendorModule = ManufacturerDetector.loadVendorModule(this.manufacturer);

			// Re-create context with vendor module if one was loaded
			if (this.vendorModule != null) {
				this.llrpContext = LlrpContext.create(new LlrpModule(), this.vendorModule);
				logger.info("LlrpContext re-initialized with vendor module for " + manufacturer.getDisplayName());
			}
		} else {
			this.manufacturer = Manufacturer.GENERIC;
			this.vendorModule = new Module();
		}
	}

	// -----------------------------------------------------------------------
	// Configuration
	// -----------------------------------------------------------------------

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

		// Set the Transmit Power and Receive Sensitivity to the maximum.
		antennas.getAntenna((short) 1).setIsMaxRxSensitivity(false);
		antennas.getAntenna((short) 1).setIsMaxTxPower(false);
		antennas.getAntenna((short) 1).setTxPowerinDbm(15.5);
	}

	// -----------------------------------------------------------------------
	// Apply / Start / Stop
	// -----------------------------------------------------------------------

	private void apply(SET_READER_CONFIG srcm, ADD_ROSPEC arm, boolean resetToFactorySettings)
			throws OctaneSdkException {
		if (this.readerClient != null) {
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
		if (this.readerClient != null) {
			enableRoSpec();
			startRoSpec();
		} else {
			throw new OctaneSdkException("You must connect to the reader before starting it.");
		}
	}

	public void stop() throws OctaneSdkException {
		if (this.readerClient != null) {
			disableRoSpec();
		}
	}

	// -----------------------------------------------------------------------
	// Connection
	// -----------------------------------------------------------------------

	private void connectToReader(String address, int port) throws OctaneSdkException {
		boolean useTLS = false;
		this.connect(address, port, useTLS);
	}

	public void connect(String address, int port, boolean useTLS) throws OctaneSdkException {
		if (this.readerClient == null) {
			try {
				// TODO: LlrpClient.create() signature may vary -- verify against llrp4j API
				this.readerClient = LlrpClient.create(this.llrpContext, address, port, this.connectTimeout);

				// Set up the endpoint to dispatch incoming messages
				this.readerClient.endpoint(new LlrpEndpoint() {
					@Override
					public void messageReceived(LlrpMessage message) {
						LLRPDriver.this.onMessageReceived(message);
					}

					@Override
					public void errorOccurred(String error) {
						logger.severe("LLRP error: " + error);
					}
				});
			} catch (Exception ex) {
				this.readerClient = null;
				throw new OctaneSdkException(
						"Error connecting to the reader (" + address + ") : " + ex.getMessage());
			}
		}

		this.address = address;
		this.port = port;
		this.logger.info("Connected");
	}

	public void disconnect() {
		if (this.readerClient != null) {
			this.keepAliveTimer.stop();
			try {
				this.readerClient.close();
			} catch (Exception e) {
				logger.warning("Error closing LLRP client: " + e.getMessage());
			}
			this.readerClient = null;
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

	// -----------------------------------------------------------------------
	// Keepalive / Message handler lifecycle
	// -----------------------------------------------------------------------

	public void onKeepaliveTimeout() {
		// Placeholder -- can be overridden or extended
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

	// -----------------------------------------------------------------------
	// Message receiving (endpoint callback -> handler dispatch)
	// -----------------------------------------------------------------------

	/**
	 * Called by the LlrpEndpoint callback. Routes keepalives to the keepalive
	 * handler and everything else to the general message handler.
	 */
	private void onMessageReceived(LlrpMessage message) {
		// TODO: verify how to check message type in llrp4j -- may need instanceof or a type field
		if (message instanceof KEEPALIVE) {
			if (this.keepAliveHandler != null) {
				this.keepAliveHandler.add(message);
			}
		} else if (this.messageHandler != null) {
			this.messageHandler.add(message);
		}
	}

	/**
	 * Processes a message taken from the handler queues.
	 * Called by MessageHandler and KeepAliveHandler threads.
	 */
	public void doMessageReceived(LlrpMessage message) {
		if (message instanceof RO_ACCESS_REPORT) {
			RO_ACCESS_REPORT report = (RO_ACCESS_REPORT) message;
			try {
				onTagReportAvailableInternal(report);
			} catch (OctaneSdkException e) {
				this.logger
						.severe("LLRPDriver doMessageReceived RO_ACCESS_REPORT -- error occurred: " + e.getMessage());
				e.printStackTrace();
			}
		} else if (message instanceof READER_EVENT_NOTIFICATION) {
			READER_EVENT_NOTIFICATION readerEventNotification = (READER_EVENT_NOTIFICATION) message;
			try {
				onReaderEventInternal(readerEventNotification);
			} catch (Exception e) {
				this.logger.severe(
						"LLRPDriver doMessageReceived READER_EVENT_NOTIFICATION -- error occurred: " + e.getMessage());
				e.printStackTrace();
			}
		} else if (message instanceof KEEPALIVE) {
			KEEPALIVE keepalive = (KEEPALIVE) message;
			onKeepaliveMessage(keepalive);
		}
	}

	// -----------------------------------------------------------------------
	// Keepalive message handling
	// -----------------------------------------------------------------------

	void onKeepaliveMessage(KEEPALIVE msg) {
		this.keepAliveTimer.stop();
		this.keepAliveTimer.start();

		KEEPALIVE_ACK ack = new KEEPALIVE_ACK();
		// TODO: verify how to set messageID in llrp4j -- may be a field or setter
		ack.messageID = msg.messageID;
		this.readerClient.send(ack);

		if (this.keepaliveListener != null) {
			this.keepaliveListener.onKeepalive(this, new KeepaliveEvent());
		}
	}

	// -----------------------------------------------------------------------
	// Reader capabilities
	// -----------------------------------------------------------------------

	public ReaderCapabilities retrieveReaderCapabilities() throws OctaneSdkException {
		final GET_READER_CAPABILITIES_RESPONSE rsp = getReaderCapabilitiesFromDevice();
		final ReaderCapabilities capabilities = new ReaderCapabilities(rsp);
		this.readerCapabilities = new ReaderCapabilities(capabilities);
		return capabilities;
	}

	GET_READER_CAPABILITIES_RESPONSE getReaderCapabilitiesFromDevice() throws OctaneSdkException {
		GET_READER_CAPABILITIES get = new GET_READER_CAPABILITIES();
		// TODO: verify field name for requestedData in llrp4j generated class
		get.requestedData = GetReaderCapabilitiesRequestedData.All; // 0 = All
		get.messageID = getUniqueMessageID();

		try {
			LlrpMessage response = this.readerClient.transact(get, this.messageTimeout);

			GET_READER_CAPABILITIES_RESPONSE gresp = (GET_READER_CAPABILITIES_RESPONSE) response;
			// TODO: verify how to access LLRPStatus and StatusCode in llrp4j
			StatusCode status = gresp.llrpStatus.statusCode;
			if (status == StatusCode.M_Success) {
				GeneralDeviceCapabilities dev_cap = gresp.generalDeviceCapabilities;
				if (dev_cap != null) {
					this.logger.info("Manufacturer: " + dev_cap.deviceManufacturerName);
				}
			} else {
				throw new OctaneSdkException("GetCapabilities exception. [status]=[" + status + "]");
			}
			return gresp;
		} catch (OctaneSdkException ex) {
			throw ex;
		} catch (Exception ex) {
			throw new OctaneSdkException("GetCapabilities exception: " + ex.getMessage());
		}
	}

	// -----------------------------------------------------------------------
	// Default config
	// -----------------------------------------------------------------------

	private ReaderConfig getDefaultConfig(long numberOfAntennas, int numberOfGpis, int numberOfGpos,
			String firmwareVersion) {
		ReaderConfig config = new ReaderConfig(numberOfAntennas, numberOfGpis, numberOfGpos, firmwareVersion);
		return config;
	}

	// -----------------------------------------------------------------------
	// Getters / Setters
	// -----------------------------------------------------------------------

	int getUniqueMessageID() {
		return this.messageID++;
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

	public Manufacturer getManufacturer() {
		return this.manufacturer;
	}

	public LlrpContext getLlrpContext() {
		return this.llrpContext;
	}

	// -----------------------------------------------------------------------
	// Tag report handling
	// -----------------------------------------------------------------------

	private void onTagReportAvailableInternal(RO_ACCESS_REPORT msg) throws OctaneSdkException {
		// TODO: verify the field/method name for tagReportDataList in llrp4j
		if (msg.tagReportData != null && msg.tagReportData.size() > 0) {
			TagReport invReport = new TagReport();

			List<TagReportData> tdlist = msg.tagReportData;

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

		// TODO: verify how EPC parameter is accessed in llrp4j TagReportData
		// In llrp4j, the EPC may be a direct field or accessed differently
		Object epcParameter = tr.epcParameter; // TODO: verify field name

		if (epcParameter != null) {
			if (epcParameter instanceof EPC_96) {
				EPC_96 epc96 = (EPC_96) epcParameter;
				// TODO: verify field access -- llrp4j uses plain fields
				tag.setEpc(TagData.fromHexString(epc96.epc));
			} else if (epcParameter instanceof EPCData) {
				EPCData epcData = (EPCData) epcParameter;
				tag.setEpc(TagData.fromHexString(epcData.epc));
			}

			// TODO: verify field names for antenna, channel, timestamps in llrp4j TagReportData
			if (tr.antennaID != null) {
				tag.setAntennaPortNumber((short) tr.antennaID.antennaID);
				tag.setAntennaPortNumberPresent(true);
			}

			if (tr.channelIndex != null) {
				tag.setChannelInMhz(((Double) this.readerCapabilities.getTxFrequencies()
						.get(tr.channelIndex.channelIndex - 1)).doubleValue());
				tag.setChannelInMhzPresent(true);
			}

			if (tr.firstSeenTimestampUTC != null) {
				tag.setFirstSeenTime(tr.firstSeenTimestampUTC.microseconds);
				tag.setFirstSeenTimePresent(true);
			} else {
				tag.setFirstSeenTime(System.currentTimeMillis());
				tag.setFirstSeenTimePresent(true);
			}

			if (tr.lastSeenTimestampUTC != null) {
				tag.setLastSeenTime(tr.lastSeenTimestampUTC.microseconds);
				tag.setLastSeenTimePresent(true);
			} else {
				tag.setLastSeenTime(System.currentTimeMillis());
				tag.setLastSeenTimePresent(true);
			}

			if (tr.tagSeenCount != null) {
				tag.setTagSeenCount((short) tr.tagSeenCount.tagCount);
				tag.setSeenCountPresent(true);
			}

			// TODO: verify how airProtocolTagDataList is accessed in llrp4j
			if (tr.airProtocolTagData != null) {
				for (Object airProtocolTagData : tr.airProtocolTagData) {
					if (airProtocolTagData instanceof C1G2_CRC) {
						C1G2_CRC crc = (C1G2_CRC) airProtocolTagData;
						tag.setCrc((short) crc.crc);
						tag.setCrcPresent(true);
						continue;
					}
					if (airProtocolTagData instanceof C1G2_PC) {
						C1G2_PC pc = (C1G2_PC) airProtocolTagData;
						tag.setPcBits((short) pc.pcBits);
						tag.setPcBitsPresent(true);
					}
				}
			}
			return tag;
		}
		return null;
	}

	// -----------------------------------------------------------------------
	// Reader event handling
	// -----------------------------------------------------------------------

	void onReaderEventInternal(READER_EVENT_NOTIFICATION readerEvent) {
		// TODO: verify how to get a name/type string from the llrp4j message
		System.err.println("READER_EVENT_NOTIFICATION received");
	}

	// -----------------------------------------------------------------------
	// Build SET_READER_CONFIG message
	// -----------------------------------------------------------------------

	private SET_READER_CONFIG buildSetReaderConfigMessageLLRP(ReaderConfig config) {

		final SET_READER_CONFIG msg = new SET_READER_CONFIG();
		msg.messageID = getUniqueMessageID();
		msg.resetToFactoryDefault = false;

		ROReportSpec roReportSpec = new ROReportSpec();
		TagReportContentSelector tagReportContentSelector = new TagReportContentSelector();
		tagReportContentSelector.enableAccessSpecID = true;
		tagReportContentSelector.enableAntennaID = false;
		tagReportContentSelector.enableChannelIndex = false;
		tagReportContentSelector.enableFirstSeenTimestamp = false;
		tagReportContentSelector.enableInventoryParameterSpecID = false;
		tagReportContentSelector.enableLastSeenTimestamp = false;
		tagReportContentSelector.enablePeakRSSI = false;
		tagReportContentSelector.enableROSpecID = false;
		tagReportContentSelector.enableSpecIndex = false;
		tagReportContentSelector.enableTagSeenCount = false;
		roReportSpec.tagReportContentSelector = tagReportContentSelector;
		// TODO: verify enum value access -- ROReportTriggerType(2) = Upon_N_Tags_Or_End_Of_ROSpec
		roReportSpec.roReportTrigger = ROReportTriggerType.Upon_N_Tags_Or_End_Of_ROSpec; // TODO: verify enum name
		roReportSpec.n = 1;
		msg.roReportSpec = roReportSpec;

		addAntennaConfiguration(msg, config);

		if (config.getKeepalives().getEnabled().booleanValue()) {
			KeepaliveSpec kaSpec = new KeepaliveSpec();
			kaSpec.keepaliveTriggerType = KeepaliveTriggerType.Periodic; // TODO: verify enum value (was 1)
			kaSpec.periodicTriggerValue = config.getKeepalives().getPeriodInMs();
			msg.keepaliveSpec = kaSpec;
		}
		// TODO: verify how to set an empty list for GPIPortCurrentState in llrp4j
		msg.gpiPortCurrentState = new ArrayList<>();

		final ReaderEventNotificationSpec readerEventNotificationSpec = new ReaderEventNotificationSpec();
		// TODO: verify how to build EventNotificationState list in llrp4j
		List<EventNotificationState> eventStates = new ArrayList<>();

		final EventNotificationState e1 = new EventNotificationState();
		e1.eventType = NotificationEventType.Upon_Hopping_To_Next_Channel; // TODO: verify (was 1)
		e1.notificationState = true;
		eventStates.add(e1);

		final EventNotificationState e2 = new EventNotificationState();
		e2.eventType = NotificationEventType.ROSpec_Event; // TODO: verify (was 8)
		e2.notificationState = true;
		eventStates.add(e2);

		final EventNotificationState e3 = new EventNotificationState();
		e3.eventType = NotificationEventType.Report_Buffer_Fill_Warning; // TODO: verify (was 3)
		e3.notificationState = true;
		eventStates.add(e3);

		final EventNotificationState e4 = new EventNotificationState();
		e4.eventType = NotificationEventType.GPI_Event; // TODO: verify (was 2)
		e4.notificationState = true;
		eventStates.add(e4);

		final EventNotificationState e5 = new EventNotificationState();
		e5.eventType = NotificationEventType.Reader_Exception_Event; // TODO: verify (was 4)
		e5.notificationState = true;
		eventStates.add(e5);

		readerEventNotificationSpec.eventNotificationState = eventStates; // TODO: verify field name
		msg.readerEventNotificationSpec = readerEventNotificationSpec;

		for (GpoConfig gpo : config.getGpos()) {
			final GPOWriteData gpo_llrp = new GPOWriteData();
			gpo_llrp.gpoPortNumber = gpo.getPortNumber();
			gpo_llrp.gpoData = false;
			// TODO: verify how to add to list -- may need msg.gpoWriteData.add(gpo_llrp)
			if (msg.gpoWriteData == null) {
				msg.gpoWriteData = new ArrayList<>();
			}
			msg.gpoWriteData.add(gpo_llrp);
		}

		for (GpiConfig gpi : config.getGpis()) {
			final GPIPortCurrentState gpiPortCurrentStateParam = new GPIPortCurrentState();
			gpiPortCurrentStateParam.gpiPortNum = gpi.getPortNumber();

			if (gpi.getIsEnabled().booleanValue()) {
				gpiPortCurrentStateParam.config = true;
				gpiPortCurrentStateParam.state = GPIPortState.Low; // TODO: verify (was 0)
			} else {
				gpiPortCurrentStateParam.config = false;
				gpiPortCurrentStateParam.state = GPIPortState.Unknown; // TODO: verify (was 2)
			}

			msg.gpiPortCurrentState.add(gpiPortCurrentStateParam);
		}

		EventsAndReports eventsAndReports = new EventsAndReports();
		eventsAndReports.holdEventsAndReportsUponReconnect = config.getHoldReportsOnDisconnect().booleanValue();
		msg.eventsAndReports = eventsAndReports;

		return msg;
	}

	// -----------------------------------------------------------------------
	// Antenna configuration helper
	// -----------------------------------------------------------------------

	private void addAntennaConfiguration(SET_READER_CONFIG readerConfig, ReaderConfig settings) {

		C1G2InventoryCommand c1G2InventoryCommand = new C1G2InventoryCommand();
		c1G2InventoryCommand.tagInventoryStateAware = false;

		AntennaConfiguration antConfig = new AntennaConfiguration();
		antConfig.antennaID = 0; // 0 = universal antenna ID
		// TODO: verify how to add inventory command to antenna config in llrp4j
		if (antConfig.airProtocolInventoryCommandSettings == null) {
			antConfig.airProtocolInventoryCommandSettings = new ArrayList<>();
		}
		antConfig.airProtocolInventoryCommandSettings.add(c1G2InventoryCommand);

		List<AntennaConfiguration> antennaConfigList = new ArrayList<>();
		antennaConfigList.add(antConfig);
		readerConfig.antennaConfiguration = antennaConfigList;
	}

	// -----------------------------------------------------------------------
	// Build ADD_ROSPEC message
	// -----------------------------------------------------------------------

	public ADD_ROSPEC buildAddROSpecMessage(ReaderConfig config) throws OctaneSdkException {
		ADD_ROSPEC addRoSpec = new ADD_ROSPEC();

		ROSpec roSpec = new ROSpec();

		this.outstandingAuthenticateRequests.clear();

		// TODO: verify enum value -- ROSpecState(0) = Disabled
		roSpec.currentState = ROSpecState.Disabled;
		roSpec.priority = 0;
		roSpec.roSpecID = RO_SPEC_ID;

		addRoSpec.messageID = getUniqueMessageID();

		ROBoundarySpec roBoundarySpec = new ROBoundarySpec();

		ROSpecStartTrigger roSpecStartTrigger = new ROSpecStartTrigger();
		roSpecStartTrigger.roSpecStartTriggerType = ROSpecStartTriggerType.Null; // TODO: verify (was 0)

		ROSpecStopTrigger roSpecStopTrigger = new ROSpecStopTrigger();
		roSpecStopTrigger.roSpecStopTriggerType = ROSpecStopTriggerType.Null; // TODO: verify (was 0)
		roSpecStopTrigger.durationTriggerValue = 0;

		// TODO: verify how to add SpecParameter to ROSpec in llrp4j
		AISpec aiSpec = getAiSpec(config);
		if (roSpec.specParameter == null) {
			roSpec.specParameter = new ArrayList<>();
		}
		roSpec.specParameter.add(aiSpec);

		ROReportSpec roReportSpec = new ROReportSpec();

		ReportConfig reportConfig = config.getReport();

		if (reportConfig.getMode() == ReportMode.Individual) {
			roReportSpec.roReportTrigger = ROReportTriggerType.Upon_N_Tags_Or_End_Of_ROSpec; // TODO: verify
			roReportSpec.n = 1;
		} else if (reportConfig.getMode() == ReportMode.BatchAfterStop) {
			roReportSpec.roReportTrigger = ROReportTriggerType.Upon_N_Tags_Or_End_Of_ROSpec; // TODO: verify
			roReportSpec.n = 0;
		} else if (reportConfig.getMode() == ReportMode.WaitForQuery) {
			roReportSpec.roReportTrigger = ROReportTriggerType.None; // TODO: verify (was 0)
			roReportSpec.n = 0;
		}

		TagReportContentSelector tagReportContentSelector = new TagReportContentSelector();

		tagReportContentSelector.enableAccessSpecID = true;
		tagReportContentSelector.enableAntennaID = reportConfig.getIncludeAntennaPortNumber();
		tagReportContentSelector.enableChannelIndex = reportConfig.getIncludeChannel();
		tagReportContentSelector.enableFirstSeenTimestamp = reportConfig.getIncludeFirstSeenTime();
		tagReportContentSelector.enableLastSeenTimestamp = reportConfig.getIncludeLastSeenTime();

		if ((reportConfig.getIncludeCrc() != null && reportConfig.getIncludeCrc().booleanValue())
				|| (reportConfig.getIncludePcBits() != null && reportConfig.getIncludePcBits().booleanValue())) {
			C1G2EPCMemorySelector memSel = new C1G2EPCMemorySelector();
			memSel.enableCRC = reportConfig.getIncludeCrc();
			memSel.enablePCBits = reportConfig.getIncludePcBits();
			// TODO: verify how to add to AirProtocolEPCMemorySelector list
			if (tagReportContentSelector.airProtocolEPCMemorySelector == null) {
				tagReportContentSelector.airProtocolEPCMemorySelector = new ArrayList<>();
			}
			tagReportContentSelector.airProtocolEPCMemorySelector.add(memSel);
		}

		tagReportContentSelector.enableInventoryParameterSpecID = false;
		tagReportContentSelector.enablePeakRSSI = false;
		tagReportContentSelector.enableROSpecID = false;
		tagReportContentSelector.enableSpecIndex = false;
		tagReportContentSelector.enableTagSeenCount = reportConfig.getIncludeSeenCount();

		roReportSpec.tagReportContentSelector = tagReportContentSelector;

		roBoundarySpec.roSpecStartTrigger = roSpecStartTrigger;
		roBoundarySpec.roSpecStopTrigger = roSpecStopTrigger;
		roSpec.roBoundarySpec = roBoundarySpec;
		roSpec.roReportSpec = roReportSpec;

		addRoSpec.roSpec = roSpec;

		// -------------------------------------------------------------------
		// Zebra custom parameters (if manufacturer == ZEBRA)
		// -------------------------------------------------------------------
		if (this.manufacturer == Manufacturer.ZEBRA) {
			addZebraCustomParams(roSpec);
		}

		return addRoSpec;
	}

	/**
	 * Adds Zebra-specific custom parameters to the ROSpec if vendor module is loaded.
	 * This is a placeholder -- the actual Zebra custom params depend on the ZebraModule classes.
	 */
	private void addZebraCustomParams(ROSpec roSpec) {
		// TODO: implement Zebra-specific custom parameters
		// Example: add Zebra inventory operation params, tag event reporting, etc.
		// These would use classes from the zescon.modules.zebra package loaded via vendorModule.
		logger.info("Zebra reader detected -- adding Zebra custom params to ROSpec (placeholder)");
	}

	// -----------------------------------------------------------------------
	// AISpec builder
	// -----------------------------------------------------------------------

	public AISpec getAiSpec(ReaderConfig config) throws OctaneSdkException {
		short numEnabledAntennas = 0;
		short index = 0;

		AISpec aiSpec = new AISpec();

		List<Integer> antennaIDs = new ArrayList<>();

		for (AntennaConfig antenna : config.getAntennas()) {
			if (antenna.isEnabled()) {
				antennaIDs.add((int) antenna.getPortNumber());
				numEnabledAntennas = (short) (numEnabledAntennas + 1);
			}
		}

		// TODO: verify field name -- may be aiSpec.antennaIDs or aiSpec.antennaID
		aiSpec.antennaIDs = toIntArray(antennaIDs);

		AISpecStopTrigger aiSpecStopTrigger = new AISpecStopTrigger();
		aiSpecStopTrigger.aiSpecStopTriggerType = AISpecStopTriggerType.Null; // TODO: verify (was 0)
		aiSpecStopTrigger.durationTrigger = 0;
		aiSpec.aiSpecStopTrigger = aiSpecStopTrigger;

		C1G2InventoryCommand c1g2Inv = new C1G2InventoryCommand();

		c1g2Inv.tagInventoryStateAware = false;
		C1G2RFControl c1g2RF = new C1G2RFControl();

		C1G2Filter[] c1g2Filters = getC1G2Filters(config.getFilters());
		if (c1g2Filters != null) {
			c1g2Inv.c1g2Filter = Arrays.asList(c1g2Filters); // TODO: verify field name
		}

		if (config.getRfMode() == null) {
			c1g2RF.modeIndex = config.getReaderMode().getValue();
		} else {
			c1g2RF.modeIndex = config.getRfMode();
		}

		c1g2RF.tari = 0;
		c1g2Inv.c1g2RFControl = c1g2RF;

		C1G2SingulationControl c1g2Sing = new C1G2SingulationControl();

		c1g2Sing.session = config.getSession(); // TODO: verify -- llrp4j may use int directly (0-3)
		c1g2Sing.tagPopulation = config.getTagPopulationEstimate();
		c1g2Sing.tagTransitTime = 0;
		c1g2Inv.c1g2SingulationControl = c1g2Sing;

		if (config.getSearchMode() == SearchMode.TagFocus && config.getSession() != 1) {
			throw new OctaneSdkException("SearchMode.TagFocus can only be used when Session = 1");
		}

		if (numEnabledAntennas > 0) {
			index = 0;
			InventoryParameterSpec inventoryParameterSpec = new InventoryParameterSpec();
			inventoryParameterSpec.inventoryParameterSpecID = 123;
			inventoryParameterSpec.protocolID = AirProtocols.EPCGlobalClass1Gen2; // TODO: verify (was 1)

			inventoryParameterSpec.antennaConfiguration = new ArrayList<>(numEnabledAntennas);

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
					antennaConfiguration.antennaID = antenna.getPortNumber();
					if (antennaConfiguration.airProtocolInventoryCommandSettings == null) {
						antennaConfiguration.airProtocolInventoryCommandSettings = new ArrayList<>();
					}
					antennaConfiguration.airProtocolInventoryCommandSettings.add(c1g2Inv);

					RFTransmitter rfTransmitter = new RFTransmitter();
					rfTransmitter.transmitPower = txIndex;
					rfTransmitter.hopTableID = 1;
					rfTransmitter.channelIndex = 1;
					antennaConfiguration.rfTransmitter = rfTransmitter;

					RFReceiver rfReceiver = new RFReceiver();
					rfReceiver.receiverSensitivity = rxIndex;
					antennaConfiguration.rfReceiver = rfReceiver;

					inventoryParameterSpec.antennaConfiguration.add(antennaConfiguration);

					index = (short) (index + 1);
				}
			}

			// TODO: verify how to add InventoryParameterSpec to AISpec
			if (aiSpec.inventoryParameterSpec == null) {
				aiSpec.inventoryParameterSpec = new ArrayList<>();
			}
			aiSpec.inventoryParameterSpec.add(inventoryParameterSpec);
		}
		return aiSpec;
	}

	// -----------------------------------------------------------------------
	// C1G2 Filter builder
	// -----------------------------------------------------------------------

	C1G2Filter[] getC1G2Filters(FilterSettings filterSettings) throws OctaneSdkException {
		C1G2Filter[] filters = null;

		if (filterSettings.getMode() == TagFilterMode.UseTagSelectFilters) {
			List<TagSelectFilter> tagSelectFilterList = filterSettings.getTagSelectFilterList();
			int maxNumSelectFiltersPerQuery = this.readerCapabilities.getMaxNumSelectFiltersPerQuery();
			int tagSelectFilterListSize = tagSelectFilterList.size();

			if (tagSelectFilterListSize > maxNumSelectFiltersPerQuery) {
				throw new OctaneSdkException("Error parsing tag select filter list. " +
						String.format("The tag select filter list has %d filters, ",
								Integer.valueOf(tagSelectFilterListSize))
						+ String.format("which is more than the maximum supported by the reader which is %d",
								Integer.valueOf(maxNumSelectFiltersPerQuery)));
			}

			filters = new C1G2Filter[tagSelectFilterListSize];

			for (int i = 0; i < tagSelectFilterList.size(); i++) {
				TagSelectFilter tagSelectFilter = tagSelectFilterList.get(i);

				filters[i] = new C1G2Filter();
				// TODO: verify enum -- C1G2TruncateAction(1) = Do_Not_Truncate?
				filters[i].t = C1G2TruncateAction.Do_Not_Truncate;

				C1G2TagInventoryMask c1g2TagInventoryMaskFilter = new C1G2TagInventoryMask();
				c1g2TagInventoryMaskFilter.mb = tagSelectFilter.getMemoryBank().getValue(); // TODO: verify int (0-3)
				c1g2TagInventoryMaskFilter.pointer = tagSelectFilter.getBitPointer();
				c1g2TagInventoryMaskFilter.tagMask = tagSelectFilter.getTagMask(); // TODO: verify String hex

				filters[i].c1g2TagInventoryMask = c1g2TagInventoryMaskFilter;

				if (tagSelectFilter.getBitCount() > 0L) {
					filters[i].c1g2TagInventoryMask.tagMask = truncateTagMask(
							filters[i].c1g2TagInventoryMask.tagMask, (int) tagSelectFilter.getBitCount());
				}

				TagFilterStateUnawareAction matchingAction = tagSelectFilter.getMatchingAction();
				TagFilterStateUnawareAction nonMatchingAction = tagSelectFilter.getNonMatchingAction();

				C1G2TagInventoryStateUnawareFilterAction c1g2FilterAction = new C1G2TagInventoryStateUnawareFilterAction();
				int actionValue = TagFilterStateUnawareAction.convertToC1G2StateUnawareAction(
						tagSelectFilter.getMatchingAction(), tagSelectFilter.getNonMatchingAction());
				// TODO: verify how to set C1G2StateUnawareAction from int in llrp4j
				c1g2FilterAction.action = C1G2StateUnawareAction.values()[actionValue]; // TODO: verify mapping

				filters[i].c1g2TagInventoryStateUnawareFilterAction = c1g2FilterAction;
			}
		} else if (filterSettings.getMode() == TagFilterMode.Filter1AndFilter2
				|| filterSettings.getMode() == TagFilterMode.Filter1OrFilter2) {

			filters = new C1G2Filter[2];
			filters[0] = new C1G2Filter();
			filters[1] = new C1G2Filter();

			C1G2TagInventoryMask c1g2TagInventoryMaskFilter1 = new C1G2TagInventoryMask();
			c1g2TagInventoryMaskFilter1.mb = filterSettings.getTagFilter1().getMemoryBank().getValue();
			c1g2TagInventoryMaskFilter1.pointer = filterSettings.getTagFilter1().getBitPointer();
			c1g2TagInventoryMaskFilter1.tagMask = filterSettings.getTagFilter1().getTagMask();

			filters[0].t = C1G2TruncateAction.Do_Not_Truncate;
			filters[0].c1g2TagInventoryMask = c1g2TagInventoryMaskFilter1;

			C1G2TagInventoryMask c1g2TagInventoryMaskFilter2 = new C1G2TagInventoryMask();
			c1g2TagInventoryMaskFilter2.mb = filterSettings.getTagFilter2().getMemoryBank().getValue();
			c1g2TagInventoryMaskFilter2.pointer = filterSettings.getTagFilter2().getBitPointer();
			c1g2TagInventoryMaskFilter2.tagMask = filterSettings.getTagFilter2().getTagMask();

			filters[1].t = C1G2TruncateAction.Do_Not_Truncate;
			filters[1].c1g2TagInventoryMask = c1g2TagInventoryMaskFilter2;

			if (filterSettings.getTagFilter1().getBitCount() > 0L) {
				filters[0].c1g2TagInventoryMask.tagMask = truncateTagMask(
						filters[0].c1g2TagInventoryMask.tagMask,
						(int) filterSettings.getTagFilter1().getBitCount());
			}

			if (filterSettings.getTagFilter2().getBitCount() > 0L) {
				filters[1].c1g2TagInventoryMask.tagMask = truncateTagMask(
						filters[1].c1g2TagInventoryMask.tagMask,
						(int) filterSettings.getTagFilter2().getBitCount());
			}

			C1G2TagInventoryStateUnawareFilterAction filterAction1 = new C1G2TagInventoryStateUnawareFilterAction();

			if (filterSettings.getTagFilter1().getFilterOp() == TagFilterOp.Match) {
				filterAction1.action = C1G2StateUnawareAction.values()[0]; // TODO: verify mapping
				filters[0].c1g2TagInventoryStateUnawareFilterAction = filterAction1;
			} else {
				filterAction1.action = C1G2StateUnawareAction.values()[4]; // TODO: verify mapping
				filters[0].c1g2TagInventoryStateUnawareFilterAction = filterAction1;
			}

			C1G2TagInventoryStateUnawareFilterAction filterAction2 = new C1G2TagInventoryStateUnawareFilterAction();

			if (filterSettings.getMode() == TagFilterMode.Filter1AndFilter2) {
				if (filterSettings.getTagFilter2().getFilterOp() == TagFilterOp.Match) {
					filterAction2.action = C1G2StateUnawareAction.values()[2]; // TODO: verify
					filters[1].c1g2TagInventoryStateUnawareFilterAction = filterAction2;
				} else {
					filterAction2.action = C1G2StateUnawareAction.values()[3]; // TODO: verify
					filters[1].c1g2TagInventoryStateUnawareFilterAction = filterAction2;
				}
			} else if (filterSettings.getMode() == TagFilterMode.Filter1OrFilter2) {
				if (filterSettings.getTagFilter2().getFilterOp() == TagFilterOp.Match) {
					filterAction2.action = C1G2StateUnawareAction.values()[1]; // TODO: verify
					filters[1].c1g2TagInventoryStateUnawareFilterAction = filterAction2;
				} else {
					filterAction2.action = C1G2StateUnawareAction.values()[2]; // TODO: verify
					filters[1].c1g2TagInventoryStateUnawareFilterAction = filterAction2;
				}
			}
		} else if (filterSettings.getMode() != TagFilterMode.None) {
			TagFilter enabledFilter;
			filters = new C1G2Filter[1];
			filters[0] = new C1G2Filter();
			C1G2TagInventoryMask c1g2TagInventoryMask = new C1G2TagInventoryMask();
			C1G2TagInventoryStateUnawareFilterAction c1g2FilterAction = new C1G2TagInventoryStateUnawareFilterAction();
			filters[0].c1g2TagInventoryMask = c1g2TagInventoryMask;
			filters[0].c1g2TagInventoryStateUnawareFilterAction = c1g2FilterAction;

			if (filterSettings.getMode() == TagFilterMode.OnlyFilter1) {
				enabledFilter = filterSettings.getTagFilter1();
			} else {
				enabledFilter = filterSettings.getTagFilter2();
			}

			c1g2TagInventoryMask.mb = enabledFilter.getMemoryBank().getValue();
			c1g2TagInventoryMask.pointer = enabledFilter.getBitPointer();
			c1g2TagInventoryMask.tagMask = enabledFilter.getTagMask();

			filters[0].c1g2TagInventoryMask = c1g2TagInventoryMask;
			filters[0].t = C1G2TruncateAction.Do_Not_Truncate;

			if (enabledFilter.getBitCount() > 0L) {
				filters[0].c1g2TagInventoryMask.tagMask = truncateTagMask(
						filters[0].c1g2TagInventoryMask.tagMask, (int) enabledFilter.getBitCount());
			}

			if (enabledFilter.getFilterOp() == TagFilterOp.Match) {
				c1g2FilterAction.action = C1G2StateUnawareAction.values()[0]; // TODO: verify
				filters[0].c1g2TagInventoryStateUnawareFilterAction = c1g2FilterAction;
			} else {
				c1g2FilterAction.action = C1G2StateUnawareAction.values()[4]; // TODO: verify
				filters[0].c1g2TagInventoryStateUnawareFilterAction = c1g2FilterAction;
			}
		}
		return filters;
	}

	// -----------------------------------------------------------------------
	// Helper: truncate tag mask (string-based in llrp4j)
	// -----------------------------------------------------------------------

	/**
	 * Truncates a hex tag mask string to the given bit count.
	 * In llrp4j, masks are represented as hex strings rather than BitArray_HEX objects.
	 */
	String truncateTagMask(String mask, int len) throws OctaneSdkException {
		// Each hex char = 4 bits, so mask length in bits = mask.length() * 4
		int maskBitLength = mask.length() * 4;

		if (len > maskBitLength) {
			throw new OctaneSdkException(
					"Error setting the tag mask. The value specified for BitCount is greater than the data provided.");
		}

		if (maskBitLength % 8 != 0) {
			throw new OctaneSdkException(
					"Error setting the tag mask. The tag mask bit length must be divisible by 8. "
					+ "From the LLRP Spec: Integer numbers SHALL be encoded in network byte order with the "
					+ "most significant byte of the integer being sent first (big-Endian). Bit arrays are "
					+ "aligned to the most significant bit. Bit arrays are padded to an octet boundary. "
					+ "Pad bits SHALL be ignored by the Reader and Client.");
		}

		if (len < maskBitLength) {
			// Truncate to len bits: keep len/4 hex characters (rounding up)
			int hexCharsNeeded = (len + 3) / 4;
			String truncated = mask.substring(0, hexCharsNeeded);

			// If len is not a multiple of 4, mask off the trailing bits in the last hex char
			int remainder = len % 4;
			if (remainder != 0) {
				int lastNibble = Integer.parseInt(truncated.substring(truncated.length() - 1), 16);
				int mask_bits = (0xF << (4 - remainder)) & 0xF;
				lastNibble = lastNibble & mask_bits;
				truncated = truncated.substring(0, truncated.length() - 1) + Integer.toHexString(lastNibble).toUpperCase();
			}
			return truncated;
		}
		return mask;
	}

	// -----------------------------------------------------------------------
	// Tx/Rx index lookup
	// -----------------------------------------------------------------------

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

	// -----------------------------------------------------------------------
	// LLRP transact helpers (resetToFactory, delete, set, add, enable, etc.)
	// -----------------------------------------------------------------------

	void resetToFactoryDefaults() throws OctaneSdkException {
		SET_READER_CONFIG msg = new SET_READER_CONFIG();
		msg.messageID = getUniqueMessageID();
		msg.resetToFactoryDefault = true;

		String msgType = "Reset to factory defaults";
		LlrpMessage rsp;

		try {
			rsp = this.readerClient.transact(msg, this.messageTimeout);
		} catch (Exception ex) {
			throw new OctaneSdkException("OctaneSdk timeout exception: " + ex.getMessage());
		}

		checkForNullReply(msgType, rsp);

		// TODO: verify how to access LLRPStatus from SET_READER_CONFIG_RESPONSE in llrp4j
		SET_READER_CONFIG_RESPONSE resp = (SET_READER_CONFIG_RESPONSE) rsp;
		StatusCode status = resp.llrpStatus.statusCode;
		if (status != StatusCode.M_Success) {
			throw new OctaneSdkException(msgType + " failures");
		}
	}

	void deleteRoSpecs() throws OctaneSdkException {
		DELETE_ROSPEC msg = new DELETE_ROSPEC();
		msg.messageID = getUniqueMessageID();
		msg.roSpecID = 0; // 0 = delete all

		String msgType = "DELETE_ROSPEC";
		LlrpMessage rsp;

		try {
			rsp = this.readerClient.transact(msg, this.messageTimeout);
		} catch (Exception ex) {
			throw new OctaneSdkException("OctaneSdk timeout exception: " + ex.getMessage());
		}

		checkForNullReply(msgType, rsp);
	}

	void deleteAccessSpecs() throws OctaneSdkException {
		DELETE_ACCESSSPEC msg = new DELETE_ACCESSSPEC();
		msg.messageID = getUniqueMessageID();
		msg.accessSpecID = 0; // 0 = delete all

		String msgType = "DELETE_ACCESSSPEC";
		LlrpMessage rsp;

		try {
			rsp = this.readerClient.transact(msg, this.messageTimeout);
		} catch (Exception ex) {
			throw new OctaneSdkException("OctaneSdk timeout exception: " + ex.getMessage());
		}

		checkForNullReply(msgType, rsp);
	}

	void setReaderConfig(SET_READER_CONFIG msg) throws OctaneSdkException {
		String msgType = "SET_READER_CONFIG";
		LlrpMessage rsp = null;

		try {
			rsp = this.readerClient.transact(msg, this.messageTimeout);
		} catch (Exception e) {
			throwTimeoutException(msgType);
		}

		checkForNullReply(msgType, rsp);

		SET_READER_CONFIG_RESPONSE resp = (SET_READER_CONFIG_RESPONSE) rsp;
		StatusCode status = resp.llrpStatus.statusCode;
		if (status != StatusCode.M_Success) {
			throw new OctaneSdkException("SET_READER_CONFIG failures");
		}
	}

	void addRoSpec(ADD_ROSPEC addRoSpec) throws OctaneSdkException {
		String msgType = "ADD_ROSPEC";
		LlrpMessage rsp = null;

		// Log the XML representation
		try {
			String xml = llrpContext.createXmlEncoder().encode(addRoSpec);
			System.err.println(xml);
		} catch (Exception e) {
			e.printStackTrace();
		}

		try {
			rsp = this.readerClient.transact(addRoSpec, this.messageTimeout);
		} catch (Exception e) {
			throwTimeoutException(msgType);
		}

		checkForNullReply(msgType, rsp);

		ADD_ROSPEC_RESPONSE resp = (ADD_ROSPEC_RESPONSE) rsp;
		StatusCode status = resp.llrpStatus.statusCode;
		if (status != StatusCode.M_Success) {
			try {
				String llrMessage = llrpContext.createXmlEncoder().encode(rsp);
				throw new OctaneSdkException("OctaneSdk exception: " + llrMessage);
			} catch (OctaneSdkException ex) {
				throw ex;
			} catch (Exception ex) {
				throw new OctaneSdkException("OctaneSdk exception: " + ex.getMessage());
			}
		}
	}

	void addRoSpec(ReaderConfig config) throws OctaneSdkException {
		addRoSpec(buildAddROSpecMessage(config));
	}

	void enableRoSpec() throws OctaneSdkException {
		ENABLE_ROSPEC msg = new ENABLE_ROSPEC();
		msg.roSpecID = RO_SPEC_ID;
		msg.messageID = getUniqueMessageID();

		String msgType = "ENABLE_ROSPEC";
		LlrpMessage rsp = null;
		try {
			rsp = this.readerClient.transact(msg, this.messageTimeout);
		} catch (Exception e) {
			throwTimeoutException(msgType);
		}

		checkForNullReply(msgType, rsp);

		ENABLE_ROSPEC_RESPONSE resp = (ENABLE_ROSPEC_RESPONSE) rsp;
		StatusCode status = resp.llrpStatus.statusCode;
		if (status != StatusCode.M_Success) {
			try {
				String llrMessage = llrpContext.createXmlEncoder().encode(rsp);
				throw new OctaneSdkException("OctaneSdk exception: " + llrMessage);
			} catch (OctaneSdkException ex) {
				throw ex;
			} catch (Exception ex) {
				throw new OctaneSdkException("OctaneSdk exception: " + ex.getMessage());
			}
		}
	}

	void disableRoSpec() throws OctaneSdkException {
		DISABLE_ROSPEC msg = new DISABLE_ROSPEC();
		msg.roSpecID = RO_SPEC_ID;
		msg.messageID = getUniqueMessageID();

		String msgType = "DISABLE_ROSPEC";
		LlrpMessage rsp = null;
		try {
			rsp = this.readerClient.transact(msg, this.messageTimeout);
		} catch (Exception e) {
			throwTimeoutException(msgType);
		}

		checkForNullReply(msgType, rsp);
	}

	void startRoSpec() throws OctaneSdkException {
		START_ROSPEC msg = new START_ROSPEC();
		msg.messageID = getUniqueMessageID();
		msg.roSpecID = RO_SPEC_ID;

		LlrpMessage rsp = null;
		try {
			rsp = this.readerClient.transact(msg, this.messageTimeout);
		} catch (Exception ex) {
			throw new OctaneSdkException("OctaneSdk timeout exception: " + ex.getMessage());
		}

		String msgType = "START_ROSPEC";

		checkForNullReply(msgType, rsp);

		START_ROSPEC_RESPONSE resp = (START_ROSPEC_RESPONSE) rsp;
		StatusCode status = resp.llrpStatus.statusCode;
		if (status != StatusCode.M_Success) {
			try {
				String llrMessage = llrpContext.createXmlEncoder().encode(rsp);
				throw new OctaneSdkException("OctaneSdk exception: " + llrMessage);
			} catch (OctaneSdkException ex) {
				throw ex;
			} catch (Exception ex) {
				throw new OctaneSdkException("OctaneSdk exception: " + ex.getMessage());
			}
		}
	}

	void stopRoSpec() throws OctaneSdkException {
		STOP_ROSPEC msg = new STOP_ROSPEC();
		msg.messageID = getUniqueMessageID();
		msg.roSpecID = RO_SPEC_ID;

		LlrpMessage rsp;
		try {
			rsp = this.readerClient.transact(msg, this.messageTimeout);
		} catch (Exception ex) {
			throw new OctaneSdkException("OctaneSdk timeout exception: " + ex.getMessage());
		}

		String msgType = "STOP_ROSPEC";

		checkForNullReply(msgType, rsp);

		STOP_ROSPEC_RESPONSE resp = (STOP_ROSPEC_RESPONSE) rsp;
		StatusCode status = resp.llrpStatus.statusCode;
		if (status != StatusCode.M_Success) {
			try {
				String llrMessage = llrpContext.createXmlEncoder().encode(rsp);
				throw new OctaneSdkException("OctaneSdk exception: " + llrMessage);
			} catch (OctaneSdkException ex) {
				throw ex;
			} catch (Exception ex) {
				throw new OctaneSdkException("OctaneSdk exception: " + ex.getMessage());
			}
		}
	}

	// -----------------------------------------------------------------------
	// Error checking helpers
	// -----------------------------------------------------------------------

	void checkForNullReply(String msgType, LlrpMessage rsp) throws OctaneSdkException {
		if (rsp == null) {
			throwTimeoutException(msgType);
		}
	}

	void throwTimeoutException(String msgType) throws OctaneSdkException {
		String msg = "A timeout occurred while sending the message : " + msgType;
		throw new OctaneSdkException(msg);
	}

	// -----------------------------------------------------------------------
	// Utility
	// -----------------------------------------------------------------------

	/**
	 * Converts a List of Integers to an int array.
	 */
	private int[] toIntArray(List<Integer> list) {
		int[] result = new int[list.size()];
		for (int i = 0; i < list.size(); i++) {
			result[i] = list.get(i);
		}
		return result;
	}

	/**
	 * Spec parameter helper (delegates to getAiSpec).
	 */
	public Object getSpecParameter(ReaderConfig config) throws OctaneSdkException {
		return getAiSpec(config);
	}
}
