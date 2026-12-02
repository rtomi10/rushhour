package rushhours.persistence;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import rushhours.exception.PlayerScoreException;
import rushhours.exception.PlayerScoreRepositoryException;
import rushhours.model.score.PlayerScore;

/**
 * H2 adatbázisban tárolja és kérdezi le a játékosok győzelmeit.
 */

public class JdbcPlayerScoreRepository
        implements PlayerScoreRepositoryInterface {

  private static final String DEFAULT_JDBC_URL =
          "jdbc:h2:file:./rush_hours_scores";

  private final String jdbcUrl;

  /**
   * Létrehozza a ranglistatárolót az alapértelmezett adatbázisban.
   *
   * @throws PlayerScoreRepositoryException ha az adatbázistábla
   *                                        nem hozható létre
   */

  public JdbcPlayerScoreRepository() {
    this(DEFAULT_JDBC_URL);
  }

  /**
   * Létrehozza a ranglistatárolót a megadott adatbázis-kapcsolattal.
   *
   * @param jdbcUrl az adatbázis JDBC-elérési útja
   * @throws IllegalArgumentException       ha az elérési út üres
   * @throws PlayerScoreRepositoryException ha az adatbázistábla nem hozható létre
   */

  // A második konstruktorral a tesztek saját adatbázist használhatnak.
  public JdbcPlayerScoreRepository(String jdbcUrl) {
    if (jdbcUrl == null || jdbcUrl.isBlank()) {
      throw new IllegalArgumentException(
              "Az adatbázis URL-je nem lehet üres."
      );
    }

    this.jdbcUrl = jdbcUrl;
    createTable();
  }

  // Első induláskor létrehozza a játékosok tábláját.
  private void createTable() {
    String sql = "CREATE TABLE IF NOT EXISTS player_score ("
            + "player_name VARCHAR(255) PRIMARY KEY, "
            + "wins INT NOT NULL"
            + ")";

    try (Connection connection =
                 DriverManager.getConnection(jdbcUrl);
         Statement statement = connection.createStatement()) {

      statement.execute(sql);

    } catch (SQLException e) {
      throw new PlayerScoreRepositoryException(
              "Nem sikerült létrehozni a játékosok adatbázistábláját.",
              e
      );
    }
  }

  /**
   * Rögzíti a játékos győzelmét, vagy növeli a meglévő győzelmeinek számát.
   *
   * @param playerName a győztes játékos neve
   * @throws PlayerScoreException ha a név üres vagy túl hosszú
   * @throws PlayerScoreRepositoryException ha a győzelem nem menthető el
   */
  @Override
  public void recordWin(String playerName) {
    // A PlayerScore ellenőrzi a nevet, és levágja a szélső szóközöket.
    String cleanName = new PlayerScore(playerName, 0).getPlayerName();

    String updateSql = "UPDATE player_score "
            + "SET wins = wins + 1 "
            + "WHERE player_name = ?";
    String insertSql = "INSERT INTO player_score (player_name, wins) "
            + "VALUES (?, 1)";

    try (Connection connection =
                 DriverManager.getConnection(jdbcUrl);
         PreparedStatement update =
                 connection.prepareStatement(updateSql)) {

      update.setString(1, cleanName);
      int updatedRows = update.executeUpdate();

      // Ha még nincs ilyen játékos, új sort hozunk létre.
      if (updatedRows == 0) {
        try (PreparedStatement insert =
                     connection.prepareStatement(insertSql)) {
          insert.setString(1, cleanName);
          insert.executeUpdate();
        }
      }

    } catch (SQLException e) {
      throw new PlayerScoreRepositoryException(
              "Nem sikerült elmenteni a játékos győzelmét.",
              e
      );
    }
  }

  /**
   * Lekéri a játékosok eredményeit győzelmek szerint csökkenő sorrendben.
   *
   * @return a rendezett játékospontszámok listája
   * @throws PlayerScoreRepositoryException ha az eredmények nem olvashatók be
   */

  @Override
  public List<PlayerScore> getHighScores() {
    String sql = "SELECT player_name, wins "
            + "FROM player_score "
            + "ORDER BY wins DESC, player_name ASC";

    List<PlayerScore> scores = new ArrayList<>();

    try (Connection connection =
                 DriverManager.getConnection(jdbcUrl);
         Statement statement = connection.createStatement();
         ResultSet resultSet = statement.executeQuery(sql)) {

      while (resultSet.next()) {
        scores.add(new PlayerScore(
                resultSet.getString("player_name"),
                resultSet.getInt("wins")
        ));
      }

      return List.copyOf(scores);

    } catch (SQLException e) {
      throw new PlayerScoreRepositoryException(
              "Nem sikerült beolvasni a ranglistát.", e
      );
    }
  }
}