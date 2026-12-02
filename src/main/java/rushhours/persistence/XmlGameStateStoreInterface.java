package rushhours.persistence;

import java.nio.file.Path;
import rushhours.model.board.Board;

/**
 * A játékállás XML-fájlba mentését és visszatöltését írja le.
 */
public interface XmlGameStateStoreInterface {

  /**
   * XML-fájlba menti a megadott játékállást.
   *
   * @param board a mentendő játéktábla
   * @param filePath az XML-fájl útvonala
   */
  void save(Board board, Path filePath);

  /**
   * Betölti az XML-fájlban tárolt játékállást.
   *
   * @param filePath az XML-fájl útvonala
   * @return a visszatöltött játéktábla
   */
  Board load(Path filePath);
}