package rushhours.model.score;

import java.util.Objects;
import rushhours.exception.PlayerScoreException;

/**
 * Egy játékos nevét és győzelmeinek számát tárolja.
 */
public final class PlayerScore {

  /**
   * Az adatbázis játékosnév-mezőjével egyező maximális névhossz.
   */
  public static final int MAX_NAME_LENGTH = 255;

  private final String playerName;
  private final int wins;

  /**
   * Létrehoz egy játékospontszámot.
   *
   * @param playerName a játékos neve
   * @param wins       a játékos győzelmeinek száma
   * @throws PlayerScoreException ha a név üres vagy túl hosszú,
   *                              illetve ha a győzelmek száma negatív
   */
  public PlayerScore(String playerName, int wins) {
    if (playerName == null || playerName.isBlank()) {
      throw new PlayerScoreException(
              "A játékos neve nem lehet üres."
      );
    }

    String cleanName = playerName.trim();

    if (cleanName.length() > MAX_NAME_LENGTH) {
      throw new PlayerScoreException(
              "A játékos neve legfeljebb 255 karakter lehet."
      );
    }

    if (wins < 0) {
      throw new PlayerScoreException(
              "A győzelmek száma nem lehet negatív."
      );
    }

    this.playerName = cleanName;
    this.wins = wins;
  }

  /**
   * Visszaadja a játékos nevét.
   *
   * @return a játékos neve
   */
  public String getPlayerName() {
    return playerName;
  }

  /**
   * Visszaadja a játékos győzelmeinek számát.
   *
   * @return a győzelmek száma
   */
  public int getWins() {
    return wins;
  }

  /**
   * Összehasonlítja ezt az eredményt egy másik objektummal.
   *
   * @param object az összehasonlítandó objektum
   * @return true, ha a név és a győzelmek száma is egyezik
   */
  @Override
  public boolean equals(Object object) {
    if (this == object) {
      return true;
    }

    if (!(object instanceof PlayerScore other)) {
      return false;
    }

    return wins == other.wins
            && playerName.equals(other.playerName);
  }

  /**
   * Visszaadja az objektum hash-kódját.
   *
   * @return a név és a győzelmek alapján számított hash-kód
   */
  @Override
  public int hashCode() {
    return Objects.hash(playerName, wins);
  }

  /**
   * Szöveges formában adja vissza a játékos eredményét.
   *
   * @return a játékos nevét és győzelmeinek számát tartalmazó szöveg
   */
  @Override
  public String toString() {
    return "PlayerScore{"
            + "playerName='" + playerName + '\''
            + ", wins=" + wins
            + '}';
  }
}