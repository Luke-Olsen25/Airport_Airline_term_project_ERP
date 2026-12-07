package erp.TicketSales;

/** The events booking components report to the BookingMediator. */
public enum BookingEvent {
    /** A TicketSale accepted payment; a ticket must now be issued. */
    PAYMENT_ACCEPTED,
    /** The TicketLedger issued and stored a ticket; its seat must now be sold. */
    TICKET_ISSUED,
    /** The TicketLedger cancelled and stored a ticket; its seat must now be released. */
    TICKET_CANCELLED
}
