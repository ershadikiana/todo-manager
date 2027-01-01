package ir.aut.todo.behavior;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.junit.runners.Parameterized.Parameters;

import java.io.IOException;
import java.nio.file.Files;
import java.util.List;
import java.util.stream.IntStream;

import static org.junit.Assert.assertEquals;

/**
 * Compares the output of each user story with the output recorded from the initial version.
 * This file must stay unchanged during the redesign.
 */
@RunWith(Parameterized.class)
public class BehaviorTest {

    private final int story;

    public BehaviorTest(int story) {
        this.story = story;
    }

    @Parameters(name = "story {0}")
    public static List<Integer> stories() {
        return IntStream.rangeClosed(1, ScenarioRunner.STORY_COUNT).boxed().toList();
    }

    @Test
    public void outputIsSameAsInitialVersion() throws IOException {
        String expected = Files.readString(ScenarioRunner.expectedFile(story)).replace("\r\n", "\n");
        assertEquals(expected, ScenarioRunner.run(story));
    }
}
