package rushhours.service.game.strategy;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import rushhours.model.movement.Move;

/**
 * A szabályos lépések közül kiválasztandó lépés stratégiáját írja le.
 */
public interface PlayerStrategyInterface {

  /**
   * Kiválaszt egy lépést a megadott szabályos lépések közül.
   *
   * @param legalMoves járművenként csoportosított szabályos lépések
   * @return a kiválasztott lépés, vagy üres érték, ha nincs választható lépés
   */
  Optional<Move> chooseMove(Map<Character, List<Move>> legalMoves);
}