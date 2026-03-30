package main.java.zescon.inventory;

public class TagModelDetails {
	private TagModelName modelName;
	private short userMemorySizeBits;
	private short epcSizeBits;
	private boolean supportsQt;

	protected TagModelDetails() {
		SetDefaults();
	}

	protected TagModelDetails(String tid) {
		String w1 = tid.substring(0, 4).toUpperCase();
		String w2 = tid.substring(4, 8).toUpperCase();

		Integer w2Int = Integer.valueOf(Integer.parseInt(w2, 16));
		TagModelName tagModelName = TagModelName.valueOf(w2Int.intValue());

		SetDefaults();

		if (w1.equals("E280")) {
			switch (tagModelName) {
			case Monza4QT:
				this.modelName = TagModelName.Monza4QT;
				this.epcSizeBits = 128;
				this.userMemorySizeBits = 512;
				this.supportsQt = true;
				return;
			case Monza4U:
				this.modelName = TagModelName.Monza4U;
				this.epcSizeBits = 128;
				this.userMemorySizeBits = 512;
				this.supportsQt = false;
				return;
			case Monza4E:
				this.modelName = TagModelName.Monza4E;
				this.epcSizeBits = 496;
				this.userMemorySizeBits = 128;
				this.supportsQt = false;
				return;
			case Monza4D:
				this.modelName = TagModelName.Monza4D;
				this.epcSizeBits = 128;
				this.userMemorySizeBits = 32;
				this.supportsQt = false;
				return;
			case Monza5:
				this.modelName = TagModelName.Monza5;
				this.epcSizeBits = 128;
				this.userMemorySizeBits = 0;
				this.supportsQt = false;
				return;
			case Monza5U:
				this.modelName = TagModelName.Monza5U;
				this.epcSizeBits = 128;
				this.userMemorySizeBits = 32;
				this.supportsQt = false;
				return;
			case MonzaX_2K_Dura:
				this.modelName = TagModelName.MonzaX_2K_Dura;
				this.epcSizeBits = 128;
				this.userMemorySizeBits = 2176;
				this.supportsQt = true;
				return;
			case MonzaX_8K_Dura:
				this.modelName = TagModelName.MonzaX_8K_Dura;
				this.epcSizeBits = 128;
				this.userMemorySizeBits = 8192;
				this.supportsQt = true;
				return;
			case MonzaR6:
				this.modelName = TagModelName.MonzaR6;
				this.epcSizeBits = 96;
				this.userMemorySizeBits = 0;
				this.supportsQt = false;
				return;

			case MonzaR6_P:
				this.modelName = TagModelName.MonzaR6_P;
				this.epcSizeBits = 0;
				this.userMemorySizeBits = 0;
				this.supportsQt = false;
				return;
			case MonzaS6_C:
				this.modelName = TagModelName.MonzaS6_C;
				this.epcSizeBits = 96;
				this.userMemorySizeBits = 32;
				this.supportsQt = false;
				return;
			case MonzaR6_A:
				this.modelName = TagModelName.MonzaR6_A;
				this.epcSizeBits = 96;
				this.userMemorySizeBits = 0;
				this.supportsQt = false;
				return;
			case MonzaM730:
				this.modelName = TagModelName.MonzaM730;
				this.epcSizeBits = 128;
				this.userMemorySizeBits = 0;
				this.supportsQt = false;
				return;
			case MonzaM750:
				this.modelName = TagModelName.MonzaM750;
				this.epcSizeBits = 96;
				this.userMemorySizeBits = 32;
				this.supportsQt = false;
				return;
			}
			this.modelName = TagModelName.Other;
			this.epcSizeBits = 0;
			this.userMemorySizeBits = 0;
			this.supportsQt = false;
		}
	}

	private void SetDefaults() {
		this.modelName = TagModelName.Other;
		this.epcSizeBits = 0;
		this.userMemorySizeBits = 0;
		this.supportsQt = false;
	}

	public TagModelName getModelName() {
		return this.modelName;
	}

	public short getUserMemorySizeBits() {
		return this.userMemorySizeBits;
	}

	public short getEpcSizeBits() {
		return this.epcSizeBits;
	}

	public boolean isSupportsQt() {
		return this.supportsQt;
	}
}
