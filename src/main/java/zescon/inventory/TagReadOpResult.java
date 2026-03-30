package main.java.zescon.inventory;

import main.java.zescon.settings.tag.TagData;

public class TagReadOpResult extends TagOpResult {
	private ReadResultStatus result;
	private TagData data = new TagData();

	public ReadResultStatus getResult() {
		return this.result;
	}

	protected void setResult(ReadResultStatus result) {
		this.result = result;
	}

	public TagData getData() {
		return this.data;
	}

	protected void setData(TagData data) {
		this.data = data;
	}
}
