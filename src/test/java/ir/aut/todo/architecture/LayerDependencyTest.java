package ir.aut.todo.architecture;

import org.junit.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.Assert.assertEquals;

/** Keeps the layers apart by checking the imports of each package. */
public class LayerDependencyTest {

    private static final Path ROOT = Path.of("src", "main", "java", "ir", "aut", "todo");

    @Test
    public void cliDoesNotUseRepositories() throws IOException {
        assertEquals(List.of(), importsOf("cli", "repository", "app"));
    }

    @Test
    public void servicesUseOnlyRepositoryInterfaces() throws IOException {
        assertEquals(List.of(), importsOf("service", "repository.memory", "cli", "app"));
    }

    @Test
    public void repositoriesDoNotUseHigherLayers() throws IOException {
        assertEquals(List.of(), importsOf("repository", "service", "cli", "app"));
    }

    @Test
    public void modelDoesNotUseOtherLayers() throws IOException {
        assertEquals(List.of(), importsOf("model", "repository", "service", "cli", "app"));
    }

    private static List<String> importsOf(String layer, String... forbidden) throws IOException {
        try (Stream<Path> files = Files.walk(ROOT.resolve(layer))) {
            return files.filter(file -> file.toString().endsWith(".java"))
                    .flatMap(LayerDependencyTest::lines)
                    .filter(line -> Stream.of(forbidden)
                            .anyMatch(name -> line.startsWith("import ir.aut.todo." + name + ".")))
                    .toList();
        }
    }

    private static Stream<String> lines(Path file) {
        try {
            return Files.readAllLines(file).stream();
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }
}
