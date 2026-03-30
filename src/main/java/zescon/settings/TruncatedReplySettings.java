package main.java.zescon.settings;

public class TruncatedReplySettings {
	private boolean isEnabled = false;
	private boolean gen2v2TagsOnly = true;
	private byte epcLengthInWords = 0;
	private short bitPointer = 0;
	private String tagMask = "";

	public boolean getIsEnabled() {
		return this.isEnabled;
	}

	public void setIsEnabled(boolean isEnabled) {
		this.isEnabled = isEnabled;
	}

	public boolean getGen2v2TagsOnly() {
		return this.gen2v2TagsOnly;
	}

	public void setGen2v2TagsOnly(boolean gen2v2TagsOnly) {
		this.gen2v2TagsOnly = gen2v2TagsOnly;
	}

	public byte getEpcLengthInWords() {
		return this.epcLengthInWords;
	}

	public void setEpcLengthInWords(byte epcLengthInWords) {
		this.epcLengthInWords = epcLengthInWords;
	}

	public short getBitPointer() {
		return this.bitPointer;
	}

	public void setBitPointer(short bitPointer) {
		this.bitPointer = bitPointer;
	}

	public String getTagMask() {
		return this.tagMask;
	}

	public void setTagMask(String tagMask) {
		this.tagMask = tagMask;
	}
}
