package erp.TicketSales;

import java.time.LocalDateTime;

/**
 * Mediator pattern: Concrete Component.
 * Owns the record of tickets: issues, cancels, finds and stores them.
 * It does not know seats exist; it reports to the mediator after each change.
 */
public class TicketLedger extends BookingComponent {
    private final ITicketRepository repository;

    public TicketLedger(ITicketRepository repository) {
        this.repository = repository;
    }

    public Ticket find(String ticketNumber) {
        return repository.findByNumber(ticketNumber);
    }

    /** Issues the ticket for a paid sale, stores it, then reports TICKET_ISSUED. */
    public Ticket issue(TicketSale sale) {
        Ticket ticket = sale.issueTicket(repository.nextTicketNumber());
        repository.save(ticket);
        report(BookingEvent.TICKET_ISSUED, ticket);
        return ticket;
    }

    /** Marks the ticket cancelled now, stores it, then reports TICKET_CANCELLED. */
    public void cancel(Ticket ticket) {
        ticket.cancel(LocalDateTime.now());
        repository.update(ticket);
        report(BookingEvent.TICKET_CANCELLED, ticket);
    }
}
