package erp.TicketSales;

/**
 * Mediator pattern: the Concrete Mediator.
 * The only class that knows how a sale or a cancellation moves between components:
 *   PAYMENT_ACCEPTED (from TicketSale)    -> TicketLedger issues and stores the ticket
 *   TICKET_ISSUED    (from TicketLedger)  -> SeatInventory sells the seat and saves seats
 *   TICKET_CANCELLED (from TicketLedger)  -> SeatInventory releases the seat and saves seats
 * TicketSale, TicketLedger and SeatInventory never reference one another.
 */
public class TicketDeskMediator implements BookingMediator {
    private final TicketLedger ledger;
    private final SeatInventory seatInventory;

    public TicketDeskMediator(TicketLedger ledger, SeatInventory seatInventory) {
        this.ledger = ledger;
        this.seatInventory = seatInventory;
        ledger.setMediator(this);
        seatInventory.setMediator(this);
    }

    /** Connects a new sale to this mediator. Sales are created per purchase, so they join later. */
    public void register(TicketSale sale) {
        sale.setMediator(this);
    }

    @Override
    public void notify(BookingComponent sender, BookingEvent event, Ticket ticket) {
        switch (event) {
            case PAYMENT_ACCEPTED:
                ledger.issue((TicketSale) sender);
                break;
            case TICKET_ISSUED:
                seatInventory.sellSeat(ticket);
                break;
            case TICKET_CANCELLED:
                seatInventory.releaseSeat(ticket);
                break;
            default:
                throw new IllegalArgumentException("Unknown booking event: " + event);
        }
    }
}
