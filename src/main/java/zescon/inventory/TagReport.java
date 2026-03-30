package main.java.zescon.inventory;

import java.util.ArrayList;
import java.util.List;

public class TagReport {
	private List<Tag> tags = new ArrayList<>();

	public List<Tag> getTags() {
		return this.tags;
	}

	protected void setTags(List<Tag> tags) {
		this.tags = tags;
	}

	public void addTag(Tag tag) {
		this.tags.add(tag);
	}

	public void removeTag(int index) {
		this.tags.remove(index);
	}
}
