package rushhours.model.movement;

/**
 * Egy lépés irányát és a hozzá tartozó koordinátaváltozásokat tárolja.
 */
public enum Direction {

  /**
   * Egy sort felfelé lép.
   */
  UP(-1, 0),

  /**
   * Egy sort lefelé lép.
   */
  DOWN(1, 0),

  /**
   * Egy oszlopot balra lép.
   */
  LEFT(0, -1),

  /**
   * Egy oszlopot jobbra lép.
   */
  RIGHT(0, 1);

  private final int rowStep;
  private final int columnStep;

  /**
   * Létrehoz egy irányt a sor- és oszlopváltozással.
   *
   * @param rowStep    a sor változása egy lépéskor
   * @param columnStep az oszlop változása egy lépéskor
   */
  Direction(int rowStep, int columnStep) {
    this.rowStep = rowStep;
    this.columnStep = columnStep;
  }

  /**
   * Visszaadja az egy lépéshez tartozó sorváltozást.
   *
   * @return a sor változása
   */
  public int getRowStep() {
    return rowStep;
  }

  /**
   * Visszaadja az egy lépéshez tartozó oszlopváltozást.
   *
   * @return az oszlop változása
   */
  public int getColumnStep() {
    return columnStep;
  }
}