package zescon.modules.kathrein;

/**
 * Kathrein-specific reader defaults and behavioral configuration.
 *
 * This class encapsulates the vendor-specific default values and
 * behavioral differences for Kathrein ARU/RRU RFID readers.
 *
 * Unlike Zebra which uses LLRP custom parameters extensively,
 * Kathrein's differences are primarily in default configuration values
 * and operational constraints.
 */
public class KathreinReaderDefaults {

    /** Default RF mode identifier for Kathrein readers */
    public static final int RF_MODE_IDENTIFIER = 8;

    /** Default antenna session */
    public static final int SESSION = 1;

    /** Default tag population estimate */
    public static final int TAG_POPULATION = 100;

    /** Default tag transit time in ms */
    public static final int TAG_TRANSIT_TIME = 200;

    /** Default inventory target */
    public static final String INVENTORY_TARGET = "State_A";

    /** Default inventory selected flag */
    public static final String INVENTORY_SELECTED_FLAG = "Not_SL";

    /** Default receive sensitivity table index */
    public static final int RX_SENSITIVITY_INDEX = 1;

    /**
     * Kathrein requires DISABLE_ROSPEC with specific ROSpecID.
     * Using ALL_ROSPECS (0) may fail on Kathrein hardware.
     */
    public static final boolean REQUIRES_SPECIFIC_ROSPEC_ID_FOR_DISABLE = true;

    /**
     * Kathrein requires stopping the reading before querying reader config.
     * (Per Sebastian at Kathrein: this is the correct behavior)
     */
    public static final boolean STOP_READING_BEFORE_CONFIG_QUERY = true;

    /**
     * Thread sleep time after reachability test to free the port (ms).
     */
    public static final long REACHABLE_TEST_SLEEP_MS = 1500L;

    private KathreinReaderDefaults() {
        // utility class
    }
}
