package main.java.zescon.settings.report;

import java.util.HashMap;
import java.util.Map;

public enum ReportMode {
	WaitForQuery(0),

	Individual(1),

	BatchAfterStop(2);

	private static Map<Integer, ReportMode> map;

	static {
		map = new HashMap<>();

		for (ReportMode reportMode : values())
			map.put(Integer.valueOf(reportMode.value), reportMode);
	}

	private final int value;

	ReportMode(int value) {
		this.value = value;
	}

	public int getValue() {
		return this.value;
	}
}
