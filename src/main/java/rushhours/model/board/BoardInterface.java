package rushhours.model.board;

import java.util.List;
import rushhours.model.vehicle.Vehicle;

/**
 * Lekérdezhető műveleteket biztosít a játék táblájának adataihoz.
 */
public interface BoardInterface {

  /**
   * Visszaadja a tábla sorainak számát.
   *
   * @return a sorok száma
   */
  int getRows();

  /**
   * Visszaadja a tábla oszlopainak számát.
   *
   * @return az oszlopok száma
   */
  int getColumns();

  /**
   * Visszaadja a táblán elhelyezett járműveket.
   *
   * @return a járművek listája
   */
  List<Vehicle> getVehicles();

  /**
   * Visszaadja a tábla kijáratait.
   *
   * @return a kijáratok listája
   */
  List<Exit> getExits();
}