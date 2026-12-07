package erp.TicketSales;

/**
 * Mediator pattern: base class for components.
 * A component knows only its mediator, never the other components.
 */
public abstract class BookingComponent {
    protected BookingMediator mediator;

    /** Called by the concrete mediator when it is built, to connect this component to it. */
    public void setMediator(BookingMediator mediator) {
        this.mediator = mediator;
    }

    /** Reports an event to the mediator, if this component is connected to one. */
    protected void report(BookingEvent event, Ticket ticket) {
        if (mediator != null) {
            mediator.notify(this, event, ticket);
        }
    }
}
