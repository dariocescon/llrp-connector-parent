package zescon.modules.zebra;

import net.enilink.llrp4j.annotations.LlrpCustomParameterType;
import net.enilink.llrp4j.annotations.LlrpField;
import net.enilink.llrp4j.annotations.LlrpNamespace;

/**
 * Zebra custom parameter: AB Flip Configuration.
 *
 * Controls the inventory target state alternation (A/B flip) behavior.
 * When enabled, the reader alternates between State A and State B
 * during inventory rounds, improving tag read reliability.
 *
 * Derived from the old ADDROSPEC.java hex block:
 *   VendorIdentifier=161, ParameterSubtype=710
 *   Data prefix: 03ff000e000000a1000002c6{flipConfigHex}000
 *
 * Encoding:
 *   0x8 (binary 1000) = AB flip DISABLED, SLALL enabled
 *   0xC (binary 1100) = AB flip ENABLED, SLALL enabled
 */
@LlrpCustomParameterType(vendor = ZebraModule.VENDOR_ID, subType = 710)
@LlrpNamespace(ZebraModule.NAMESPACE_URI)
public class MotoABFlipConfig {

    /** AB flip enabled flag */
    @LlrpField(type = "u1")
    private boolean abFlipEnabled;

    /** SLALL (Select All) enabled flag - typically always true */
    @LlrpField(type = "u1")
    private boolean slAllEnabled;

    public MotoABFlipConfig() {
        this.slAllEnabled = true;
    }

    public MotoABFlipConfig(boolean abFlipEnabled) {
        this.abFlipEnabled = abFlipEnabled;
        this.slAllEnabled = true;
    }

    public boolean isAbFlipEnabled() {
        return abFlipEnabled;
    }

    public void setAbFlipEnabled(boolean abFlipEnabled) {
        this.abFlipEnabled = abFlipEnabled;
    }

    public boolean isSlAllEnabled() {
        return slAllEnabled;
    }

    public void setSlAllEnabled(boolean slAllEnabled) {
        this.slAllEnabled = slAllEnabled;
    }

    /**
     * Returns the configuration as hex nibble for compatibility with
     * the old ADDROSPEC hex injection format.
     *
     * @return "c" if AB flip enabled + SLALL, "8" if only SLALL
     */
    public String toHexNibble() {
        if (abFlipEnabled && slAllEnabled) return "c";  // 1100
        if (!abFlipEnabled && slAllEnabled) return "8";  // 1000
        if (abFlipEnabled && !slAllEnabled) return "4";  // 0100
        return "0";                                       // 0000
    }

    @Override
    public String toString() {
        return "MotoABFlipConfig{abFlipEnabled=" + abFlipEnabled
                + ", slAllEnabled=" + slAllEnabled + "}";
    }
}
