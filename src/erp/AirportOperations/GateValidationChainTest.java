package erp.AirportOperations;

import erp.AirportOperations.GateAssignmentService.GateResult;
import erp.AirportOperations.validation.DifferentGateHandler;
import erp.AirportOperations.validation.FlightAssignedHandler;
import erp.AirportOperations.validation.FlightIdPresentHandler;
import erp.AirportOperations.validation.GateAvailableHandler;
import erp.AirportOperations.validation.GateUpdateHandler;
import erp.AirportOperations.validation.GateUpdateRequest;
import erp.AirportOperations.validation.ValidGateHandler;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for the gate update Chain of Responsibility (no JUnit, no files).
 * Run: java -cp out erp.AirportOperations.GateValidationChainTest
 */
public class GateValidationChainTest {
    private static int passed = 0;
    private static int failed = 0;

    private static void check(String name, boolean ok) {
        if (ok) {
            passed++;
            System.out.println("PASS  " + name);
        } else {
            failed++;
            System.out.println("FAIL  " + name);
        }
    }

    /** In-memory repository that counts how often it is read. */
    private static class FakeRepository implements IGateAssignmentRepository {
        private final List<GateAssignment> records = new ArrayList<>();
        int reads = 0;

        FakeRepository(String... flightGatePairs) {
            for (String pair : flightGatePairs) {
                records.add(GateAssignment.fromText(pair));
            }
        }

        public List<GateAssignment> findAll() {
            reads++;
            return new ArrayList<>(records);
        }

        public boolean append(GateAssignment assignment) {
            return false;
        }

        public boolean updateGate(String flightId, String newGateId) {
            return false;
        }

        public boolean recordChange(String flightId, String oldGateId, String newGateId) {
            return false;
        }
    }

    /** Test-only handler placed after the chain to see whether a request reached it. */
    private static class SpyHandler extends GateUpdateHandler {
        boolean reached = false;

        @Override
        public GateResult handle(GateUpdateRequest request) {
            reached = true;
            return handleNext(request);
        }
    }

    private static final List<String> GATES = new GateAssignmentService(new FakeRepository()).getValidGates();

    /** Same order as GateAssignmentService, with a spy linked at the end. */
    private static GateUpdateHandler chainEndingIn(GateUpdateHandler last) {
        GateUpdateHandler first = new FlightIdPresentHandler();
        first.setNext(new FlightAssignedHandler())
                .setNext(new ValidGateHandler(GATES))
                .setNext(new DifferentGateHandler())
                .setNext(new GateAvailableHandler())
                .setNext(last);
        return first;
    }

    private static FakeRepository base() {
        return new FakeRepository("AA101,A1", "DL205,A2", "UA310,A3", "EE222,C1");
    }

    /** Runs one request through a spied chain; returns the result and records whether the spy was reached. */
    private static GateResult run(String flightId, String newGate, boolean[] reachedEnd) {
        SpyHandler spy = new SpyHandler();
        GateResult result = chainEndingIn(spy).handle(new GateUpdateRequest(flightId, newGate, base()));
        reachedEnd[0] = spy.reached;
        return result;
    }

    public static void main(String[] args) {
        boolean[] end = new boolean[1];

        // a valid request travels through every handler
        check("valid request returns OK", run("AA101", "C2", end) == GateResult.OK);
        check("valid request reaches end of chain", end[0]);

        // each handler rejects its own case and stops the chain
        check("empty flight rejected", run("", "C2", end) == GateResult.EMPTY_FLIGHT);
        check("empty flight not forwarded", !end[0]);
        check("null flight rejected", run(null, "C2", end) == GateResult.EMPTY_FLIGHT);
        check("unassigned flight rejected", run("ZZ999", "C2", end) == GateResult.FLIGHT_NOT_ASSIGNED);
        check("unassigned flight not forwarded", !end[0]);
        check("invalid gate rejected", run("AA101", "Z9", end) == GateResult.INVALID_GATE);
        check("invalid gate not forwarded", !end[0]);
        check("same gate rejected", run("AA101", "A1", end) == GateResult.SAME_GATE);
        check("same gate not forwarded", !end[0]);
        check("occupied gate rejected", run("AA101", "A2", end) == GateResult.GATE_OCCUPIED);
        check("occupied gate not forwarded", !end[0]);

        // original order and case handling are kept
        check("order: empty before invalid gate", run("", "Z9", end) == GateResult.EMPTY_FLIGHT);
        check("order: unassigned before invalid gate", run("ZZ999", "Z9", end) == GateResult.FLIGHT_NOT_ASSIGNED);
        check("order: same gate before occupied", run("AA101", "A1", end) == GateResult.SAME_GATE);
        check("flight ID matched ignoring case", run("aa101", "C2", end) == GateResult.OK);
        check("gate list match is case sensitive", run("AA101", "c2", end) == GateResult.INVALID_GATE);
        check("null gate is invalid", run("AA101", null, end) == GateResult.INVALID_GATE);

        // a handler with no next handler approves the request
        check("end of chain returns OK",
                new FlightIdPresentHandler().handle(new GateUpdateRequest("AA101", "C2", base())) == GateResult.OK);

        // repository access matches the original method
        FakeRepository repo = base();
        chainEndingIn(new SpyHandler()).handle(new GateUpdateRequest("", "C2", repo));
        check("empty flight never reads repository", repo.reads == 0);
        repo = base();
        chainEndingIn(new SpyHandler()).handle(new GateUpdateRequest("AA101", "C2", repo));
        check("valid request reads repository once", repo.reads == 1);

        // the service uses the chain
        GateAssignmentService service = new GateAssignmentService(base());
        check("service valid update", service.validateUpdate("AA101", "C2") == GateResult.OK);
        check("service occupied update", service.validateUpdate("AA101", "A2") == GateResult.GATE_OCCUPIED);

        System.out.println("\n" + passed + " passed, " + failed + " failed");
        if (failed > 0) {
            System.exit(1);
        }
    }
}
