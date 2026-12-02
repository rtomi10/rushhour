package rushhours.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import rushhours.exception.PlayerScoreException;
import rushhours.model.score.PlayerScore;

/**
 * A JDBC ranglistatároló adatmentési és -lekérdezési működését teszteli.
 */

class JdbcPlayerScoreRepositoryTest {

  private JdbcPlayerScoreRepository repository;

  /**
   * Minden teszthez külön, üres memóriabeli adatbázist hoz létre.
   */

  @BeforeEach
  void setUp() {
    String databaseName =
            "scores_" + UUID.randomUUID().toString().replace("-", "");

    repository = new JdbcPlayerScoreRepository(
            "jdbc:h2:mem:" + databaseName + ";DB_CLOSE_DELAY=-1"
    );
  }

  /**
   * Ellenőrzi, hogy az új játékos első győzelme elmentődik.
   */

  @Test
  void recordsFirstWinForNewPlayer() {
    repository.recordWin("Anna");

    assertEquals(
            List.of(new PlayerScore("Anna", 1)),
            repository.getHighScores()
    );
  }

  /**
   * Ellenőrzi, hogy a meglévő játékos győzelmeinek száma növekszik.
   */

  @Test
  void incrementsWinsForExistingPlayer() {
    repository.recordWin("Anna");
    repository.recordWin("Anna");

    assertEquals(
            List.of(new PlayerScore("Anna", 2)),
            repository.getHighScores()
    );
  }

  /**
   * Ellenőrzi, hogy a ranglista győzelmek szerint csökkenő sorrendű.
   */

  @Test
  void returnsPlayersInHighScoreOrder() {
    repository.recordWin("Zita");
    repository.recordWin("Anna");
    repository.recordWin("Béla");
    repository.recordWin("Béla");

    assertEquals(
            List.of(
                    new PlayerScore("Béla", 2),
                    new PlayerScore("Anna", 1),
                    new PlayerScore("Zita", 1)
            ),
            repository.getHighScores()
    );
  }

  /**
   * Ellenőrzi, hogy az üres játékosnevet a tároló elutasítja.
   */

  @Test
  void rejectsBlankPlayerName() {
    assertThrows(
            PlayerScoreException.class,
            () -> repository.recordWin(" ")
    );
  }

  @Test
  void rejectsPlayerNameLongerThanAllowedLength() {
    String tooLongName =
            "A".repeat(PlayerScore.MAX_NAME_LENGTH + 1);

    assertThrows(
            PlayerScoreException.class,
            () -> repository.recordWin(tooLongName)
    );
  }

  @Test
  public void testRecordWinRejectsPlayerNameLongerThan255Characters() {
    String jdbcUrl = "jdbc:h2:mem:long_name_test;DB_CLOSE_DELAY=-1";
    JdbcPlayerScoreRepository repository =
            new JdbcPlayerScoreRepository(jdbcUrl);
    String tooLongName =
            "a".repeat(PlayerScore.MAX_NAME_LENGTH + 1);

    Assertions.assertThrows(
            PlayerScoreException.class,
            () -> repository.recordWin(tooLongName)
    );

    Assertions.assertTrue(repository.getHighScores().isEmpty());
  }

  /**
   * Ellenőrzi, hogy a repository elutasítja a null és üres adatbázis-URL-t.
   */

  @Test
  void rejectsNullAndBlankJdbcUrl() {
    Assertions.assertThrows(
            IllegalArgumentException.class,
            () -> new JdbcPlayerScoreRepository(null)
    );

    Assertions.assertThrows(
            IllegalArgumentException.class,
            () -> new JdbcPlayerScoreRepository(" ")
    );
  }
}