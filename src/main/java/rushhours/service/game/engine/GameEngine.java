package rushhours.service.game.engine;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import rushhours.exception.GameEngineException;
import rushhours.model.board.Board;
import rushhours.model.movement.Move;
import rushhours.model.movement.Position;
import rushhours.service.game.service.GameService;
import rushhours.service.game.service.GameServiceInterface;
import rushhours.service.game.strategy.PlayerStrategyInterface;
import rushhours.service.game.strategy.RandomAiStrategy;

/**
 * Végrehajtja a gépi játékos egy lépését.
 */
public final class GameEngine {

  private final GameServiceInterface gameService;
  private final PlayerStrategyInterface aiStrategy;

  /**
   * Létrehozza az alapértelmezett játékmotort.
   */
  public GameEngine() {
    this(new GameService(), new RandomAiStrategy());
  }

  /**
   * Létrehozza a játékmotort a megadott szabálykezelővel és stratégiával.
   *
   * @param gameService a lépéseket ellenőrző szolgáltatás
   * @param aiStrategy a gépi játékos lépésválasztási stratégiája
   */
  public GameEngine(
          GameServiceInterface gameService,
          PlayerStrategyInterface aiStrategy
  ) {
    if (gameService == null || aiStrategy == null) {
      throw new GameEngineException(
              "A GameEngine függőségei nem lehetnek null értékűek."
      );
    }

    this.gameService = gameService;
    this.aiStrategy = aiStrategy;
  }

  /**
   * Kiválasztja és végrehajtja a gépi játékos lépését.
   *
   * @param board a jelenlegi tábla
   * @return az új tábla és a kiválasztott lépés; lépés nélkül az eredeti tábla
   */
  public AiTurn performAiTurn(Board board) {
    if (board == null) {
      throw new GameEngineException("A tábla nem lehet null.");
    }

    Map<Character, List<Move>> legalMoves =
            gameService.getLegalMoves(board);
    Optional<Move> selectedMove =
            aiStrategy.chooseMove(legalMoves);

    if (selectedMove.isEmpty()) {
      return new AiTurn(board, Optional.empty());
    }

    Move move = selectedMove.get();
    Board updatedBoard = gameService.moveVehicle(
            board,
            move.from(),
            move.to()
    );

    return new AiTurn(updatedBoard, Optional.of(move));
  }

  /**
   * Végrehajt egy járműlépést.
   *
   * @param board a jelenlegi tábla
   * @param from a jármű kezdőpozíciója
   * @param to a jármű célpozíciója
   * @return az új tábla
   */
  public Board moveVehicle(Board board, Position from, Position to) {
    if (board == null || from == null || to == null) {
      throw new GameEngineException(
              "A tábla és a pozíciók nem lehetnek null értékűek."
      );
    }

    return gameService.moveVehicle(board, from, to);
  }

  /**
   * Megnézi, maradt-e szabályos lépés.
   *
   * @param board a vizsgált tábla
   * @return true, ha van szabályos lépés
   */
  public boolean hasLegalMoves(Board board) {
    if (board == null) {
      throw new GameEngineException("A tábla nem lehet null.");
    }

    return !gameService.getLegalMoves(board).isEmpty();
  }

  /**
   * Visszaadja, hogy a megadott céljármű kijutott-e.
   *
   * @param board a vizsgált tábla
   * @param targetId a céljármű azonosítója
   * @return true, ha a jármű már kijutott
   */
  public boolean hasExited(Board board, char targetId) {
    if (board == null) {
      throw new GameEngineException("A tábla nem lehet null.");
    }

    return gameService.hasExited(board, targetId);
  }

  /**
   * Rögzíti az A vagy B céljármű kijutását, ha elérte a kijáratát.
   *
   * @param board a vizsgált tábla
   * @return a kijutást rögzítő új tábla, vagy az eredeti tábla
   */
  public Board resolveExit(Board board) {
    if (board == null) {
      throw new GameEngineException("A tábla nem lehet null.");
    }

    if (gameService.canExit(board, 'A')) {
      return gameService.exitVehicle(board, 'A');
    }

    if (gameService.canExit(board, 'B')) {
      return gameService.exitVehicle(board, 'B');
    }

    return board;
  }

  /**
   * A gépi lépés utáni táblát és a végrehajtott lépést tartalmazza.
   *
   * @param board a gépi lépés utáni tábla
   * @param move a gép lépése, vagy üres, ha nem tudott lépni
   */
  public record AiTurn(Board board, Optional<Move> move) {
  }
}