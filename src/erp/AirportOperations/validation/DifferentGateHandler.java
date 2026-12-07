package erp.AirportOperations.validation;

import erp.AirportOperations.GateAssignmentService.GateResult;

/** Rejects a move to the gate the flight already has. */
public class DifferentGateHandler extends GateUpdateHandler {
    @Override
    public GateResult handle(GateUpdateRequest request) {
        String currentGate = request.getCurrentAssignment().get().getGateId();
        if (currentGate.equalsIgnoreCase(request.getNewGate())) {
            return GateResult.SAME_GATE;
        }
        return handleNext(request);
    }
}
