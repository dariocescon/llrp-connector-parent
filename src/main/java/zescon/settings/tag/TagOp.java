package main.java.zescon.settings.tag;

public class TagOp {
	private static short lastId = 0;
	public short Id;

	public TagOp() {
		setDefaults();
	}

	private void autoAssignId() {
		synchronized (this) {

			if (lastId == Short.MAX_VALUE) {
				lastId = 1;
			} else {
				lastId = (short) (lastId + 1);
			}

			this.Id = lastId;
		}
	}

	private void setDefaults() {
		autoAssignId();
	}
}
