package erp.FlightManagement;

import java.io.IOException;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.nio.charset.StandardCharsets;

public class FlightFileRepository {
    private final Path filePath = FileSystems.getDefault().getPath("src/data", "scheduled_flights.txt");

    public void save(Flight flight) throws IOException {
        String record = String.join("|",
                flight.getFlightId(),
                flight.getFlightNumber(),
                flight.getAirline(),
                flight.getOrigin(),
                flight.getDestination(),
                flight.getDepartureTime().toString(),
                flight.getArrivalTime().toString(),
                flight.getAircraftTailNumber(),
                flight.getGate().getGateId(),
                flight.getGate().getAirport(),
                flight.getGate().getTerminal(),
                flight.getStatus());

        Files.writeString(
                filePath,
                record + System.lineSeparator(),
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND);
    }

    public List<Flight> findAll() throws IOException {
        List<Flight> flights = new ArrayList<>();

        if (!Files.exists(filePath)) {
            return flights;
        }

        List<String> records = Files.readAllLines(filePath);

        for (String record : records) {
            String[] fields = record.split("\\|", -1);

            if (fields.length != 12) {
                continue;
            }

            Gate gate = new Gate(
                    fields[8],
                    fields[9],
                    fields[10]);

            FlightBuilder builder = new FlightBuilder();

            builder.setFlightId(fields[0]);
            builder.setFlightNumber(fields[1]);
            builder.setAirline(fields[2]);
            builder.setOrigin(fields[3]);
            builder.setDestination(fields[4]);
            builder.setDepartureTime(LocalDateTime.parse(fields[5]));
            builder.setArrivalTime(LocalDateTime.parse(fields[6]));
            builder.setAircraftTailNumber(fields[7]);
            builder.setGate(gate);
            builder.setStatus(fields[11]);

            Flight flight = builder.getResult();

            flights.add(flight);
        }

        return flights;
    }

    public void update(Flight updatedFlight) throws IOException {
        List<Flight> flights = findAll();

        boolean found = false;

        for (int i = 0; i < flights.size(); i++) {
            if (flights.get(i).getFlightId()
                    .equalsIgnoreCase(updatedFlight.getFlightId())) {

                flights.set(i, updatedFlight);
                found = true;
                break;
            }
        }

        if (!found) {
            throw new IllegalArgumentException("Flight not found.");
        }

        List<String> lines = new ArrayList<>();

        for (Flight flight : flights) {
            Gate gate = flight.getGate();

            String line = String.join("|",
                    flight.getFlightId(),
                    flight.getFlightNumber(),
                    flight.getAirline(),
                    flight.getOrigin(),
                    flight.getDestination(),
                    flight.getDepartureTime().toString(),
                    flight.getArrivalTime().toString(),
                    flight.getAircraftTailNumber(),
                    gate.getGateId(),
                    gate.getAirport(),
                    gate.getTerminal(),
                    flight.getStatus());

            lines.add(line);
        }
        Files.write(filePath, lines, StandardCharsets.UTF_8);
    }
}
