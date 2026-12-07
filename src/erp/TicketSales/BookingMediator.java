package erp.TicketSales;

/**
 * Mediator pattern: the Mediator interface.
 * Booking components (TicketSale, TicketLedger, SeatInventory) report what happened to them
 * through this one method instead of calling each other directly.
 */
public interface BookingMediator {
    /**
     * Called by a component after something happens to it.
     * @param sender the component that changed
     * @param event  what happened
     * @param ticket the ticket involved, or null when there is none yet (PAYMENT_ACCEPTED)
     */
    void notify(BookingComponent sender, BookingEvent event, Ticket ticket);
}
