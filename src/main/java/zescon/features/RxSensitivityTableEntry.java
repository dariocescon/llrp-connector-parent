package main.java.zescon.features;

import org.llrp.ltk.types.UnsignedShort;

public class RxSensitivityTableEntry {
	public UnsignedShort Index;
	public double Dbm;

	public RxSensitivityTableEntry() {
	}

	public RxSensitivityTableEntry(RxSensitivityTableEntry rxSensitivityTableEntry) {
		if (rxSensitivityTableEntry != null) {
			this.Index = (rxSensitivityTableEntry.Index != null)
					? new UnsignedShort(rxSensitivityTableEntry.Index.toShort())
					: null;
			this.Dbm = rxSensitivityTableEntry.Dbm;
		}
	}
 }
