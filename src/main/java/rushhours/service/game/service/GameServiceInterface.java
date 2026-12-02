package rushhours.service.game.service;

import java.util.List;
import java.util.Map;
import rushhours.exception.BoardException;
import rushhours.model.board.Board;
import rushhours.model.movement.Move;
import rushhours.model.movement.Position;

/**
 * A játékállapot módosítását és a szabályos lépések lekérdezését írja le.
 */
public interface GameServiceInterface {

  /**
   * Elmozdítja a kezdőpozíción található járművet.
   *
   * @param board a jelenlegi játéktábla
   * @param from  a jármű kiinduló pozíciója
   * @param to    a jármű célpozíciója
   * @return az elmozdított járművet tartalmazó új tábla
   * @throws BoardException ha a lépés érvénytelen
   */
  Board moveVehicle(Board board, Position from, Position to);

  /**
   * Ellenőrzi, hogy az A céljármű elérte-e a saját kijáratát.
   *
   * @param board a jelenlegi játéktábla
   * @return true, ha az A kijuthat
   * @throws BoardException ha a tábla null
   */
  boolean canExit(Board board);

  /**
   * Ellenőrzi, hogy a megadott céljármű elérte-e a saját kijáratát.
   *
   * @param board    a jelenlegi játéktábla
   * @param targetId az ellenőrizendő céljármű azonosítója
   * @return true, ha a céljármű kijuthat
   * @throws BoardException ha a tábla null
   */
  boolean canExit(Board board, char targetId);

  /**
   * Rögzíti a céljármű kijutását, és eltávolítja a tábláról.
   *
   * @param board    a jelenlegi játéktábla
   * @param targetId a kijutó céljármű azonosítója
   * @return a kijutást rögzítő új tábla
   * @throws BoardException ha a céljármű még nem juthat ki
   */
  Board exitVehicle(Board board, char targetId);

  /**
   * Ellenőrzi, hogy a megadott céljármű kijutását már rögzítettük-e.
   *
   * @param board    a jelenlegi játéktábla
   * @param targetId az ellenőrizendő céljármű azonosítója
   * @return true, ha a céljármű már kijutott
   * @throws BoardException ha a tábla null
   */
  boolean hasExited(Board board, char targetId);

  /**
   * Járművenként összegyűjti az összes szabályos lépést.
   *
   * @param board a jelenlegi játéktábla
   * @return a járműazonosítókhoz tartozó szabályos lépések
   * @throws BoardException ha a tábla null
   */
  Map<Character, List<Move>> getLegalMoves(Board board);
}