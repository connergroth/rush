package rush.scenario;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;

public class FridayRush {
    private static final String RESOURCE = "/scenarios/friday-rush.json";

    public static Scenario load() throws IOException {
        try (Reader reader = new InputStreamReader(
                FridayRush.class.getResourceAsStream(RESOURCE), StandardCharsets.UTF_8)) {
            return new ScenarioLoader().load(reader);
        }
    }
}
