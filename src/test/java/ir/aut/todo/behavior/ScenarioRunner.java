package ir.aut.todo.behavior;

import ir.aut.todo.app.AppConfig;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;

/**
 * Feeds a scenario file to the real program and returns everything it prints.
 * Lines that start with '#' are comments. A line such as "@date 2027-01-10" moves the clock.
 * Every other line is typed into the program as user input.
 */
public final class ScenarioRunner {

    public static final Path DIRECTORY = Path.of("src", "test", "resources", "behavior");
    public static final int STORY_COUNT = 12;

    private ScenarioRunner() {
    }

    /** Records the current output of every scenario, or prints one scenario if its number is given. */
    public static void main(String[] args) throws IOException {
        PrintStream console = new PrintStream(System.out, true, StandardCharsets.UTF_8);
        if (args.length == 1) {
            console.println(run(Integer.parseInt(args[0])));
            return;
        }
        for (int story = 1; story <= STORY_COUNT; story++) {
            Files.writeString(expectedFile(story), run(story));
        }
        console.println("Recorded " + STORY_COUNT + " scenarios.");
    }

    public static Path inputFile(int story) {
        return DIRECTORY.resolve(String.format("story-%02d.input.txt", story));
    }

    public static Path expectedFile(int story) {
        return DIRECTORY.resolve(String.format("story-%02d.expected.txt", story));
    }

    public static String run(int story) throws IOException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(buffer, true, StandardCharsets.UTF_8);
        MovableClock clock = new MovableClock();
        ScenarioReader in = new ScenarioReader(Files.readString(inputFile(story)), clock, out);
        AppConfig.create(clock, in, out).run();
        return buffer.toString(StandardCharsets.UTF_8).replace("\r\n", "\n");
    }

    private static final class ScenarioReader extends BufferedReader {

        private final MovableClock clock;
        private final PrintStream out;

        ScenarioReader(String scenario, MovableClock clock, PrintStream out) {
            super(new StringReader(scenario));
            this.clock = clock;
            this.out = out;
        }

        @Override
        public String readLine() throws IOException {
            String line = super.readLine();
            while (line != null && (line.startsWith("#") || line.startsWith("@date "))) {
                if (line.startsWith("@date ")) {
                    clock.moveTo(LocalDate.parse(line.substring("@date ".length()).strip()));
                }
                line = super.readLine();
            }
            if (line != null) {
                out.println(line);
            }
            return line;
        }
    }

    private static final class MovableClock extends Clock {

        private LocalDate today = LocalDate.of(2027, 1, 1);

        void moveTo(LocalDate date) {
            today = date;
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return today.atStartOfDay(ZoneOffset.UTC).toInstant();
        }
    }
}
