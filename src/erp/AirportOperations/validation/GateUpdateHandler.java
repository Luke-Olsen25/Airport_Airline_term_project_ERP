package erp.AirportOperations.validation;

import erp.AirportOperations.GateAssignmentService.GateResult;

/**
 * Chain of Responsibility handler for gate update validation. Each handler
 * checks one rule: it either rejects the request by returning a result, or
 * passes it to the next handler. Reaching the end of the chain means OK.
 */
public abstract class GateUpdateHandler {
    private GateUpdateHandler next;

    /** Links the next handler and returns it, so links can be chained. */
    public GateUpdateHandler setNext(GateUpdateHandler next) {
        this.next = next;
        return next;
    }

    public abstract GateResult handle(GateUpdateRequest request);

    protected GateResult handleNext(GateUpdateRequest request) {
        if (next == null) {
            return GateResult.OK;
        }
        return next.handle(request);
    }
}
