package main.java.zescon.inventory;

import java.util.HashMap;
import java.util.Map;

public enum ReadResultStatus {
	Success(0),
	NonspecificTagError(1),
	NoResponseFromTag(2),
	NonspecificReaderError(3);

	private static Map<Integer, ReadResultStatus> map;
	static {
		map = new HashMap<>();

		for (ReadResultStatus readResultStatusEnum : values())
			map.put(Integer.valueOf(readResultStatusEnum.value), readResultStatusEnum);
	}

	private final int value;

	ReadResultStatus(int value) {
		this.value = value;
	}

	public int getValue() {
		return this.value;
	}
}