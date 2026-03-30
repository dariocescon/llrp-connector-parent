package main.java.zescon.features;

public enum CommunicationsStandardType {
	Unspecified(0),

	US_FCC_Part_15(1),

	ETSI_302_208(2),

	ETSI_300_220(3),

	Australia_LIPD_1W(4),

	Australia_LIPD_4W(5),

	Japan_ARIB_STD_T89(6),

	Hong_Kong_OFTA_1049(7),

	Taiwan_DGT_LP0002(8),

	Korea_MIC_Article_5_2(9);

	private int communicationsStandardType;

	CommunicationsStandardType(int value) {
		this.communicationsStandardType = value;
	}

	public static CommunicationsStandardType fromIntValue(int value) {
		for (CommunicationsStandardType communicationsStandardTypeEnum : values()) {
			if (communicationsStandardTypeEnum.intValue() == value) {
				return communicationsStandardTypeEnum;
			}
		}
		return null;
	}

	public int intValue() {
		return this.communicationsStandardType;
	}
}
