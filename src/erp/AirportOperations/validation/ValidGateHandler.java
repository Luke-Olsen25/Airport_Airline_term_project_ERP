package erp.AirportOperations.validation;

import erp.AirportOperations.GateAssignmentService.GateResult;
import java.util.List;

/** Rejects a gate that is not one of the airport's gates. */
public class ValidGateHandler extends GateUpdateHandler {
    private final List<String> validGates;

    public ValidGateHandler(List<String> validGates) {
        this.validGates = validGates;
    }

    @Override
    public GateResult handle(GateUpdateRequest request) {
        if (!validGates.contains(request.getNewGate())) {
            return GateResult.INVALID_GATE;
        }
        return handleNext(request);
    }
}
