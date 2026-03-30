package main.java.zescon.settings.filter;

import java.util.ArrayList;
import java.util.List;

public class FilterSettings {
	private TagFilterMode Mode = TagFilterMode.None;
	private TagFilter TagFilter1 = new TagFilter();
	private TagFilter TagFilter2 = new TagFilter();

	private Boolean TagFilterVerificationMode = null;
	private List<TagSelectFilter> tagSelectFilterList = new ArrayList<>();

	public TagFilterMode getMode() {
		return this.Mode;
	}

	public void setMode(TagFilterMode mode) {
		this.Mode = mode;
	}

	public TagFilter getTagFilter1() {
		return this.TagFilter1;
	}

	public void setTagFilter1(TagFilter tagFilter1) {
		this.TagFilter1 = tagFilter1;
	}

	public TagFilter getTagFilter2() {
		return this.TagFilter2;
	}

	public void setTagFilter2(TagFilter tagFilter2) {
		this.TagFilter2 = tagFilter2;
	}

	public Boolean getTagFilterVerificationMode() {
		return this.TagFilterVerificationMode;
	}

	public void setTagFilterVerificationMode(Boolean backupHardwareFilteringStatus) {
		this.TagFilterVerificationMode = backupHardwareFilteringStatus;
	}

	public List<TagSelectFilter> getTagSelectFilterList() {
		return this.tagSelectFilterList;
	}

	public void setTagSelectFilterList(List<TagSelectFilter> tagSelectFilterList) {
		this.tagSelectFilterList = tagSelectFilterList;
	}
}
