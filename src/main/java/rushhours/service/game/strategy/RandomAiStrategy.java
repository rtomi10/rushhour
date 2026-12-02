package rushhours.service.game.strategy;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import rushhours.exception.RandomAiStrategyException;
import rushhours.model.movement.Move;

/**
 * Véletlenszerűen választ egy mozgatható járművet és egy szabályos lépést.
 */
public class RandomAiStrategy implements PlayerStrategyInterface {

  private final Random random = new Random();

  /**
   * Véletlenszerűen kiválaszt egy lépést a megadott lehetőségek közül.
   *
   * @param legalMoves járművenként csoportosított szabályos lépések
   * @return a kiválasztott lépés, vagy üres érték, ha nincs szabályos lépés
   * @throws RandomAiStrategyException ha a megadott lista null elemet
   *                                   vagy üres lépéslistát tartalmaz
   */
  @Override
  public Optional<Move> chooseMove(
          Map<Character, List<Move>> legalMoves
  ) {
    if (legalMoves == null) {
      throw new RandomAiStrategyException(
              "A szabályos lépések mapje nem lehet null."
      );
    }

    // Az üres map azt jelenti, hogy egyik jármű sem tud lépni.
    if (legalMoves.isEmpty()) {
      return Optional.empty();
    }

    // A map csak olyan járműveket tartalmazhat,
    // amelyekhez tartozik legalább egy szabályos lépés.
    for (Map.Entry<Character, List<Move>> entry
            : legalMoves.entrySet()) {
      if (entry.getKey() == null
              || entry.getValue() == null
              || entry.getValue().isEmpty()) {
        throw new RandomAiStrategyException(
                "Minden járműhöz legalább egy lépésnek kell tartoznia."
        );
      }
    }

    // Először kiválasztunk egy mozgatható járművet.
    List<Character> vehicleIds =
            new ArrayList<>(legalMoves.keySet());
    char selectedVehicle =
            vehicleIds.get(random.nextInt(vehicleIds.size()));

    // Ezután kiválasztjuk az adott jármű egyik szabályos lépését.
    List<Move> moves = legalMoves.get(selectedVehicle);
    Move selectedMove = moves.get(random.nextInt(moves.size()));

    return Optional.of(selectedMove);
  }
}