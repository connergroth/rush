package rush.tickets;

import org.junit.jupiter.api.Test;
import rush.menu.Menu;
import rush.menu.MenuItem;
import rush.menu.StationType;
import rush.scenario.Scenario;
import rush.scenario.FridayRush;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class TicketFactoryTest {
    private final Menu menu = new Menu(List.of(
            new MenuItem("Burger", StationType.GRILL, 6),
            new MenuItem("Fries", StationType.FRY, 3)));

    @Test
    void looksItemsUpInTheMenuAndNumbersTicketsInOrder() {
        TicketFactory factory = new TicketFactory(menu);

        Ticket first = factory.createTicket(7, 0, List.of("burger", "Fries"));
        Ticket second = factory.createTicket(3, 2, List.of("Fries"));

        assertEquals("#1 (table 7)", first.toString());
        assertEquals("#2 (table 3)", second.toString());
        assertEquals(StationType.GRILL, first.items().get(0).station());
        assertEquals(6, first.items().get(0).prepTicks());
    }

    @Test
    void createsOneTicketPerScenarioOrder() throws IOException {
        Scenario scenario = FridayRush.load();
        TicketFactory factory = new TicketFactory(scenario.toMenu());

        List<Ticket> tickets = factory.createTickets(scenario);

        assertEquals(12, tickets.size());
        assertEquals("#5 (table 9)", tickets.get(4).toString());
        assertEquals(4, tickets.get(4).arrivalTick());
        assertEquals(4, tickets.get(4).items().size());
    }

    @Test
    void unknownItemIsRejected() {
        TicketFactory factory = new TicketFactory(menu);
        assertThrows(IllegalArgumentException.class, () -> factory.createTicket(7, 0, List.of("Lobster")));
    }
}
