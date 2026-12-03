package rushhours.service.parser;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import rushhours.exception.MapParserException;
import rushhours.model.board.Board;
import rushhours.model.board.Exit;
import rushhours.model.board.ExitEnum;
import rushhours.model.movement.Orientation;
import rushhours.model.movement.Position;
import rushhours.model.vehicle.Vehicle;

/**
 * Érvényes pályaszövegből játéktáblát és annak objektumait készíti el.
 */
public class MapParser implements MapParserInterface {

  private final MapValidator validator = new MapValidator();

  /**
   * Feldolgozza a pályasorokat, és létrehozza a hozzájuk tartozó táblát.
   *
   * @param mapLines a pálya szöveges sorai
   * @return a feldolgozott játéktábla
   * @throws MapParserException ha a pálya formátuma vagy tartalma érvénytelen
   */
  @Override
  public Board parseMap(List<String> mapLines) {
    // Először ellenőrizzük a fájl formátumát.
    validateMap(mapLines);

    int rows = mapLines.size() - 3;
    String border = mapLines.get(1);
    int leftBorder = border.indexOf('+');
    int rightBorder = border.lastIndexOf('+');
    int columns = (rightBorder - leftBorder - 1) / 2;

    // Az azonos betűvel jelölt mezőket egy járműhöz gyűjtjük.
    Map<Character, List<Position>> vehicleCells = new LinkedHashMap<>();
    List<Exit> exits = new ArrayList<>();

    for (int row = 0; row < rows; row++) {
      String line = mapLines.get(row + 2);

      // Megkeressük a sor jobb vagy bal oldalán lévő kijáratot.
      if (line.charAt(rightBorder) == 'E') {
        exits.add(new Exit(row, ExitEnum.RIGHT));
      }

      int rowLabelWidth = String.valueOf(rows).length();

      if (line.charAt(leftBorder) == 'E'
              || line.charAt(rowLabelWidth) == 'E') {
        exits.add(new Exit(row, ExitEnum.LEFT));
      }

      // A pálya minden nem üres mezőjét eltároljuk.
      for (int column = 0; column < columns; column++) {
        int cellIndex = leftBorder + 1 + column * 2;
        char cell = line.charAt(cellIndex);

        if (cell != '.') {
          vehicleCells
                  .computeIfAbsent(cell, key -> new ArrayList<>())
                  .add(new Position(row, column));
        }
      }
    }

    List<Vehicle> vehicles = new ArrayList<>();

    // Az eltárolt mezőkből létrehozzuk a járműveket.
    for (Map.Entry<Character, List<Position>> entry
            : vehicleCells.entrySet()) {
      char id = entry.getKey();
      List<Position> cells = entry.getValue();

      if (cells.size() < 2 || cells.size() > 3) {
        throw new MapParserException(
                "A(z) " + id
                        + " járműnek 2 vagy 3 mezőt kell elfoglalnia."
        );
      }

      int firstRow = cells.get(0).getRow();
      int firstColumn = cells.get(0).getColumn();

      boolean sameRow = true;
      boolean sameColumn = true;

      int minRow = firstRow;
      int maxRow = firstRow;
      int minColumn = firstColumn;
      int maxColumn = firstColumn;

      // Megnézzük, hogy a jármű mezői egy sorban vagy oszlopban vannak-e.
      for (Position position : cells) {
        sameRow &= position.getRow() == firstRow;
        sameColumn &= position.getColumn() == firstColumn;

        minRow = Math.min(minRow, position.getRow());
        maxRow = Math.max(maxRow, position.getRow());
        minColumn = Math.min(minColumn, position.getColumn());
        maxColumn = Math.max(maxColumn, position.getColumn());
      }

      Orientation orientation;
      int startRow;
      int startColumn;

      if (sameRow && maxColumn - minColumn + 1 == cells.size()) {
        orientation = Orientation.HORIZONTAL;
        startRow = firstRow;
        startColumn = minColumn;
      } else if (sameColumn
              && maxRow - minRow + 1 == cells.size()) {
        orientation = Orientation.VERTICAL;
        startRow = minRow;
        startColumn = firstColumn;
      } else {
        throw new MapParserException(
                "A(z) " + id
                        + " jármű mezőinek egybefüggő, egyenes "
                        + "vonalat kell alkotniuk."
        );
      }

      vehicles.add(new Vehicle(
              id,
              new Position(startRow, startColumn),
              cells.size(),
              orientation
      ));
    }

    // Ellenőrizzük, hogy a céljárművek szabályosan szerepelnek-e.
    validateTargetVehicle(vehicles, exits);

    return new Board(rows, columns, vehicles, exits);
  }

  /**
   * Ellenőrzi, hogy mindkét céljármű szabályosan szerepel-e a pályán.
   *
   * @param vehicles a pályán létrehozott járművek
   * @param exits a pályán található kijáratok
   * @throws MapParserException ha valamelyik céljármű érvénytelen
   */
  private void validateTargetVehicle(
          List<Vehicle> vehicles,
          List<Exit> exits
  ) {
    validateTargetVehicle(vehicles, exits, 'A');
    validateTargetVehicle(vehicles, exits, 'B');
  }

  /**
   * Ellenőrzi a megadott céljármű jelenlétét, tájolását és kijáratát.
   *
   * @param vehicles a pályán létrehozott járművek
   * @param exits a pályán található kijáratok
   * @param targetId az ellenőrizendő céljármű azonosítója
   * @throws MapParserException ha a céljármű hiányzik, nem vízszintes,
   *                            vagy a sorában nincs kijárat
   */
  private void validateTargetVehicle(
          List<Vehicle> vehicles,
          List<Exit> exits,
          char targetId
  ) {
    Vehicle targetVehicle = null;

    for (Vehicle vehicle : vehicles) {
      if (vehicle.getId() == targetId) {
        targetVehicle = vehicle;
        break;
      }
    }

    if (targetVehicle == null) {
      throw new MapParserException(
              "A pályán nincs " + targetId + " jármű."
      );
    }

    String targetLabel = targetId == 'A' ? "Az A" : "A B";

    if (targetVehicle.getOrientation() != Orientation.HORIZONTAL) {
      throw new MapParserException(
              targetLabel + " járműnek vízszintesnek kell lennie."
      );
    }

    boolean hasExitInTargetRow = false;

    for (Exit exit : exits) {
      if (exit.getRow() == targetVehicle.getPosition().getRow()) {
        hasExitInTargetRow = true;
        break;
      }
    }

    if (!hasExitInTargetRow) {
      throw new MapParserException(
              targetLabel + " jármű sorában nincs kijárat."
      );
    }

    // A két céljármű nem osztozhat ugyanazon a kijárati soron.
    if (targetId == 'B') {
      for (Vehicle vehicle : vehicles) {
        if (vehicle.getId() == 'A'
                && vehicle.getPosition().getRow()
                == targetVehicle.getPosition().getRow()) {
          throw new MapParserException(
                  "Az A és B céljárműnek külön sorban kell lennie."
          );
        }
      }
    }
  }

  /**
   * Ellenőrzi a pályasorok formátumát.
   *
   * @param mapLines a pálya szöveges sorai
   * @throws MapParserException ha a pálya formátuma érvénytelen
   */
  @Override
  public void validateMap(List<String> mapLines) {
    validator.validateMap(mapLines);
  }
}