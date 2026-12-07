package erp.AirportOperations.validation;

import erp.AirportOperations.GateAssignment;
import erp.AirportOperations.GateAssignmentService.GateResult;

/** Rejects a gate that another flight already occupies. */
public class GateAvailableHandler extends GateUpdateHandler {
    @Override
    public GateResult handle(GateUpdateRequest request) {
        for (GateAssignment a : request.getAssignments()) {
            if (a.getGateId().equalsIgnoreCase(request.getNewGate())) {
                return GateResult.GATE_OCCUPIED;
            }
        }
        return handleNext(request);
    }
}
