package zescon.app;

import java.util.Scanner;

import net.enilink.llrp4j.LlrpContext;
import net.enilink.llrp4j.Module;
import net.enilink.llrp4j.net.LlrpClient;
import org.llrp.messages.GET_READER_CAPABILITIES;
import org.llrp.messages.GET_READER_CAPABILITIES_RESPONSE;
import org.llrp.modules.LlrpModule;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import zescon.ManufacturerDetector;
import zescon.ManufacturerDetector.Manufacturer;

/**
 * Main application entry point.
 *
 * Demonstrates the LLRP4J-based connector with automatic
 * vendor module detection and loading.
 *
 * Usage flow:
 * 1. Connect to reader with standard LLRP module
 * 2. Query capabilities to detect manufacturer
 * 3. Load vendor-specific module
 * 4. Re-create context with vendor module
 * 5. Configure and start reading
 */
public class Main {

    private static final Logger logger = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) throws Exception {
        String host = args.length > 0 ? args[0] : "FX9600FAD847";
        int port = args.length > 1 ? Integer.parseInt(args[1]) : 5084;
        int timeout = args.length > 2 ? Integer.parseInt(args[2]) : 5000;

        logger.info("Connecting to reader at {}:{}", host, port);

        // Phase 1: Connect with standard LLRP module to detect manufacturer
        Module llrpStandard = LlrpModule.getInstance();
        LlrpContext initialContext = LlrpContext.create(llrpStandard);

        try (LlrpClient client = LlrpClient.create(initialContext, host, port, timeout)) {

            // Phase 2: Get capabilities and detect manufacturer
            GET_READER_CAPABILITIES getCaps = new GET_READER_CAPABILITIES();
            // RequestedData = 0 means All capabilities
            GET_READER_CAPABILITIES_RESPONSE capsResponse =
                (GET_READER_CAPABILITIES_RESPONSE) client.transact(getCaps);

            int vendorId = capsResponse.getGeneralDeviceCapabilities()
                    .getDeviceManufacturerName();
            Manufacturer manufacturer = ManufacturerDetector.detect(vendorId);
            logger.info("Detected: {} (vendor ID: {})", manufacturer.getDisplayName(), vendorId);

            // Phase 3: Load vendor module and create enriched context
            Module vendorModule = ManufacturerDetector.loadVendorModule(manufacturer);
            LlrpContext enrichedContext = LlrpContext.create(llrpStandard, vendorModule);

            logger.info("LLRP context initialized with {} classes",
                    enrichedContext.getClasses().size());

            // Phase 4: Use enriched context for all subsequent operations
            // TODO: Create LLRPDriver with enrichedContext, configure, start reading
            // LLRPDriver driver = new LLRPDriver(enrichedContext, host, port, timeout);
            // driver.configure(config);
            // driver.start();

            logger.info("Press Enter to disconnect...");
            new Scanner(System.in).nextLine();

        }

        logger.info("Disconnected.");
    }
}
