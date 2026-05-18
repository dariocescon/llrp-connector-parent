package zescon.listener;

import zescon.LLRPDriver;

public interface KeepaliveListener {
	void onKeepalive(LLRPDriver driver, KeepaliveEvent paramKeepaliveEvent);
}
