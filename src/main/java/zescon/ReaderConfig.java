package main.java.zescon;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.llrp.ltk.generated.parameters.C1G2Filter;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import main.java.zescon.exception.OctaneSdkException;
import main.java.zescon.settings.KeepaliveConfig;
import main.java.zescon.settings.ReaderMode;
import main.java.zescon.settings.SearchMode;
import main.java.zescon.settings.TruncatedReplySettings;
import main.java.zescon.settings.antenna.AntennaConfig;
import main.java.zescon.settings.antenna.AntennaConfigGroup;
import main.java.zescon.settings.filter.FilterSettings;
import main.java.zescon.settings.filter.TagFilterMode;
import main.java.zescon.settings.filter.TagFilterStateUnawareAction;
import main.java.zescon.settings.filter.TagFilterStateUnawareActionPair;
import main.java.zescon.settings.filter.TagSelectFilter;
import main.java.zescon.settings.gpio.GpiConfig;
import main.java.zescon.settings.gpio.GpiConfigGroup;
import main.java.zescon.settings.gpio.GpoConfig;
import main.java.zescon.settings.gpio.GpoConfigGroup;
import main.java.zescon.settings.report.ReportConfig;
import main.java.zescon.settings.report.ReportMode;
import main.java.zescon.settings.tag.MemoryBank;

public class ReaderConfig {
	private ReaderMode readerMode;
	private Integer rfMode;
	private SearchMode searchMode;
	private int session;
	private int tagPopulationEstimate;
	private FilterSettings filters;
	private TruncatedReplySettings truncatedReply;
	private ReportConfig report;
	private AntennaConfigGroup antennas;
	private GpiConfigGroup gpis;
	private GpoConfigGroup gpos;
	private KeepaliveConfig keepalives;
	private Boolean holdReportsOnDisconnect;
	private ArrayList<Double> txFrequenciesInMhz;
	private ArrayList<Double> reducedPowerFrequenciesInMhz;

	ReaderConfig() {
		initVars();
	}

	ReaderConfig(long numberOfAntennas, int numberOfGpis, int numberOfGpos, String firmwareVersion) {
		initVars();
		setConfigDefaults(numberOfAntennas, numberOfGpis, numberOfGpos, firmwareVersion);
	}

	public static ReaderConfig load(String path) throws IOException {
		Gson gson = new Gson();
		BufferedReader br = new BufferedReader(new FileReader(path));

		ReaderConfig settingsObject = (ReaderConfig) gson.fromJson(br, ReaderConfig.class);

		return settingsObject;
	}

	private void setConfigDefaults(long numberOfAntennas, int numberOfGpis, int numberOfGpos, String firmwareVersion) {
		this.antennas = new AntennaConfigGroup(numberOfAntennas);
		for (AntennaConfig antenna : this.antennas) {
			antenna.setEnabled(true);
			antenna.setIsMaxRxSensitivity(Boolean.valueOf(true));
			antenna.setIsMaxTxPower(Boolean.valueOf(true));
		}

		this.gpis = new GpiConfigGroup(numberOfGpis);

		int i = 1;
		for (GpiConfig gpi : this.gpis) {
			gpi.setIsEnabled(Boolean.valueOf(false));
			gpi.setDebounceInMs(0L);
			gpi.setPortNumber(i);
			i++;
		}

		this.gpos = new GpoConfigGroup(numberOfGpos);
		i = 1;
		for (GpoConfig gpo : this.gpos) {
			gpo.setPortNumber(i);
			i++;
		}

		this.readerMode = ReaderMode.AutoSetDenseReaderDeepScan;
		this.rfMode = null;

		this.searchMode = SearchMode.DualTarget;
		this.session = 2;
		this.tagPopulationEstimate = 32;

		this.report.setIncludeAntennaPortNumber(Boolean.valueOf(false));
		this.report.setIncludeChannel(Boolean.valueOf(false));
		this.report.setIncludeFirstSeenTime(Boolean.valueOf(false));
		this.report.setIncludeLastSeenTime(Boolean.valueOf(false));
		this.report.setIncludePeakRssi(Boolean.valueOf(false));
		this.report.setIncludeSeenCount(Boolean.valueOf(false));
		this.report.setIncludeFastId(Boolean.valueOf(false));
		this.report.setIncludePhaseAngle(Boolean.valueOf(false));
		this.report.setIncludeDopplerFrequency(Boolean.valueOf(false));
		this.report.setIncludeGpsCoordinates(Boolean.valueOf(false));
		this.report.setIncludePcBits(Boolean.valueOf(false));
		this.report.setIncludeCrc(Boolean.valueOf(false));
		this.report.setMode(ReportMode.Individual);
		
		this.keepalives.setEnabled(Boolean.valueOf(false));
		this.keepalives.setEnableLinkMonitorMode(Boolean.valueOf(false));

//		this.truncatedReply.setIsEnabled(false);
//		this.truncatedReply.setGen2v2TagsOnly(false);
//		this.truncatedReply.setEpcLengthInWords((byte) 0);
//		this.truncatedReply.setTagMask("");
//		this.truncatedReply.setBitPointer((short) 32);

		this.filters.setMode(TagFilterMode.None);
		this.filters.getTagFilter1().setBitCount(0L);
		this.filters.getTagFilter2().setBitCount(0L);

		this.txFrequenciesInMhz.clear();
//		this.reducedPowerFrequenciesInMhz.clear();

		this.holdReportsOnDisconnect = Boolean.valueOf(false);

	}

	@Deprecated
	public ReaderMode getReaderMode() {
		return this.readerMode;
	}

	@Deprecated
	public void setReaderMode(ReaderMode readerMode) {
		this.readerMode = readerMode;
		this.rfMode = null;
	}

	public Integer getRfMode() {
		return this.rfMode;
	}

	public void setRfMode(Integer rfMode) {
		this.rfMode = rfMode;
	}

	public SearchMode getSearchMode() {
		return this.searchMode;
	}

	public void setSearchMode(SearchMode searchMode) {
		this.searchMode = searchMode;
	}

	public int getSession() {
		return this.session;
	}

	public void setSession(int session) {
		this.session = session;
	}

	public int getTagPopulationEstimate() {
		return this.tagPopulationEstimate;
	}

	public void setTagPopulationEstimate(int tagPopulationEstimate) {
		this.tagPopulationEstimate = tagPopulationEstimate;
	}

	public FilterSettings getFilters() {
		return this.filters;
	}

	public void setFilters(FilterSettings filters) {
		this.filters = filters;
	}

	public TruncatedReplySettings getTruncatedReply() {
		return this.truncatedReply;
	}

	public void setTruncatedReply(TruncatedReplySettings truncatedReply) {
		this.truncatedReply = truncatedReply;
	}

	void loadFilterData(List<C1G2Filter> filters) throws OctaneSdkException {
		if (filters != null && filters.size() > 0) {

			getFilters().getTagFilter1().setMemoryBank(
					MemoryBank.valueOf(((C1G2Filter) filters.get(0)).getC1G2TagInventoryMask().getMB().intValue()));
			getFilters().getTagFilter1()
					.setBitPointer(((C1G2Filter) filters.get(0)).getC1G2TagInventoryMask().getPointer().intValue());
			getFilters().getTagFilter1()
					.setTagMask(((C1G2Filter) filters.get(0)).getC1G2TagInventoryMask().getTagMask().toString());

			if (filters.size() == 1) {
				getFilters().setMode(TagFilterMode.OnlyFilter1);
			}

			if (filters.size() == 2) {

				getFilters().getTagFilter2().setMemoryBank(
						MemoryBank.valueOf(((C1G2Filter) filters.get(1)).getC1G2TagInventoryMask().getMB().intValue()));
				getFilters().getTagFilter2()
						.setBitPointer(((C1G2Filter) filters.get(1)).getC1G2TagInventoryMask().getPointer().intValue());
				getFilters().getTagFilter2()
						.setTagMask(((C1G2Filter) filters.get(1)).getC1G2TagInventoryMask().getTagMask().toString());

				if (((C1G2Filter) filters.get(1)).getC1G2TagInventoryStateUnawareFilterAction().getAction()
						.intValue() == 2) {

					getFilters().setMode(TagFilterMode.Filter1AndFilter2);
				} else {

					getFilters().setMode(TagFilterMode.Filter1OrFilter2);
				}
			}

			if (filters.size() > 2) {
				getFilters().setMode(TagFilterMode.UseTagSelectFilters);
			}

			List<TagSelectFilter> tagSelectFilterList = getFilters().getTagSelectFilterList();
			tagSelectFilterList.clear();
			for (C1G2Filter filter : filters) {
				TagSelectFilter tagSelectFilter = new TagSelectFilter();

				tagSelectFilter.setTagMask(filter.getC1G2TagInventoryMask().getTagMask().toString());
				tagSelectFilter.setBitPointer(filter.getC1G2TagInventoryMask().getPointer().intValue());
				tagSelectFilter.setMemoryBank(MemoryBank.valueOf(filter.getC1G2TagInventoryMask().getMB().intValue()));

				int c1g2StateUnawareAction = filter.getC1G2TagInventoryStateUnawareFilterAction().getAction()
						.intValue();
				TagFilterStateUnawareActionPair tagFilterStateUnawareActions = TagFilterStateUnawareAction
						.convertFromC1G2StateUnawareAction(c1g2StateUnawareAction);
				tagSelectFilter.setMatchingAction(tagFilterStateUnawareActions.matchingAction);
				tagSelectFilter.setNonMatchingAction(tagFilterStateUnawareActions.nonMatchingAction);

				tagSelectFilterList.add(tagSelectFilter);
			}

		} else {

			getFilters().setMode(TagFilterMode.None);
		}
	}

	public ReportConfig getReport() {
		return this.report;
	}

	public void setReport(ReportConfig report) {
		this.report = report;
	}

	public AntennaConfigGroup getAntennas() {
		return this.antennas;
	}

	public void setAntennas(AntennaConfigGroup antennas) {
		this.antennas = antennas;
	}

	public GpiConfigGroup getGpis() {
		return this.gpis;
	}

	public void setGpis(GpiConfigGroup gpis) {
		this.gpis = gpis;
	}

	public GpoConfigGroup getGpos() {
		return this.gpos;
	}

	public void setGpos(GpoConfigGroup gpos) {
		this.gpos = gpos;
	}

	public KeepaliveConfig getKeepalives() {
		return this.keepalives;
	}

	public void setKeepalives(KeepaliveConfig keepalives) {
		this.keepalives = keepalives;
	}

	public Boolean getHoldReportsOnDisconnect() {
		return this.holdReportsOnDisconnect;
	}

	public void setHoldReportsOnDisconnect(Boolean holdReportsOnDisconnect) {
		this.holdReportsOnDisconnect = holdReportsOnDisconnect;
	}

	public ArrayList<Double> getTxFrequenciesInMhz() {
		return this.txFrequenciesInMhz;
	}

	public void setTxFrequenciesInMhz(ArrayList<Double> txFrequenciesInMhz) {
		this.txFrequenciesInMhz = txFrequenciesInMhz;
	}

	public ArrayList<Double> getReducedPowerFrequenciesInMhz() {
		return this.reducedPowerFrequenciesInMhz;
	}

	public void setReducedPowerFrequenciesInMhz(ArrayList<Double> reducedPowerFrequenciesInMhz) {
		this.reducedPowerFrequenciesInMhz = reducedPowerFrequenciesInMhz;
	}

	private void initVars() {
		this.filters = new FilterSettings();
		this.report = new ReportConfig();
		this.keepalives = new KeepaliveConfig();
		this.txFrequenciesInMhz = new ArrayList<>();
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
