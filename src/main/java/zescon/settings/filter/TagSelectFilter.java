package main.java.zescon.settings.filter;

import main.java.zescon.settings.tag.MemoryBank;

public class TagSelectFilter {
	private String TagMask;
	private int BitPointer;
	private long BitCount;
	private MemoryBank MemoryBank;
	private TagFilterStateUnawareAction matchingAction;
	private TagFilterStateUnawareAction nonMatchingAction;

	public String getTagMask() {
		return this.TagMask;
	}

	public void setTagMask(String tagMask) {
		this.TagMask = tagMask;
	}

	public int getBitPointer() {
		return this.BitPointer;
	}

	public void setBitPointer(int bitPointer) {
		this.BitPointer = bitPointer;
	}

	public long getBitCount() {
		return this.BitCount;
	}

	public void setBitCount(long bitCount) {
		this.BitCount = bitCount;
	}

	public MemoryBank getMemoryBank() {
		return this.MemoryBank;
	}

	public void setMemoryBank(MemoryBank memoryBank) {
		this.MemoryBank = memoryBank;
	}

	public TagFilterStateUnawareAction getMatchingAction() {
		return this.matchingAction;
	}

	public void setMatchingAction(TagFilterStateUnawareAction matchingAction) {
		this.matchingAction = matchingAction;
	}

	public TagFilterStateUnawareAction getNonMatchingAction() {
		return this.nonMatchingAction;
	}

	public void setNonMatchingAction(TagFilterStateUnawareAction nonMatchingAction) {
		this.nonMatchingAction = nonMatchingAction;
	}
}
