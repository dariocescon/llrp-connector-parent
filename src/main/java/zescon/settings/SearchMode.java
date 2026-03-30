package main.java.zescon.settings;

import java.util.HashMap;
import java.util.Map;

public enum SearchMode {
	ReaderSelected(0),

	SingleTarget(1),

	DualTarget(2),

	TagFocus(3),

	SingleTargetReset(5),

	DualTargetBtoASelect(6);

	private static Map<Integer, SearchMode> map;

	static {
		map = new HashMap<>();

		for (SearchMode searchMode : values())
			map.put(Integer.valueOf(searchMode.value), searchMode);
	}

	private final int value;

	SearchMode(int value) {
		this.value = value;
	}

	public int getValue() {
		return this.value;
	}
}
