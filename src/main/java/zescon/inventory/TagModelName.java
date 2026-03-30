package main.java.zescon.inventory;

import java.util.HashMap;
import java.util.Map;

public enum TagModelName {
	Other(0), Monza4QT(4357), Monza4U(4356), Monza4E(4364), Monza4D(4352), Monza5(4400), Monza5U(4402),
	MonzaX_2K_Dura(4416), MonzaX_8K_Dura(4432), MonzaR6(4448), MonzaR6_P(4464), MonzaR6_A(4465), MonzaS6_C(4467),
	MonzaM730(4497), MonzaM750(4496);

	private static Map<Integer, TagModelName> map;

	static {
		map = new HashMap<>();

		for (TagModelName tagModelName : values())
			map.put(Integer.valueOf(tagModelName.modelTidAsInteger), tagModelName);
	}

	private final int modelTidAsInteger;

	TagModelName(int modelTidAsInt) {
		this.modelTidAsInteger = modelTidAsInt;
	}

	TagModelName() {
		this.modelTidAsInteger = 0;
	}

	public static TagModelName fromTID(String tid) {
		String w2 = tid.substring(4, 8).toUpperCase();

		Integer w2Int = Integer.valueOf(Integer.parseInt(w2, 16));
		return valueOf(w2Int.intValue());
	}
	
	public static TagModelName valueOf(int i) {
		return map.getOrDefault(i, TagModelName.Other);
	}
}
