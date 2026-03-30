package zescon.handlers;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

import net.enilink.llrp4j.types.LlrpMessage;

import zescon.LLRPDriver;

public class MessageHandler extends Thread {
	final BlockingQueue<LlrpMessage> messages = new LinkedBlockingQueue<>();

	LLRPDriver reader;

	public MessageHandler(LLRPDriver reader) {
		setName("AsyncMessageHandler");
		setDaemon(true);
		this.reader = reader;
	}

	public void run() {
		while (!Thread.currentThread().isInterrupted()) {
			try {
				LlrpMessage m = this.messages.take();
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
		this.messages.add(l);
	}
}
