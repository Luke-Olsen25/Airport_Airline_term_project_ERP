package erp.TicketSales;

/**
 * Mediator pattern: Concrete Component.
 * Owns seat availability on every flight and saves it to seats.txt.
 * It does not know tickets are stored or how they are paid for; the mediator tells it
 * which seat to sell or release.
 */
public class SeatInventory extends BookingComponent {
    private final FlightCatalog catalog;

    public SeatInventory(FlightCatalog catalog) {
        this.catalog = catalog;
    }

    /** Marks the ticket's seat sold and saves seats.txt. */
    public void sellSeat(Ticket ticket) {
        Seat seat = findSeat(ticket);
        if (seat == null) {
            throw new IllegalStateException("Seat " + ticket.getSeatNumber() + " is not on flight "
                    + ticket.getFlightNumber() + ".");
        }
        seat.markSold();
        catalog.saveSeatChanges();
    }

    /** Puts the ticket's seat back on sale and saves seats.txt. Does nothing if the seat is gone or open. */
    public void releaseSeat(Ticket ticket) {
        if (!isSeatHeld(ticket)) return;
        findSeat(ticket).release();
        catalog.saveSeatChanges();
    }

    /** True if the ticket's flight is still scheduled and its seat is marked sold. */
    public boolean isSeatHeld(Ticket ticket) {
        Seat seat = findSeat(ticket);
        return seat != null && !seat.isAvailable();
    }

    private Seat findSeat(Ticket ticket) {
        Flight flight = catalog.getFlight(ticket.getFlightId());
        return flight == null ? null : flight.getSeat(ticket.getSeatNumber());
    }
}
