# Use Case: Assign Employee

| Field | Value |
| --- | --- |
| Use case | Assign Employee (to a Flight or a Gate) |
| Department | Human Resources |
| Primary actor | HR Specialist |
| Stakeholders | Employee: wants to know which flights or gates they are working. Flight Management: needs pilots, co-pilots, flight attendants and maintenance technicians on each scheduled flight. Airport Operations: needs a gate agent at each gate in use. Airline: wants only active employees in the right role assigned, and each assignment recorded once. |
| Preconditions | The HR Specialist is at the ERP main menu. The employee was hired through Hire Employee and is stored in `src/data/employee.txt`. For a flight: Flight Management has scheduled the flight in `src/data/scheduled_flights.txt`. For a gate: Airport Operations has the gate in use in `src/data/gates.txt`. |
| Postconditions | The flight ID or gate ID is added to the employee's `assignments` in `src/data/employee.txt`, written exactly as the owning department stores it. No other employee record is changed. |

## Main success scenario (Assign Employee to Flight)

1. HR Specialist selects Assign Employee to Flight (menu option 16).
2. System displays every active employee who can work a flight (Pilot, Co-Pilot, Flight Attendant, Maintenance Technician) with the flights they are already assigned.
3. HR Specialist enters the employee's ID.
4. System reads the scheduled flights from Flight Management and displays their flight IDs.
5. HR Specialist enters a flight ID.
6. System checks that the employee exists, is ACTIVE, has a role that works flights, that the flight is scheduled, and that the employee is not already on that flight.
7. System adds the flight ID to the employee's assignments and saves the employee.
8. System displays a confirmation with the employee ID and flight ID.

## Variation: Assign Employee to Gate

The HR Specialist selects Assign Employee to Gate (menu option 17). The steps are the same, except:

- **Step 2:** only active Gate Agents are listed, with the gates they already have.
- **Step 4:** the System reads the gates from Airport Operations and lists each gate once.
- **Steps 5–8:** the HR Specialist enters a gate ID, and the checks, save and confirmation use the gate instead of a flight.

## Alternate flows

- **2a. No eligible employees:** System reports that there are no active employees in the eligible roles and returns to the main menu. Nothing is changed.
- **4a. No scheduled flights (or no gates):** System reports that none were found and cancels the assignment. Nothing is changed.
- **6a. No employee with that ID:** System reports that no employee was found and cancels the assignment. Nothing is changed.
- **6b. Employee is not active (ON_LEAVE or TERMINATED):** System reports the employee's status and cancels the assignment. Nothing is changed.
- **6c. Employee's role cannot be assigned:** for example, a Gate Agent to a flight or a Pilot to a gate. Baggage Handlers can be assigned to neither. System reports that the role cannot be assigned and cancels the assignment. Nothing is changed.
- **6d. Flight or gate ID not found:** System reports that the ID does not exist and cancels the assignment. Nothing is changed. IDs are matched without regard to case, so `FL001` finds `fl001`.
- **6e. Employee is already assigned to that flight or gate:** System reports the existing assignment and cancels. Nothing is changed.
- **7a. Employee file cannot be written:** System reports that the assignment could not be saved.

## Notes

- An employee can hold several assignments, such as a pilot on several flights or a gate agent at several gates. They are stored in one field, separated by `;`.
- Human Resources only reads the flight schedule and the gate assignments. Flight Management and Airport Operations remain the only departments that change those files.
