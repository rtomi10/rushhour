package rushhours.model.board;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import rushhours.exception.BoardException;
import rushhours.model.movement.Orientation;
import rushhours.model.movement.Position;
import rushhours.model.vehicle.Vehicle;

/**
 * A játék tábla méretét, járműveit, kijáratait és kijutási állapotát tárolja.
 */
public class Board implements BoardInterface {
  private final int rows;
  private final int columns;
  private final List<Vehicle> vehicles;
  private final List<Exit> exits;

  // Null, amíg egyik céljármű sem jutott ki.
  private final Character exitedVehicleId;

  /**
   * Létrehoz egy táblát, amelyről még nem jutott ki céljármű.
   *
   * @param rows     a sorok száma
   * @param columns  az oszlopok száma
   * @param vehicles a táblán elhelyezett járművek
   * @param exits    a tábla kijáratai
   * @throws BoardException ha a tábla valamelyik megadott adata érvénytelen
   */
  public Board(
          int rows,
          int columns,
          List<Vehicle> vehicles,
          List<Exit> exits
  ) {
    this(rows, columns, vehicles, exits, null);
  }

  /**
   * Létrehoz egy táblát, és eltárolja a kijutási állapotot.
   *
   * @param rows            a sorok száma
   * @param columns         az oszlopok száma
   * @param vehicles        a táblán elhelyezett járművek
   * @param exits           a tábla kijáratai
   * @param exitedVehicleId a kijutott céljármű azonosítója, vagy null
   * @throws BoardException ha a tábla adatai vagy a kijutási azonosító hibás
   */
  public Board(
          int rows,
          int columns,
          List<Vehicle> vehicles,
          List<Exit> exits,
          Character exitedVehicleId
  ) {
    // A tábla méretének pozitívnak kell lennie.
    if (rows <= 0 || columns <= 0) {
      throw new BoardException(
              "A sorok és oszlopok számának pozitívnak kell lennie."
      );
    }

    // A listák nem lehetnek null értékűek.
    if (vehicles == null) {
      throw new BoardException("A járműlista nem lehet null.");
    }

    if (exits == null) {
      throw new BoardException("A kijáratlista nem lehet null.");
    }

    // Csak a két céljármű kijutását tartjuk nyilván.
    if (exitedVehicleId != null
            && exitedVehicleId != 'A'
            && exitedVehicleId != 'B') {
      throw new BoardException(
              "Csak az A vagy B céljármű kijutása rögzíthető."
      );
    }

    // Minden kijáratnak érvényes sorban kell lennie.
    for (Exit exit : exits) {
      if (exit == null) {
        throw new BoardException(
                "A kijáratlista nem tartalmazhat null elemet."
        );
      }

      if (exit.getRow() < 0 || exit.getRow() >= rows) {
        throw new BoardException(
                "A kijárat sora kívül esik a táblán."
        );
      }
    }

    // Ezzel tartjuk számon, melyik mező foglalt.
    boolean[][] occupied = new boolean[rows][columns];

    // Ezzel ellenőrizzük, hogy minden járműazonosító egyedi legyen.
    Set<Character> vehicleIds = new HashSet<>();

    for (Vehicle vehicle : vehicles) {
      if (vehicle == null) {
        throw new BoardException(
                "A járműlista nem tartalmazhat null elemet."
        );
      }

      if (!vehicleIds.add(vehicle.getId())) {
        throw new BoardException(
                "Ismétlődő járműazonosító: " + vehicle.getId()
        );
      }

      Position start = vehicle.getPosition();

      // A jármű minden mezőjét külön ellenőrizzük.
      for (int offset = 0; offset < vehicle.getLength(); offset++) {
        int row = start.getRow();
        int column = start.getColumn();

        // A jármű tájolása határozza meg, melyik koordináta változik.
        if (vehicle.getOrientation() == Orientation.HORIZONTAL) {
          column += offset;
        } else {
          row += offset;
        }

        // Ellenőrizzük, hogy a jármű teljes egészében a táblán van-e.
        if (row < 0 || row >= rows
                || column < 0 || column >= columns) {
          throw new BoardException(
                  "A jármű kilóg a tábláról: " + vehicle.getId()
          );
        }

        // Ellenőrizzük, hogy a mezőt nem foglalja-e másik jármű.
        if (occupied[row][column]) {
          throw new BoardException(
                  "Két jármű ugyanarra a mezőre kerül."
          );
        }

        occupied[row][column] = true;
      }
    }

    if (exitedVehicleId != null
            && vehicleIds.contains(exitedVehicleId)) {
      throw new BoardException(
              "A kijutott jármű nem maradhat a táblán."
      );
    }

    this.rows = rows;
    this.columns = columns;

    // A másolatok megakadályozzák a bemeneti listák későbbi módosítását.
    this.vehicles = List.copyOf(vehicles);
    this.exits = List.copyOf(exits);
    this.exitedVehicleId = exitedVehicleId;
  }

  /**
   * Visszaadja a tábla sorainak számát.
   *
   * @return a sorok száma
   */
  @Override
  public int getRows() {
    return rows;
  }

  /**
   * Visszaadja a tábla oszlopainak számát.
   *
   * @return az oszlopok száma
   */
  @Override
  public int getColumns() {
    return columns;
  }

  /**
   * Visszaadja a táblán lévő járművek nem módosítható listáját.
   *
   * @return a járművek listája
   */
  @Override
  public List<Vehicle> getVehicles() {
    return vehicles;
  }

  /**
   * Visszaadja a tábla kijáratainak nem módosítható listáját.
   *
   * @return a kijáratok listája
   */
  @Override
  public List<Exit> getExits() {
    return exits;
  }

  /**
   * Ellenőrzi, hogy rögzítettük-e a megadott céljármű kijutását.
   *
   * @param vehicleId az ellenőrizendő céljármű azonosítója
   * @return true, ha a céljármű már kijutott
   */
  public boolean hasExited(char vehicleId) {
    return exitedVehicleId != null
            && exitedVehicleId == vehicleId;
  }
}