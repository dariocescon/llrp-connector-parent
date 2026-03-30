package main.java.zescon.inventory;


public class TagOpResult {
	private Tag tag = new Tag();

	private short opId;

	private int sequenceId;

	public Tag getTag() {
		return this.tag;
	}

	protected void setTag(Tag tag) {
		this.tag = tag;
	}

	public short getOpId() {
		return this.opId;
	}

	protected void setOpId(short opId) {
		this.opId = opId;
	}

	public int getSequenceId() {
		return this.sequenceId;
	}

	protected void setSequenceId(int sequenceId) {
		this.sequenceId = sequenceId;
	}
 }


