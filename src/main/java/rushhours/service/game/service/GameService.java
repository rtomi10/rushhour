package rushhours.service.game.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import rushhours.exception.BoardException;
import rushhours.model.board.Board;
import rushhours.model.board.Exit;
import rushhours.model.board.ExitEnum;
import rushhours.model.movement.Move;
import rushhours.model.movement.Orientation;
import rushhours.model.movement.Position;
import rushhours.model.vehicle.Vehicle;

/**
 * Ellenőrzi és végrehajtja a játéktábla járműveinek lépéseit.
 */
public class GameService implements GameServiceInterface {

  /**
   * Elmozdítja a kezdőpozíción található járművet.
   *
   * @param board a jelenlegi játéktábla
   * @param from  a jármű kiinduló pozíciója
   * @param to    a jármű célpozíciója
   * @return az elmozdított járművet tartalmazó új tábla
   * @throws BoardException ha a tábla vagy valamelyik pozíció null,
   *                        a lépés szabálytalan, vagy a játék már véget ért
   */
  @Override
  public Board moveVehicle(Board board, Position from, Position to) {
    if (board == null || from == null || to == null) {
      throw new BoardException(
              "A tábla és a pozíciók nem lehetnek null értékűek."
      );
    }

    // A kijutás után a játék befejeződött, ezért új lépés nem végezhető.
    if (board.hasExited('A') || board.hasExited('B')) {
      throw new BoardException("A játék már véget ért.");
    }

    if (!isInsideBoard(board, from) || !isInsideBoard(board, to)) {
      throw new BoardException("A megadott pozíció nincs a táblán.");
    }

    Vehicle selected = findVehicleAt(board, from);

    if (selected == null) {
      throw new BoardException("A kezdő pozíción nincs jármű.");
    }

    int rowChange = to.getRow() - from.getRow();
    int columnChange = to.getColumn() - from.getColumn();

    if (selected.getOrientation() == Orientation.HORIZONTAL
            && (rowChange != 0 || columnChange == 0)) {
      throw new BoardException(
              "Ez a jármű csak vízszintesen mozgatható."
      );
    }

    if (selected.getOrientation() == Orientation.VERTICAL
            && (columnChange != 0 || rowChange == 0)) {
      throw new BoardException(
              "Ez a jármű csak függőlegesen mozgatható."
      );
    }

    checkPath(board, selected, rowChange, columnChange);

    Position oldPosition = selected.getPosition();
    Position newPosition = new Position(
            oldPosition.getRow() + rowChange,
            oldPosition.getColumn() + columnChange
    );

    List<Vehicle> movedVehicles = new ArrayList<>();

    for (Vehicle vehicle : board.getVehicles()) {
      if (vehicle.getId() == selected.getId()) {
        movedVehicles.add(new Vehicle(
                vehicle.getId(),
                newPosition,
                vehicle.getLength(),
                vehicle.getOrientation()
        ));
      } else {
        movedVehicles.add(vehicle);
      }
    }

    return new Board(
            board.getRows(),
            board.getColumns(),
            movedVehicles,
            board.getExits()
    );
  }

  /**
   * Ellenőrzi, hogy az A céljármű elérte-e a saját kijáratát.
   *
   * @param board a jelenlegi játéktábla
   * @return true, ha az A jármű kijuthat
   * @throws BoardException ha a tábla null
   */
  @Override
  public boolean canExit(Board board) {
    return canExit(board, 'A');
  }

  /**
   * Ellenőrzi, hogy a megadott céljármű elérte-e a saját kijáratát.
   *
   * @param board    a jelenlegi játéktábla
   * @param targetId az ellenőrizendő céljármű azonosítója
   * @return true, ha a céljármű kijuthat
   * @throws BoardException ha a tábla null
   */
  @Override
  public boolean canExit(Board board, char targetId) {
    if (board == null) {
      throw new BoardException("A tábla nem lehet null.");
    }

    if (targetId != 'A' && targetId != 'B') {
      return false;
    }

    // A már kijutott jármű nem juthat ki újra.
    if (board.hasExited(targetId)) {
      return false;
    }

    Vehicle target = findVehicleById(board, targetId);

    if (target == null
            || target.getOrientation() != Orientation.HORIZONTAL) {
      return false;
    }

    for (Exit exit : board.getExits()) {
      // A kijáratnak a céljármű sorában kell lennie.
      if (exit.getRow() != target.getPosition().getRow()) {
        continue;
      }

      // Jobb oldali kijáratnál a járműnek a tábla jobb széléhez kell érnie.
      if (exit.getSide() == ExitEnum.RIGHT
              && target.getPosition().getColumn() + target.getLength()
              == board.getColumns()) {
        return true;
      }

      // Bal oldali kijáratnál a járműnek a tábla bal szélén kell állnia.
      if (exit.getSide() == ExitEnum.LEFT
              && target.getPosition().getColumn() == 0) {
        return true;
      }
    }

    return false;
  }

  /**
   * Rögzíti a céljármű kijutását, és eltávolítja a tábláról.
   *
   * @param board    a jelenlegi játéktábla
   * @param targetId a kijutó céljármű azonosítója
   * @return a kijutást rögzítő új tábla
   * @throws BoardException ha a tábla null vagy a céljármű még nem juthat ki
   */
  @Override
  public Board exitVehicle(Board board, char targetId) {
    if (board == null) {
      throw new BoardException("A tábla nem lehet null.");
    }

    if (!canExit(board, targetId)) {
      throw new BoardException(
              "A jármű még nem érte el a saját kijáratát."
      );
    }

    // A kijutott járművet kivesszük a táblán maradó járművek közül.
    List<Vehicle> remainingVehicles = board.getVehicles().stream()
            .filter(vehicle -> vehicle.getId() != targetId)
            .toList();

    // Az új Board eltárolja, melyik céljármű jutott ki.
    return new Board(
            board.getRows(),
            board.getColumns(),
            remainingVehicles,
            board.getExits(),
            targetId
    );
  }

  /**
   * Ellenőrzi, hogy a megadott céljármű kijutását már rögzítettük-e.
   *
   * @param board    a jelenlegi játéktábla
   * @param targetId az ellenőrizendő céljármű azonosítója
   * @return true, ha a céljármű már kijutott
   * @throws BoardException ha a tábla null
   */
  @Override
  public boolean hasExited(Board board, char targetId) {
    if (board == null) {
      throw new BoardException("A tábla nem lehet null.");
    }

    return board.hasExited(targetId);
  }

  /**
   * Járművenként összegyűjti a táblán végrehajtható szabályos lépéseket.
   *
   * @param board a jelenlegi játéktábla
   * @return a járműazonosítókhoz tartozó szabályos lépések
   * @throws BoardException ha a tábla null
   */
  @Override
  public Map<Character, List<Move>> getLegalMoves(Board board) {
    if (board == null) {
      throw new BoardException("A tábla nem lehet null.");
    }

    // Befejezett játékban már egyik jármű sem léphet.
    if (board.hasExited('A') || board.hasExited('B')) {
      return Map.of();
    }

    Map<Character, List<Move>> movesByVehicle = new LinkedHashMap<>();

    for (Vehicle vehicle : board.getVehicles()) {
      List<Move> vehicleMoves = new ArrayList<>();

      // A vízszintes jármű csak balra vagy jobbra mozoghat.
      if (vehicle.getOrientation() == Orientation.HORIZONTAL) {
        addMovesInDirection(board, vehicle, 0, -1, vehicleMoves);
        addMovesInDirection(board, vehicle, 0, 1, vehicleMoves);
      } else {
        // A függőleges jármű csak felfelé vagy lefelé mozoghat.
        addMovesInDirection(board, vehicle, -1, 0, vehicleMoves);
        addMovesInDirection(board, vehicle, 1, 0, vehicleMoves);
      }

      // Csak olyan járművet tárolunk, amelynek van szabályos lépése.
      if (!vehicleMoves.isEmpty()) {
        movesByVehicle.put(
                vehicle.getId(),
                List.copyOf(vehicleMoves)
        );
      }
    }

    return Map.copyOf(movesByVehicle);
  }

  /**
   * Egy irányban összegyűjti a lehetséges lépéseket az első akadályig.
   *
   * @param board      a jelenlegi játéktábla
   * @param vehicle    a vizsgált jármű
   * @param rowStep    a sorváltozás iránya
   * @param columnStep az oszlopváltozás iránya
   * @param moves      a szabályos lépéseket gyűjtő lista
   */
  private void addMovesInDirection(
          Board board,
          Vehicle vehicle,
          int rowStep,
          int columnStep,
          List<Move> moves
  ) {
    Position from = vehicle.getPosition();

    for (int distance = 1; ; distance++) {
      Position to = new Position(
              from.getRow() + rowStep * distance,
              from.getColumn() + columnStep * distance
      );

      // Ha a jármű már nem fér el, ennél messzebbre sem mehet.
      if (!canPlaceVehicleAt(board, vehicle, to)) {
        break;
      }

      moves.add(new Move(from, to));
    }
  }

  /**
   * Ellenőrzi, hogy a jármű minden mezője szabad és táblán belüli-e.
   *
   * @param board         a jelenlegi játéktábla
   * @param movingVehicle az elmozdítandó jármű
   * @param newPosition   a jármű vizsgált új kezdőpozíciója
   * @return true, ha a jármű az új pozícióban elfér
   */
  private boolean canPlaceVehicleAt(
          Board board,
          Vehicle movingVehicle,
          Position newPosition
  ) {
    for (int offset = 0; offset < movingVehicle.getLength(); offset++) {
      int row = newPosition.getRow();
      int column = newPosition.getColumn();

      if (movingVehicle.getOrientation() == Orientation.HORIZONTAL) {
        column += offset;
      } else {
        row += offset;
      }

      // A jármű egyetlen része sem lóghat le a tábláról.
      if (row < 0 || row >= board.getRows()
              || column < 0 || column >= board.getColumns()) {
        return false;
      }

      // A célmezőt nem foglalhatja másik jármű.
      for (Vehicle other : board.getVehicles()) {
        if (other.getId() != movingVehicle.getId()
                && occupies(other, row, column)) {
          return false;
        }
      }
    }

    return true;
  }

  /**
   * Megkeresi, melyik jármű foglalja el a megadott mezőt.
   *
   * @param board    a vizsgált játéktábla
   * @param position a keresett mező
   * @return az ott álló jármű, vagy null, ha nincs ott jármű
   */
  private Vehicle findVehicleAt(Board board, Position position) {
    for (Vehicle vehicle : board.getVehicles()) {
      if (occupies(vehicle, position.getRow(), position.getColumn())) {
        return vehicle;
      }
    }

    return null;
  }

  /**
   * Megkeresi a megadott azonosítójú járművet.
   *
   * @param board     a vizsgált játéktábla
   * @param vehicleId a keresett jármű azonosítója
   * @return a megtalált jármű, vagy null, ha nincs ilyen jármű
   */
  private Vehicle findVehicleById(Board board, char vehicleId) {
    for (Vehicle vehicle : board.getVehicles()) {
      if (vehicle.getId() == vehicleId) {
        return vehicle;
      }
    }

    return null;
  }

  /**
   * Ellenőrzi, hogy a jármű elfoglalja-e a megadott mezőt.
   *
   * @param vehicle a vizsgált jármű
   * @param row     a mező sorindexe
   * @param column  a mező oszlopindexe
   * @return true, ha a jármű foglalja a mezőt
   */
  private boolean occupies(Vehicle vehicle, int row, int column) {
    Position start = vehicle.getPosition();

    for (int offset = 0; offset < vehicle.getLength(); offset++) {
      int vehicleRow = start.getRow();
      int vehicleColumn = start.getColumn();

      if (vehicle.getOrientation() == Orientation.HORIZONTAL) {
        vehicleColumn += offset;
      } else {
        vehicleRow += offset;
      }

      if (vehicleRow == row && vehicleColumn == column) {
        return true;
      }
    }

    return false;
  }

  /**
   * Ellenőrzi a mozgás teljes útvonalát, és elutasítja az akadályokat.
   *
   * @param board        a jelenlegi játéktábla
   * @param selected     az elmozdítandó jármű
   * @param rowChange    a sorokban történő elmozdulás
   * @param columnChange az oszlopokban történő elmozdulás
   * @throws BoardException ha a jármű kilógna vagy másik járműbe ütközne
   */
  private void checkPath(
          Board board,
          Vehicle selected,
          int rowChange,
          int columnChange
  ) {
    int steps = Math.max(Math.abs(rowChange), Math.abs(columnChange));
    int rowStep = Integer.compare(rowChange, 0);
    int columnStep = Integer.compare(columnChange, 0);
    Position start = selected.getPosition();

    for (int step = 1; step <= steps; step++) {
      for (int offset = 0; offset < selected.getLength(); offset++) {
        int row = start.getRow() + rowStep * step;
        int column = start.getColumn() + columnStep * step;

        if (selected.getOrientation() == Orientation.HORIZONTAL) {
          column += offset;
        } else {
          row += offset;
        }

        if (row < 0 || row >= board.getRows()
                || column < 0 || column >= board.getColumns()) {
          throw new BoardException(
                  "A jármű nem lóghat ki a tábláról."
          );
        }

        for (Vehicle other : board.getVehicles()) {
          if (other.getId() != selected.getId()
                  && occupies(other, row, column)) {
            throw new BoardException(
                    "Egy másik jármű útban van."
            );
          }
        }
      }
    }
  }

  /**
   * Ellenőrzi, hogy a pozíció a tábla határain belül van-e.
   *
   * @param board    a vizsgált játéktábla
   * @param position az ellenőrizendő pozíció
   * @return true, ha a pozíció a táblán belül van
   */
  private boolean isInsideBoard(Board board, Position position) {
    return position.getRow() >= 0
            && position.getRow() < board.getRows()
            && position.getColumn() >= 0
            && position.getColumn() < board.getColumns();
  }
}