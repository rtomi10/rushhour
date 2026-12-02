package rushhours.service.writer;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import rushhours.exception.BufferedWriterMapWriterException;
import rushhours.model.board.Board;
import rushhours.ui.BoardRenderer;

/**
 * A játéktáblát szöveges pályafájlként menti el.
 */
public class BufferedWriterMapWriter
        implements BufferedWriterMapWriterInterface {

  private final BoardRenderer boardRenderer = new BoardRenderer();

  /**
   * Kiírja a tábla szöveges megjelenítését a megadott fájlba.
   *
   * @param board a mentendő játéktábla
   * @param filePath a célfájl elérési útja
   * @throws BufferedWriterMapWriterException ha a tábla vagy az útvonal
   *         érvénytelen, illetve ha a fájlírás nem sikerül
   */
  @Override
  public void writeMap(Board board, String filePath) {
    if (board == null) {
      throw new BufferedWriterMapWriterException(
              "A tábla nem lehet null."
      );
    }

    if (filePath == null || filePath.isBlank()) {
      throw new BufferedWriterMapWriterException(
              "A fájl elérési útja nem lehet null vagy üres."
      );
    }

    Path mapPath;

    try {
      mapPath = Path.of(filePath);
    } catch (InvalidPathException e) {
      throw new BufferedWriterMapWriterException(
              "Érvénytelen fájlútvonal: " + filePath,
              e
      );
    }

    String boardText = boardRenderer.render(board);

    try (BufferedWriter writer = Files.newBufferedWriter(
            mapPath,
            StandardCharsets.UTF_8
    )) {
      writer.write(boardText);
    } catch (IOException e) {
      throw new BufferedWriterMapWriterException(
              "Nem sikerült lementeni a pályát: " + filePath,
              e
      );
    }
  }
}