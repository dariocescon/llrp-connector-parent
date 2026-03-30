package main.java.zescon;

import java.util.Timer;
import java.util.TimerTask;

import main.java.zescon.listener.KeepaliveTimeoutListener;

public class KeepaliveTimer {
	private long delayMsec;
	private Timer keepaliveTimer;
	private KeepaliveTimeoutListener timeoutListener;
	private TimerTask keepaliveTimerTask;

	public void setInterval(long delayMsec) {
		this.delayMsec = delayMsec;
	}

	protected void setKeepaliveTimeoutListener(KeepaliveTimeoutListener k) {
		this.timeoutListener = k;
	}

	private boolean isEnabled = false;

	public void start() {
		this.keepaliveTimerTask = new TimerTask() {
			public void run() {
				if (KeepaliveTimer.this.timeoutListener != null && KeepaliveTimer.this.isEnabled) {
					KeepaliveTimer.this.timeoutListener.onKeepaliveTimeout();
				}
			}
		};
		this.keepaliveTimer = new Timer();
		this.keepaliveTimer.schedule(this.keepaliveTimerTask, this.delayMsec);
		this.isEnabled = true;
	}

	public void stop() {
		this.isEnabled = false;
		if (null != this.keepaliveTimer) {
			this.keepaliveTimer.cancel();
			this.keepaliveTimer = null;
		}

		if (null != this.keepaliveTimerTask) {
			this.keepaliveTimerTask.cancel();
			this.keepaliveTimerTask = null;
		}
	}
}
