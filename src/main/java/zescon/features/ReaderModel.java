package main.java.zescon.features;

import java.util.HashMap;
import java.util.Map;

public enum ReaderModel {
	Unknown(0),
	SpeedwayR220(2001001),
	SpeedwayR420(2001002),
	XPortal(2001003),
	XArrayWM(2001004),
	XArrayEAP(2001006),
	XArray(2001007),
	XSpan(2001008),
	SpeedwayR120(2001009),
	R700(2001052),
	R515(2002001),
	R510(2001054),
	R700v2(2001053),
	R720(2001056),
	FX9600(96008);
	// TODO aggiungere i vari reader RFID

	private static Map<Integer, ReaderModel> map;
	
	static {
		map = new HashMap<>();

		for (ReaderModel readerModel : values())
			map.put(Integer.valueOf(readerModel.value), readerModel);
	}

	private final int value;

	ReaderModel(int value) {
		this.value = value;
	}

	public int getValue() {
		return this.value;
	}

	public boolean isSpatialReader() {
		return (this == XArrayWM || this == XArrayEAP || this == XArray || this == XSpan);
	}

	public boolean isXArray() {
		return (this == XArrayWM || this == XArrayEAP || this == XArray);
	}
	
	public static ReaderModel valueOf(int value) {
		ReaderModel readerModel = map.get(value);
        if (readerModel == null) {
            throw new IllegalArgumentException("No ReaderModel found for value: " + value);
        }
        return readerModel;
    }
}