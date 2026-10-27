package rush;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import rush.clock.TickingClock;
import rush.expo.ExpoPolicyFactory;
import rush.expo.IExpoPolicy;
import rush.kitchen.Kitchen;
import rush.observers.IKitchenSubject;
import rush.observers.KitchenEventBus;
import rush.observers.MetricsObserver;
import rush.observers.TextViewObserver;
import rush.scenario.Scenario;
import rush.scenario.ScenarioLoader;
import rush.stations.ColdStation;
import rush.stations.FryStation;
import rush.stations.GrillStation;
import rush.stations.SauteStation;
import rush.tickets.Ticket;
import rush.tickets.TicketFactory;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.List;

// The only place that creates the clock, policy, event bus, observers and stations and hands them out.
public class Rush {
    private static final Logger logger = LoggerFactory.getLogger(Rush.class);
    private static final String SCENARIO = "/scenarios/friday-rush.json";
    private static final int MAX_TICKS = 500;

    public static void main(String[] args) throws IOException {
        String policyName = args.length > 0 ? args[0].toLowerCase() : ExpoPolicyFactory.FIFO;
        IExpoPolicy policy = new ExpoPolicyFactory().createPolicy(policyName);
        Scenario scenario = loadScenario();
        List<Ticket> tickets = new TicketFactory(scenario.toMenu()).createTickets(scenario);

        KitchenEventBus bus = new KitchenEventBus();
        MetricsObserver metricsObserver = new MetricsObserver();
        bus.attach(new TextViewObserver(System.out));
        bus.attach(metricsObserver);

        Kitchen kitchen = buildKitchen(policy, bus, tickets);
        kitchen.runUntilDone(MAX_TICKS);
        logResults(policyName, metricsObserver, kitchen);
    }

    private static void logResults(String policyName, MetricsObserver metricsObserver, Kitchen kitchen) {
        logger.info("Policy: {}", policyName);
        logger.info(metricsObserver.report());
        logger.info(kitchen.metrics().toString());
    }

    private static Kitchen buildKitchen(IExpoPolicy policy, IKitchenSubject bus, List<Ticket> tickets) {
        return Kitchen.getNewBuilder()
                .withClock(new TickingClock())
                .withPolicy(policy)
                .withEventBus(bus)
                .addStation(new GrillStation(bus))
                .addStation(new FryStation(bus))
                .addStation(new SauteStation(bus))
                .addStation(new ColdStation(bus))
                .addTickets(tickets)
                .build();
    }

    private static Scenario loadScenario() throws IOException {
        InputStream stream = Rush.class.getResourceAsStream(SCENARIO);
        if (stream == null) {
            throw new IOException("Missing scenario resource " + SCENARIO);
        }
        try (Reader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
            return new ScenarioLoader().load(reader);
        }
    }
}
