package zescon.handlers;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

import net.enilink.llrp4j.types.LlrpMessage;

import zescon.LLRPDriver;

public class KeepAliveHandler extends Thread {
	final BlockingQueue<LlrpMessage> keepalives = new LinkedBlockingQueue<>();

	LLRPDriver reader;

	public KeepAliveHandler(LLRPDriver reader) {
		setName("AsyncKeepAliveHandler");
		setDaemon(true);

		setPriority(getPriority() + 1);
		this.reader = reader;
	}

	public void run() {
		while (!Thread.currentThread().isInterrupted()) {
			try {
				LlrpMessage m = this.keepalives.take();
				this.reader.doMessageReceived(m);
			} catch (InterruptedException ex) {
				Thread.currentThread().interrupt();
			} catch (Exception ex) {
				Thread.UncaughtExceptionHandler h = Thread.getDefaultUncaughtExceptionHandler();
				if (h != null) {
					h.uncaughtException(this, ex);
				}
			}
		}
	}

	public void add(LlrpMessage l) {
		this.keepalives.add(l);
	}
}
