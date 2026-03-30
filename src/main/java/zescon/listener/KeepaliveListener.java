package main.java.zescon.listener;

import main.java.zescon.LLRPDriver;

public interface KeepaliveListener {
	void onKeepalive(LLRPDriver driver, KeepaliveEvent paramKeepaliveEvent);
}
