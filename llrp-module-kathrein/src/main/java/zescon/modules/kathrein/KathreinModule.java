package zescon.modules.kathrein;

import net.enilink.llrp4j.Module;

/**
 * LLRP4J Module for Kathrein RFID readers (ARU, RRU series).
 *
 * Kathrein readers primarily use standard LLRP with minimal custom extensions.
 * Key behavioral differences from other vendors:
 *
 * - Default RF Mode: 8 (vs 0 for generic, 21 for Zebra)
 * - DISABLE_ROSPEC must use specific ROSpecID (not ALL_ROSPECS=0)
 * - Default antenna receive sensitivity index: 1
 * - Recommended thread sleep in reachability test: 1500ms
 * - When querying reader config, reading MUST be stopped first
 *
 * This module registers Kathrein-specific custom parameters.
 * For now, Kathrein uses mostly standard LLRP, so the module is minimal.
 * It serves as the extension point for future Kathrein-specific features.
 */
public class KathreinModule {

    /**
     * Kathrein vendor ID in LLRP.
     * TODO: Verify against actual Kathrein reader capabilities response.
     * Kathrein Solutions GmbH was formerly part of Kathrein-Werke KG.
     */
    public static final int VENDOR_ID = 25901;

    public static final String NAMESPACE_URI = "http://www.kathrein-solutions.com/llrp/extensions";
    public static final String NAMESPACE_PREFIX = "kathrein";

    /** Default RF mode for Kathrein ARU/RRU readers */
    public static final int DEFAULT_RF_MODE = 8;

    /** Default antenna receive sensitivity index */
    public static final int DEFAULT_RX_SENSITIVITY_INDEX = 1;

    /** Recommended sleep time after reachability test (ms) */
    public static final long DEFAULT_REACHABLE_SLEEP_MS = 1500L;

    private static final Module INSTANCE = createModule();

    private static Module createModule() {
        Module module = new Module();
        module.addNamespace(NAMESPACE_PREFIX, NAMESPACE_URI);

        // Register Kathrein custom parameter classes here as needed.
        // Currently Kathrein uses standard LLRP; add classes as
        // custom extensions are identified from hardware testing.
        module.addClasses(
            KathreinReaderDefaults.class
        );

        return module;
    }

    /**
     * Returns the singleton Kathrein module instance.
     * Called via reflection by ManufacturerDetector.
     */
    public static Module getInstance() {
        return INSTANCE;
    }
}
