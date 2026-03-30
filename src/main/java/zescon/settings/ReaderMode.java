package main.java.zescon.settings;

import java.util.HashMap;
import java.util.Map;

public enum ReaderMode {
	MaxThroughput(0),

	Hybrid(1),

	DenseReaderM4(2),

	DenseReaderM8(3),

	MaxMiller(4),

	DenseReaderM4Two(5),

	AutoSetDenseReader(1000),

	AutoSetDenseReaderDeepScan(1002),

	AutoSetStaticFast(1003),

	AutoSetStaticDRM(1004),

	AutoSetCustom(1005);

	private static Map<Integer, ReaderMode> map;

	static {
		map = new HashMap<>();

		for (ReaderMode readerMode : values())
			map.put(Integer.valueOf(readerMode.value), readerMode);
	}

	private final int value;

	ReaderMode(int value) {
		this.value = value;
	}

	public int getValue() {
		return this.value;
	}

	public static Boolean contains(int value) {
		return Boolean.valueOf(map.containsKey(Integer.valueOf(value)));
	}
	
	public static ReaderMode valueOf(int value) {
		ReaderMode readerMode = map.get(value);
        if (readerMode == null) {
            throw new IllegalArgumentException("No ReaderMode found for value: " + value);
        }
        return readerMode;
    }
}