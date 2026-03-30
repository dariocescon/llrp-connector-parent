package zescon.modules.zebra;

import net.enilink.llrp4j.Module;

/**
 * LLRP4J Module for Zebra RFID readers (FX9600, FX7500, ATR7000, FXR90).
 *
 * Registers all Zebra/Motorola LLRP custom parameters and messages
 * with the LLRP4J context, enabling type-safe access to vendor-specific
 * features like antenna dwell time, AB flip configuration, and autonomous mode.
 *
 * Zebra LLRP Vendor ID: 161 (Motorola Solutions / Zebra Technologies)
 */
public class ZebraModule {

    public static final int VENDOR_ID = 161;

    public static final String NAMESPACE_URI = "http://www.zebra.com/llrp/extensions";
    public static final String NAMESPACE_PREFIX = "zebra";

    private static final Module INSTANCE = createModule();

    private static Module createModule() {
        Module module = new Module();
        module.addNamespace(NAMESPACE_PREFIX, NAMESPACE_URI);

        // Register all Zebra custom parameter/message classes
        module.addClasses(
            MotoAntennaDwellTime.class,
            MotoABFlipConfig.class,
            MotoInventoryCommandConfig.class
        );

        return module;
    }

    /**
     * Returns the singleton Zebra module instance.
     * Called via reflection by ManufacturerDetector.
     */
    public static Module getInstance() {
        return INSTANCE;
    }
}
