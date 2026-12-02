package rushhours.service.reader;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import rushhours.exception.BufferedReaderMapReaderException;

/**
 * Beépített vagy külső pályafájlt olvas be szöveges sorokként.
 */
public class BufferedReaderMapReader
        implements BufferedReaderMapReaderInterface {

  private static final String DEFAULT_MAP_RESOURCE = "map/map.txt";

  /**
   * Beolvassa a programba csomagolt alapértelmezett pályát.
   *
   * @return az alapértelmezett pálya sorai
   * @throws BufferedReaderMapReaderException ha a pálya nem olvasható be
   */
  @Override
  public List<String> readMap() {
    return readDefaultMap();
  }

  /**
   * Beolvassa a megadott külső pályafájlt.
   *
   * @param filePath a pályafájl elérési útja
   * @return a fájl sorai
   * @throws BufferedReaderMapReaderException ha az útvonal üres vagy hibás,
   *                                          a fájl nem található vagy nem olvasható
   */
  @Override
  public List<String> readMap(String filePath) {
    if (filePath == null || filePath.isBlank()) {
      throw new BufferedReaderMapReaderException(
              "A külső pálya elérési útja nem lehet üres."
      );
    }

    Path mapPath;

    try {
      mapPath = Path.of(filePath);
    } catch (InvalidPathException e) {
      throw new BufferedReaderMapReaderException(
              "Érvénytelen pályaelérési út: " + filePath,
              e
      );
    }

    // Hiányzó külső fájlnál a Main tölti be az alapértelmezett pályát.
    if (!Files.exists(mapPath)) {
      throw new BufferedReaderMapReaderException(
              "A külső pályafájl nem található: " + filePath
      );
    }

    if (!Files.isRegularFile(mapPath)) {
      throw new BufferedReaderMapReaderException(
              "A megadott útvonal nem fájl: " + filePath
      );
    }

    try {
      return Files.readAllLines(mapPath, StandardCharsets.UTF_8);
    } catch (IOException e) {
      throw new BufferedReaderMapReaderException(
              "Nem sikerült beolvasni a külső pályát: "
                      + e.getMessage(),
              e
      );
    }
  }

  /**
   * Beolvassa a classpathba csomagolt alapértelmezett pályát.
   *
   * @return az alapértelmezett pálya sorai
   * @throws BufferedReaderMapReaderException ha a pálya nem található
   *                                          vagy nem olvasható be
   */
  private List<String> readDefaultMap() {
    try (InputStream inputStream =
                 BufferedReaderMapReader.class.getClassLoader()
                         .getResourceAsStream(DEFAULT_MAP_RESOURCE)) {

      if (inputStream == null) {
        throw new BufferedReaderMapReaderException(
                "Nem található az alapértelmezett pálya: "
                        + DEFAULT_MAP_RESOURCE
        );
      }

      List<String> result = new ArrayList<>();

      try (BufferedReader reader = new BufferedReader(
              new InputStreamReader(
                      inputStream,
                      StandardCharsets.UTF_8
              )
      )) {
        String line;

        while ((line = reader.readLine()) != null) {
          result.add(line);
        }
      }

      return result;
    } catch (IOException e) {
      throw new BufferedReaderMapReaderException(
              "Nem sikerült beolvasni az alapértelmezett pályát: "
                      + e.getMessage(),
              e
      );
    }
  }
}