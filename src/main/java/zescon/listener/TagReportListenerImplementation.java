package main.java.zescon.listener;

import java.util.List;

import main.java.zescon.LLRPDriver;
import main.java.zescon.inventory.Tag;
import main.java.zescon.inventory.TagReport;

public class TagReportListenerImplementation implements TagReportListener {

    @Override
    public void onTagReported(LLRPDriver reader, TagReport report) {
        List<Tag> tags = report.getTags();

        for (Tag t : tags) {
            String tagOutput = " EPC: " + t.getEpc().toString();

            if ((reader.getName() != null) && !reader.getName().isEmpty()) {
                tagOutput += " Reader_name: " + reader.getName();
            } else {
                tagOutput += " Reader_ip: " + reader.getAddress();
            }

            if (t.isAntennaPortNumberPresent()) {
                tagOutput += " antenna: " + t.getAntennaPortNumber();
            }

            if (t.isFirstSeenTimePresent()) {
                tagOutput += " first: " + t.getFirstSeenTime();
            }

            if (t.isLastSeenTimePresent()) {
                tagOutput += " last: " + t.getLastSeenTime();
            }

            if (t.isSeenCountPresent()) {
                tagOutput += " count: " + t.getTagSeenCount();
            }

            if (t.isRfDopplerFrequencyPresent()) {
                tagOutput += " doppler: " + t.getRfDopplerFrequency();
            }

            if (t.isPeakRssiInDbmPresent()) {
                tagOutput += " peak_rssi: " + t.getPeakRssiInDbm();
            }

            if (t.isChannelInMhzPresent()) {
                tagOutput += " chan_MHz: " + t.getChannelInMhz();
            }

            if (t.isRfPhaseAnglePresent()) {
                tagOutput += " phase angle: " + t.getPhaseAngleInRadians();
            }

            if (t.isTxPowerPresent()) {
                tagOutput += " Transmit Power: " + t.getTxPower();
            }

            if (t.isXpcWordsPresent()) {
                tagOutput += "\n XPC Words: " + t.getXpc().toString();

                tagOutput += " XPC Words count: " + (t.getXpc().getCountBytes() / 2);
            }

            System.out.println(tagOutput);
        }
    }
}
