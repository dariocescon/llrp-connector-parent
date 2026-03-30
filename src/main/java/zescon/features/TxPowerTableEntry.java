package main.java.zescon.features;

import org.llrp.ltk.types.UnsignedShort;

public class TxPowerTableEntry {
	public UnsignedShort Index;
	public double Dbm;

	public TxPowerTableEntry() {
	}

	public TxPowerTableEntry(TxPowerTableEntry txPowerTableEntry) {
		if (txPowerTableEntry != null) {
			this.Index = (txPowerTableEntry.Index != null) ? new UnsignedShort(txPowerTableEntry.Index.toShort())
					: null;
			this.Dbm = txPowerTableEntry.Dbm;
		}
	}
}
