package main.java.zescon.inventory;

import java.util.ArrayList;
import java.util.List;

public class TagOpReport {
	private List<TagOpResult> results = new ArrayList<>();

	public List<TagOpResult> getResults() {
		return this.results;
	}

	protected void setResults(List<TagOpResult> results) {
		this.results = results;
	}

	protected void addResult(TagOpResult result) {
		this.results.add(result);
	}

	protected void removeResult(int index) {
		this.results.remove(index);
	}
}