package main.java.zescon.listener;

import main.java.zescon.LLRPDriver;
import main.java.zescon.inventory.TagReport;

public interface TagReportListener {
	void onTagReported(LLRPDriver paramImpinjReader, TagReport paramTagReport);
}
