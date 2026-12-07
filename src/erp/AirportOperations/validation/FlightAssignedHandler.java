package erp.AirportOperations.validation;

import erp.AirportOperations.GateAssignmentService.GateResult;

/** Rejects a flight that has no gate to move from. */
public class FlightAssignedHandler extends GateUpdateHandler {
    @Override
    public GateResult handle(GateUpdateRequest request) {
        if (!request.getCurrentAssignment().isPresent()) {
            return GateResult.FLIGHT_NOT_ASSIGNED;
        }
        return handleNext(request);
    }
}
