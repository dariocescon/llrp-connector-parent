package main.java.zescon.settings.filter;

public enum TagFilterMode {
	None(0),

	OnlyFilter1(1),

	OnlyFilter2(2),

	Filter1AndFilter2(3),

	Filter1OrFilter2(4),

	UseTagSelectFilters(5);

	private final int value;

	TagFilterMode(int value) {
		this.value = value;
	}

	public int getValue() {
		return this.value;
	}
}
