package main.java.zescon.settings.tag;

public class TagReadOp extends TagOp {
	private TagData _accessPassword = new TagData();

	private MemoryBank memoryBank;

	private short wordPointer;

	private short wordCount;

	public TagData getAccessPassword() {
		return this._accessPassword;
	}

	public void setAccessPassword(TagData accessPassword) {
		if (accessPassword != null) {
			this._accessPassword = accessPassword;
		}
	}

	public MemoryBank getMemoryBank() {
		return this.memoryBank;
	}

	public void setMemoryBank(MemoryBank memoryBank) {
		this.memoryBank = memoryBank;
	}

	public short getWordPointer() {
		return this.wordPointer;
	}

	public void setWordPointer(short wordPointer) {
		this.wordPointer = wordPointer;
	}

	public short getWordCount() {
		return this.wordCount;
	}

	public void setWordCount(short wordCount) {
		this.wordCount = wordCount;
	}
}
