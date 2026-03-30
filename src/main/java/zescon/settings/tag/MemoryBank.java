package main.java.zescon.settings.tag;

import java.util.HashMap;
import java.util.Map;

public enum MemoryBank {
	Reserved(0),

	Epc(1),

	Tid(2),

	User(3);

	private static Map<Integer, MemoryBank> map;

	static {
		map = new HashMap<>();

		for (MemoryBank memoryBank : values())
			map.put(Integer.valueOf(memoryBank.value), memoryBank);
	}

	private final int value;

	MemoryBank(int value) {
		this.value = value;
	}

	public int getValue() {
		return this.value;
	}
	
	public static MemoryBank valueOf(int value) {
        MemoryBank memoryBank = map.get(value);
        if (memoryBank == null) {
            throw new IllegalArgumentException("No MemoryBank found for value: " + value);
        }
        return memoryBank;
    }
}
