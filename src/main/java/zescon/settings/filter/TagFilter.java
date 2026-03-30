package main.java.zescon.settings.filter;

import main.java.zescon.settings.tag.MemoryBank;

public class TagFilter {
	private String TagMask;
	private int BitPointer;
	private long BitCount;
	private MemoryBank MemoryBank;
	private TagFilterOp FilterOp;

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

	public TagFilterOp getFilterOp() {
		return this.FilterOp;
	}

	public void setFilterOp(TagFilterOp filterOp) {
		this.FilterOp = filterOp;
	}
}
