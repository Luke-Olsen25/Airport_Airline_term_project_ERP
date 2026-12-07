package erp.AirportOperations.validation;

import erp.AirportOperations.GateAssignment;
import erp.AirportOperations.IGateAssignmentRepository;
import java.util.List;
import java.util.Optional;

/**
 * The request passed along the chain: which flight should move to which gate.
 * Assignments are read from the repository only when a handler first needs
 * them, then reused by the remaining handlers.
 */
public class GateUpdateRequest {
    private final String flightId;
    private final String newGate;
    private final IGateAssignmentRepository repository;
    private List<GateAssignment> assignments;

    public GateUpdateRequest(String flightId, String newGate, IGateAssignmentRepository repository) {
        this.flightId = flightId;
        this.newGate = newGate;
        this.repository = repository;
    }

    public String getFlightId() {
        return flightId;
    }

    public String getNewGate() {
        return newGate;
    }

    public List<GateAssignment> getAssignments() {
        if (assignments == null) {
            assignments = repository.findAll();
        }
        return assignments;
    }

    public Optional<GateAssignment> getCurrentAssignment() {
        for (GateAssignment a : getAssignments()) {
            if (a.getFlightId().equalsIgnoreCase(flightId)) {
                return Optional.of(a);
            }
        }
        return Optional.empty();
    }
}
