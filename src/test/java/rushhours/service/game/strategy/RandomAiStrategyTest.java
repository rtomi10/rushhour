package rushhours.service.game.strategy;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import rushhours.exception.RandomAiStrategyException;
import rushhours.model.movement.Move;
import rushhours.model.movement.Position;

/**
 * A véletlenszerű AI-lépésválasztás működését teszteli.
 */

class RandomAiStrategyTest {

  private final RandomAiStrategy strategy = new RandomAiStrategy();

  /**
   * Ellenőrzi, hogy az AI a megadott szabályos lépések egyikét választja.
   */

  @Test
  void returnsOneOfTheLegalMoves() {
    // Előkészítünk több szabályos lépést két járműhöz.
    Move moveA1 = new Move(new Position(0, 1), new Position(0, 0));
    Move moveA2 = new Move(new Position(0, 1), new Position(0, 2));
    Move moveB1 = new Move(new Position(1, 0), new Position(2, 0));

    Map<Character, List<Move>> legalMoves = Map.of(
            'A', List.of(moveA1, moveA2),
            'B', List.of(moveB1)
    );

    Optional<Move> selected = strategy.chooseMove(legalMoves);

    // A választás létezik, és szerepel a megengedett lépések között.
    assertTrue(selected.isPresent());
    assertTrue(
            List.of(moveA1, moveA2, moveB1).contains(selected.get())
    );
  }

  /**
   * Ellenőrzi, hogy az AI üres értéket ad vissza lépés nélkül.
   */

  @Test
  void returnsEmptyWhenThereAreNoLegalMoves() {
    // Ha egyik jármű sem tud lépni, az AI sem választhat lépést.
    Optional<Move> selected = strategy.chooseMove(Map.of());

    assertTrue(selected.isEmpty());
  }

  /**
   * Ellenőrzi, hogy az egyetlen elérhető lépést választja.
   */

  @Test
  void returnsTheOnlyAvailableMove() {
    Move onlyMove = new Move(
            new Position(0, 1),
            new Position(0, 0)
    );

    Optional<Move> selected = strategy.chooseMove(
            Map.of('A', List.of(onlyMove))
    );

    assertSame(onlyMove, selected.orElseThrow());
  }

  /**
   * Ellenőrzi, hogy a null lépéslista kivételt eredményez.
   */

  @Test
  void throwsWhenLegalMovesIsNull() {
    assertThrows(
            RandomAiStrategyException.class,
            () -> strategy.chooseMove(null)
    );
  }

  /**
   * Ellenőrzi, hogy az üres jármű-lépéslista kivételt eredményez.
   */

  @Test
  void throwsWhenVehicleHasNoMoves() {
    Map<Character, List<Move>> invalidMoves =
            Map.of('A', List.of());

    assertThrows(
            RandomAiStrategyException.class,
            () -> strategy.chooseMove(invalidMoves)
    );
  }

  /**
   * Ellenőrzi, hogy null jármű-lépéslista esetén kivétel keletkezik.
   */

  @Test
  void throwsWhenVehicleMoveListIsNull() {
    Map<Character, List<Move>> invalidMoves = new HashMap<>();
    invalidMoves.put('A', null);

    assertThrows(
            RandomAiStrategyException.class,
            () -> strategy.chooseMove(invalidMoves)
    );
  }
  
}