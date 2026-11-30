# Interface List: Assign Employee (package `erp.HumanResources`)

Only what is new or changed in Iteration 2 is listed. Hire Employee's operations are in the Iteration 1 interface list.

## System operations (new public operations of `HumanResourcesService`)

| Operation | Returns | Purpose |
| --- | --- | --- |
| handleAssignFlight(scanner : Scanner) | void | Lists eligible employees and scheduled flights, reads the HR Specialist's choices, assigns, and displays the result |
| handleAssignGate(scanner : Scanner) | void | Same as above for gate agents and gates |
| assignEmployeeToFlight(employeeId : String, flightId : String) | boolean | Applies the assignment rules and saves the flight on the employee; true if saved. Throws IllegalArgumentException when a rule is broken |
| assignEmployeeToGate(employeeId : String, gateId : String) | boolean | Same as above for a gate |

## Changed or new Java interfaces

| Interface | Methods | Implemented by |
| --- | --- | --- |
| IEmployeeRepository (changed) | initializeStorage() : void; existsByEmployeeID(employeeID : String) : boolean; save(employee : Employee) : boolean; getAllEmployeeRecords() : List&lt;String&gt;; **findById(employeeID : String) : Optional&lt;Employee&gt;**; **update(employee : Employee) : boolean** | EmployeeFileRepository (`src/data/employee.txt`) |
| IFlightScheduleLookup (new) | getScheduledFlightIds() : List&lt;String&gt;; flightExists(flightId : String) : boolean | FlightScheduleLookup (reads Flight Management's `src/data/scheduled_flights.txt` through `erp.FlightManagement.FlightFileRepository`) |
| IGateLookup (new) | getGateIds() : List&lt;String&gt; | GateLookup (reads Airport Operations' `src/data/gates.txt` through `erp.AirportOperations.IGateAssignmentRepository`) |

Bold = new in Iteration 2.

## Domain changes in Iteration 2

| Class | Member | Change |
| --- | --- | --- |
| Employee | assignments : List&lt;String&gt; | Renamed from `assignedFlights`, because it now holds gate IDs for gate agents as well as flight IDs |
| Employee | getAssignments() : List&lt;String&gt; | Renamed from `getAssignedFlights()` |
| Employee | fromText(line : String) : Employee {static} | Rebuilds an Employee from one line of `employee.txt` (reverse of `toText()`); used by `findById` and to list eligible employees |

## Other departments' operations used (read only)

| Department | Class | Operation |
| --- | --- | --- |
| Flight Management | erp.FlightManagement.FlightFileRepository | findAll() : List&lt;Flight&gt; |
| Flight Management | erp.FlightManagement.Flight | getFlightId() : String |
| Airport Operations | erp.AirportOperations.IGateAssignmentRepository | findAll() : List&lt;GateAssignment&gt; |
| Airport Operations | erp.AirportOperations.GateAssignment | getGateId() : String |

## Menu entry points

| Menu option | Calls |
| --- | --- |
| 16. Assign Employee to Flight | `HumanResourcesService.handleAssignFlight(scanner : Scanner)` |
| 17. Assign Employee to Gate | `HumanResourcesService.handleAssignGate(scanner : Scanner)` |

## Data files

Plain text, one record per line. The first line of `employee.txt` is a header naming the fields.

| File | Owner | Fields |
| --- | --- | --- |
| employee.txt | Human Resources (read and write) | employeeId, firstName, lastName, role, hireDate, annualSalary, status, **assignments** (flight or gate IDs separated by `;`) |
| scheduled_flights.txt | Flight Management (read only) | flightId, flightNumber, airline, origin, destination, departure, arrival, aircraftTailNumber, gateId, gateAirport, terminal, status |
| gates.txt | Airport Operations (read only) | flightId, gateId (separated by `,`) |
