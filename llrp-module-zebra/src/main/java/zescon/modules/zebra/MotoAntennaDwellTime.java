package zescon.modules.zebra;

import net.enilink.llrp4j.annotations.LlrpCustomParameterType;
import net.enilink.llrp4j.annotations.LlrpField;
import net.enilink.llrp4j.annotations.LlrpNamespace;

/**
 * Zebra custom parameter: Antenna Dwell Time.
 *
 * Controls how long the reader dwells on each antenna port before
 * switching to the next enabled antenna.
 *
 * Derived from the old ADDROSPEC.java hex block:
 *   VendorIdentifier=161, ParameterSubtype=703
 *   Data prefix: 03ff000f000000a1000002c000{dwellTimeHex}
 *
 * The dwell time is specified in milliseconds.
 * A value of 0 means maximum dwell time (0xFFFF = 65535 ms).
 */
@LlrpCustomParameterType(vendor = ZebraModule.VENDOR_ID, subType = 703)
@LlrpNamespace(ZebraModule.NAMESPACE_URI)
public class MotoAntennaDwellTime {

    @LlrpField(type = "u16")
    private int dwellTimeMs;

    public MotoAntennaDwellTime() {
    }

    public MotoAntennaDwellTime(int dwellTimeMs) {
        this.dwellTimeMs = (dwellTimeMs == 0) ? 65535 : dwellTimeMs;
    }

    public int getDwellTimeMs() {
        return dwellTimeMs;
    }

    public void setDwellTimeMs(int dwellTimeMs) {
        this.dwellTimeMs = (dwellTimeMs == 0) ? 65535 : dwellTimeMs;
    }

    /**
     * Returns the dwell time as a 4-char hex string (zero-padded).
     * Compatible with the old ADDROSPEC hex injection format.
     */
    public String toHexString() {
        return String.format("%04x", dwellTimeMs);
    }

    @Override
    public String toString() {
        return "MotoAntennaDwellTime{dwellTimeMs=" + dwellTimeMs + "}";
    }
}
