package zescon.listener;

import zescon.LLRPDriver;
import zescon.inventory.TagReport;

public interface TagReportListener {
	void onTagReported(LLRPDriver paramImpinjReader, TagReport paramTagReport);
}
