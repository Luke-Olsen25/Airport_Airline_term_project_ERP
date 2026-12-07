package erp.AirportOperations.validation;

import erp.AirportOperations.GateAssignmentService.GateResult;

/** Rejects a request with no flight ID. */
public class FlightIdPresentHandler extends GateUpdateHandler {
    @Override
    public GateResult handle(GateUpdateRequest request) {
        String flightId = request.getFlightId();
        if (flightId == null || flightId.isEmpty()) {
            return GateResult.EMPTY_FLIGHT;
        }
        return handleNext(request);
    }
}
