package erp.FlightManagement;

import java.time.LocalDateTime;

public class FlightBuilder {
    private String flightId;
    private String flightNumber;
    private String airline;
    private String origin;
    private String destination;
    private LocalDateTime departureTime;
    private LocalDateTime arrivalTime;
    private String aircraftTailNumber;
    private Gate gate;
    private String status = "Scheduled";
    
    public void setFlightId(String flightId) {
        this.flightId = flightId;
    }
    
    public void setFlightNumber(String flightNumber) {
        this.flightNumber = flightNumber;
    }
    
    public void setAirline(String airline) {
        this.airline = airline;
    }
    
    public void setOrigin(String origin) {
        this.origin = origin;
    }
    
    public void setDestination(String destination) {
        this.destination = destination;
    }
    
    public void setDepartureTime(LocalDateTime departureTime) {
        this.departureTime = departureTime;
    }
    
    public void setArrivalTime(LocalDateTime arrivalTime) {
        this.arrivalTime = arrivalTime;
    }
    
    public void setAircraftTailNumber(String aircraftTailNumber) {
        this.aircraftTailNumber = aircraftTailNumber;
    }
    
    public void setGate(Gate gate) {
        this.gate = gate;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public Flight getResult() {
        return new Flight(flightId, 
                flightNumber, 
                airline,
                origin,
                destination,
                departureTime,
                arrivalTime,
                aircraftTailNumber,
                gate,
                status
        );    
    }
}