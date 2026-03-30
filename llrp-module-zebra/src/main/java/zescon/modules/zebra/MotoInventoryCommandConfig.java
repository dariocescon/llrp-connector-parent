package zescon.modules.zebra;

import net.enilink.llrp4j.annotations.LlrpCustomParameterType;
import net.enilink.llrp4j.annotations.LlrpField;
import net.enilink.llrp4j.annotations.LlrpNamespace;

/**
 * Zebra custom parameter: Combined inventory command configuration.
 *
 * This is the top-level Zebra custom parameter that wraps the
 * dwell time and AB flip settings into a single Custom element
 * within the C1G2InventoryCommand.
 *
 * In the original ADDROSPEC.java, this was encoded as:
 *   <llrp:Custom>
 *     <llrp:VendorIdentifier>161</llrp:VendorIdentifier>
 *     <llrp:ParameterSubtype>703</llrp:ParameterSubtype>
 *     <llrp:Data>03ff000f000000a1000002c000{dwellTime}03ff000e000000a1000002c6{abFlip}000</llrp:Data>
 *   </llrp:Custom>
 *
 * This class provides a structured, type-safe representation.
 */
@LlrpCustomParameterType(vendor = ZebraModule.VENDOR_ID, subType = 703)
@LlrpNamespace(ZebraModule.NAMESPACE_URI)
public class MotoInventoryCommandConfig {

    @LlrpField(type = "u16")
    private int antennaDwellTimeMs;

    @LlrpField(type = "u8")
    private int abFlipAndSlAllFlags;

    public MotoInventoryCommandConfig() {
    }

    /**
     * Creates a Zebra inventory command config.
     *
     * @param dwellTimeMs antenna dwell time in milliseconds (0 = max/65535)
     * @param abFlipEnabled true to enable A/B state alternation
     */
    public MotoInventoryCommandConfig(int dwellTimeMs, boolean abFlipEnabled) {
        this.antennaDwellTimeMs = (dwellTimeMs == 0) ? 65535 : dwellTimeMs;
        // Encode: bit3=SLALL(always 1), bit2=ABflip
        this.abFlipAndSlAllFlags = abFlipEnabled ? 0x0C : 0x08;
    }

    public int getAntennaDwellTimeMs() {
        return antennaDwellTimeMs;
    }

    public void setAntennaDwellTimeMs(int antennaDwellTimeMs) {
        this.antennaDwellTimeMs = (antennaDwellTimeMs == 0) ? 65535 : antennaDwellTimeMs;
    }

    public boolean isAbFlipEnabled() {
        return (abFlipAndSlAllFlags & 0x04) != 0;
    }

    public void setAbFlipEnabled(boolean enabled) {
        if (enabled) {
            this.abFlipAndSlAllFlags |= 0x04;
        } else {
            this.abFlipAndSlAllFlags &= ~0x04;
        }
    }

    public boolean isSlAllEnabled() {
        return (abFlipAndSlAllFlags & 0x08) != 0;
    }

    /**
     * Returns the raw hex Data field compatible with the old ADDROSPEC format.
     * Useful for debugging or backward compatibility verification.
     */
    public String toLegacyHexData() {
        String dwellHex = String.format("%04x", antennaDwellTimeMs);
        String flagsHex = Integer.toHexString(abFlipAndSlAllFlags);
        return "03ff000f000000a1000002c000" + dwellHex
             + "03ff000e000000a1000002c6" + flagsHex + "000";
    }

    @Override
    public String toString() {
        return "MotoInventoryCommandConfig{dwellTimeMs=" + antennaDwellTimeMs
                + ", abFlip=" + isAbFlipEnabled()
                + ", slAll=" + isSlAllEnabled() + "}";
    }
}
