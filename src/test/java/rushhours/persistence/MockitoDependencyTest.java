package rushhours.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import rushhours.model.score.PlayerScore;

/**
 * Ellenőrzi, hogy a Mockito-val helyettesíthető a ranglistatároló.
 */

class MockitoDependencyTest {

  private static final Logger LOGGER =
          LoggerFactory.getLogger(MockitoDependencyTest.class);

  /**
   * Teszteli a ranglistatároló mockolását és metódushívásának ellenőrzését.
   */

  @Test
  void canMockPlayerScoreRepository() {
    // Létrehozunk egy próbaverziót a ponttároló interfészéből.
    PlayerScoreRepositoryInterface repository =
            mock(PlayerScoreRepositoryInterface.class);

    List<PlayerScore> expectedScores =
            List.of(new PlayerScore("Anna", 1));

    // Beállítjuk, hogy a próbaverzió mit adjon vissza.
    when(repository.getHighScores()).thenReturn(expectedScores);

    // Meghívjuk, majd ellenőrizzük a választ és a hívást.
    List<PlayerScore> actualScores = repository.getHighScores();

    assertEquals(expectedScores, actualScores);
    verify(repository).getHighScores();

    LOGGER.info("A Mockito sikeresen létrehozta és ellenőrizte a mockot.");
  }
}