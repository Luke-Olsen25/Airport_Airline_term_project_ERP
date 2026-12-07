package erp.AircraftManagement;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * Adapter Pattern: Adaptee Implementation
 * Encapsulates all low-level reading and pipe-delimited ('|') parsing of scheduled_flights.txt.
 * Its incompatible return type (List<String>) is adapted by ScheduledFlightFileAdapter.
 */
public class FlightScheduleFileReader implements IFlightScheduleReader {
    private static final String DEFAULT_FLIGHTS_FILE = "src/data/scheduled_flights.txt";
    private static final int FLIGHT_ID_INDEX = 0;
    private static final int TAIL_NUMBER_INDEX = 7;
    private static final int STATUS_INDEX = 11;

    private final Path flightsFile;

    public FlightScheduleFileReader() {
        this(DEFAULT_FLIGHTS_FILE);
    }

    public FlightScheduleFileReader(String flightsFilePath) {
        this.flightsFile = Paths.get(flightsFilePath);
    }

    @Override
    public List<String> findActiveFlightIds(String tailNumber) {
        List<String> activeFlights = new ArrayList<>();
        if (tailNumber == null || tailNumber.trim().isEmpty() || !Files.exists(flightsFile)) {
            return activeFlights;
        }

        try {
            for (String line : Files.readAllLines(flightsFile)) {
                if (line.isBlank()) {
                    continue;
                }

                // Pipe-delimited format details are isolated exclusively inside this Adaptee
                String[] data = line.split("\\|", -1);
                if (data.length <= STATUS_INDEX) {
                    continue;
                }

                String flightTail = data[TAIL_NUMBER_INDEX].trim();
                String status = data[STATUS_INDEX].trim();

                if (flightTail.equalsIgnoreCase(tailNumber.trim())
                        && (status.equalsIgnoreCase("Scheduled") || status.equalsIgnoreCase("In-Flight"))) {
                    activeFlights.add(data[FLIGHT_ID_INDEX].trim());
                }
            }
        } catch (NoSuchFileException e) {
            return activeFlights;
        } catch (IOException e) {
            System.out.println("Flight schedule read error: " + e.getMessage());
        }
        return activeFlights;
    }
}
