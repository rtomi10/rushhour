package rushhours.service.writer;

import rushhours.exception.BufferedWriterMapWriterException;
import rushhours.model.board.Board;

/**
 * A játéktábla fájlba írását írja le.
 */
public interface BufferedWriterMapWriterInterface {

  /**
   * A táblát a megadott fájlba menti.
   *
   * @param board    a mentendő játéktábla
   * @param filePath a célfájl elérési útja
   * @throws BufferedWriterMapWriterException ha a tábla, az útvonal
   *                                          vagy a fájlírás érvénytelen
   */
  void writeMap(Board board, String filePath);
}