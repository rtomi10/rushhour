package rushhours.service.reader;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import rushhours.exception.BufferedReaderMapReaderException;

/**
 * A beépített és külső pályafájlok beolvasását teszteli.
 */

class BufferedReaderMapReaderTest {

  private static final Logger LOGGER =
          LoggerFactory.getLogger(BufferedReaderMapReaderTest.class);

  private final BufferedReaderMapReader reader =
          new BufferedReaderMapReader();

  @TempDir
  Path tempDirectory;

  @Test
  void readsDefaultClasspathMap() {
    List<String> mapLines = reader.readMap();

    assertFalse(mapLines.isEmpty());
    assertTrue(mapLines.stream().anyMatch(line -> line.contains("A")));

    LOGGER.info("Az olvasó beolvasta az alapértelmezett pályát.");
  }

  @Test
  void readsMapFromExternalUtf8File() throws IOException {
    Path mapFile = tempDirectory.resolve("test-map.txt");
    List<String> expectedLines = List.of(
            "árvíztűrő tükörfúrógép",
            "második sor"
    );
    Files.write(mapFile, expectedLines, StandardCharsets.UTF_8);

    List<String> actualLines = reader.readMap(mapFile.toString());

    assertEquals(expectedLines, actualLines);

    LOGGER.info("Az olvasó UTF-8 kódolással beolvasta a külső pályát.");
  }

  @Test
  void rejectsNullAndBlankExternalPaths() {
    assertThrows(
            BufferedReaderMapReaderException.class,
            () -> reader.readMap(null)
    );
    assertThrows(
            BufferedReaderMapReaderException.class,
            () -> reader.readMap(" ")
    );

    LOGGER.info("Az olvasó elutasította az üres külső fájlútvonalat.");
  }

  @Test
  void rejectsInvalidExternalPath() {
    String invalidPath = String.valueOf((char) 0);

    BufferedReaderMapReaderException exception = assertThrows(
            BufferedReaderMapReaderException.class,
            () -> reader.readMap(invalidPath)
    );

    assertTrue(exception.getCause() instanceof InvalidPathException);

    LOGGER.info("Az olvasó megőrizte az érvénytelen útvonal eredeti hibáját.");
  }

  @Test
  void rejectsMissingExternalFile() {
    Path missingFile = tempDirectory.resolve("missing-map.txt");

    BufferedReaderMapReaderException exception = assertThrows(
            BufferedReaderMapReaderException.class,
            () -> reader.readMap(missingFile.toString())
    );

    assertTrue(
            exception.getMessage().contains(
                    "A külső pályafájl nem található"
            )
    );

    LOGGER.info("Az olvasó elutasította a hiányzó pályafájlt.");
  }

  @Test
  void rejectsDirectoryAsMapFile() {
    BufferedReaderMapReaderException exception = assertThrows(
            BufferedReaderMapReaderException.class,
            () -> reader.readMap(tempDirectory.toString())
    );

    assertTrue(
            exception.getMessage().contains(
                    "A megadott útvonal nem fájl"
            )
    );

    LOGGER.info("Az olvasó elutasította a fájl helyett megadott könyvtárat.");
  }
}