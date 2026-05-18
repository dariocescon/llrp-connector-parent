package zescon;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.enilink.llrp4j.Module;

/**
 * Detects the RFID reader manufacturer from LLRP capabilities response
 * and loads the corresponding LLRP4J vendor module.
 *
 * Vendor IDs are assigned by GS1/EPCglobal and returned in
 * GeneralDeviceCapabilities.DeviceManufacturerName.
 */
public class ManufacturerDetector {

    private static final Logger logger = LoggerFactory.getLogger(ManufacturerDetector.class);

    /** Zebra/Motorola Solutions LLRP vendor ID */
    public static final int VENDOR_ZEBRA = 161;

    /** Impinj LLRP vendor ID */
    public static final int VENDOR_IMPINJ = 25882;

    /**
     * Kathrein Solutions vendor ID.
     * Note: Kathrein was acquired by Ericsson (antenna division) but the RFID
     * division (now Kathrein Solutions) uses this ID. Verify against actual
     * reader capabilities response.
     */
    public static final int VENDOR_KATHREIN = 25901; // TODO: verify with real hardware

    public enum Manufacturer {
        ZEBRA("Zebra Technologies"),
        IMPINJ("Impinj"),
        KATHREIN("Kathrein Solutions"),
        GENERIC("Generic LLRP");

        private final String displayName;

        Manufacturer(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    /**
     * Detects the manufacturer from the LLRP DeviceManufacturerName field.
     *
     * @param deviceManufacturerName the vendor ID from GeneralDeviceCapabilities
     * @return the detected Manufacturer enum value
     */
    public static Manufacturer detect(int deviceManufacturerName) {
        switch (deviceManufacturerName) {
            case VENDOR_ZEBRA:
                logger.info("Detected manufacturer: Zebra (vendor ID {})", deviceManufacturerName);
                return Manufacturer.ZEBRA;
            case VENDOR_IMPINJ:
                logger.info("Detected manufacturer: Impinj (vendor ID {})", deviceManufacturerName);
                return Manufacturer.IMPINJ;
            case VENDOR_KATHREIN:
                logger.info("Detected manufacturer: Kathrein (vendor ID {})", deviceManufacturerName);
                return Manufacturer.KATHREIN;
            default:
                logger.warn("Unknown manufacturer vendor ID: {}. Using generic LLRP.", deviceManufacturerName);
                return Manufacturer.GENERIC;
        }
    }

    /**
     * Loads the LLRP4J Module for the detected manufacturer.
     * Modules are loaded via reflection to avoid hard dependencies on
     * vendor-specific JARs (they may not be on the classpath).
     *
     * @param manufacturer the detected manufacturer
     * @return a Module with vendor-specific classes, or an empty Module for GENERIC
     */
    public static Module loadVendorModule(Manufacturer manufacturer) {
        String moduleClassName;
        switch (manufacturer) {
            case ZEBRA:
                moduleClassName = "zescon.modules.zebra.ZebraModule";
                break;
            case KATHREIN:
                moduleClassName = "zescon.modules.kathrein.KathreinModule";
                break;
            case IMPINJ:
                // Impinj module could use llrp4j-impinj-module directly
                // For now, return empty module (standard LLRP is sufficient)
                moduleClassName = null;
                break;
            default:
                moduleClassName = null;
                break;
        }

        if (moduleClassName != null) {
            try {
                Class<?> moduleClass = Class.forName(moduleClassName);
                Object instance = moduleClass.getMethod("getInstance").invoke(null);
                if (instance instanceof Module) {
                    logger.info("Loaded vendor module: {}", moduleClassName);
                    return (Module) instance;
                }
            } catch (ClassNotFoundException e) {
                logger.warn("Vendor module {} not found on classpath. Using standard LLRP only.", moduleClassName);
            } catch (Exception e) {
                logger.error("Failed to load vendor module {}: {}", moduleClassName, e.getMessage());
            }
        }

        return new Module(); // empty module
    }
}
