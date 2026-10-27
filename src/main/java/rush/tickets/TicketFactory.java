package rush.tickets;

import rush.menu.Menu;
import rush.menu.MenuItem;
import rush.scenario.Scenario;

import java.util.ArrayList;
import java.util.List;

public class TicketFactory {
    private final Menu menu;
    private int nextId = 1;

    public TicketFactory(Menu menu) {
        this.menu = menu;
    }

    public Ticket createTicket(int table, int arrivalTick, List<String> itemNames) {
        List<MenuItem> menuItems = new ArrayList<>();
        for (String name : itemNames) {
            menuItems.add(menu.getItem(name));
        }
        int id = nextId;
        nextId++;
        return new Ticket(id, table, arrivalTick, menuItems);
    }

    public List<Ticket> createTickets(Scenario scenario) {
        List<Ticket> tickets = new ArrayList<>();
        for (Scenario.Order order : scenario.orders()) {
            tickets.add(createTicket(order.table(), order.arrivalTick(), order.items()));
        }
        return tickets;
    }
}
