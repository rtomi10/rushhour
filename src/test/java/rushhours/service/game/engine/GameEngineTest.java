package rushhours.service.game.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import rushhours.exception.GameEngineException;
import rushhours.model.board.Board;
import rushhours.model.movement.Move;
import rushhours.model.movement.Position;
import rushhours.service.game.service.GameServiceInterface;
import rushhours.service.game.strategy.PlayerStrategyInterface;

/**
 * A GameEngine gépi lépésének kiválasztását és végrehajtását teszteli.
 */

class GameEngineTest {

  private static final Logger LOGGER =
          LoggerFactory.getLogger(GameEngineTest.class);

  @Test
  void executesSelectedAiMove() {
    GameServiceInterface gameService = mock(GameServiceInterface.class);
    PlayerStrategyInterface aiStrategy = mock(PlayerStrategyInterface.class);
    Board currentBoard = mock(Board.class);
    Board updatedBoard = mock(Board.class);

    Move move = new Move(
            new Position(0, 0),
            new Position(0, 1)
    );
    Map<Character, List<Move>> legalMoves =
            Map.of('A', List.of(move));

    when(gameService.getLegalMoves(currentBoard)).thenReturn(legalMoves);
    when(aiStrategy.chooseMove(legalMoves)).thenReturn(Optional.of(move));
    when(gameService.moveVehicle(
            currentBoard,
            move.from(),
            move.to()
    )).thenReturn(updatedBoard);

    GameEngine engine = new GameEngine(gameService, aiStrategy);
    GameEngine.AiTurn result = engine.performAiTurn(currentBoard);

    assertSame(updatedBoard, result.board());
    assertEquals(Optional.of(move), result.move());
    verify(gameService).moveVehicle(
            currentBoard,
            move.from(),
            move.to()
    );

    LOGGER.info("A GameEngine végrehajtotta a kiválasztott AI-lépést.");
  }

  @Test
  void keepsBoardUnchangedWhenAiHasNoMove() {
    GameServiceInterface gameService = mock(GameServiceInterface.class);
    PlayerStrategyInterface aiStrategy = mock(PlayerStrategyInterface.class);
    Board board = mock(Board.class);
    Map<Character, List<Move>> legalMoves = Map.of();

    when(gameService.getLegalMoves(board)).thenReturn(legalMoves);
    when(aiStrategy.chooseMove(legalMoves)).thenReturn(Optional.empty());

    GameEngine engine = new GameEngine(gameService, aiStrategy);
    GameEngine.AiTurn result = engine.performAiTurn(board);

    assertSame(board, result.board());
    assertEquals(Optional.empty(), result.move());
    verifyNoInteractionsAfterMove(gameService, aiStrategy, board);

    LOGGER.info("A GameEngine változatlanul hagyta a táblát, amikor az AI nem tudott lépni.");
  }

  @Test
  void rejectsNullBoard() {
    GameServiceInterface gameService = mock(GameServiceInterface.class);
    PlayerStrategyInterface aiStrategy = mock(PlayerStrategyInterface.class);
    GameEngine engine = new GameEngine(gameService, aiStrategy);

    assertThrows(
            GameEngineException.class,
            () -> engine.performAiTurn(null)
    );
    verifyNoInteractions(gameService, aiStrategy);

    LOGGER.info("A GameEngine elutasította a null táblát.");
  }

  @Test
  void rejectsNullDependencies() {
    GameServiceInterface gameService = mock(GameServiceInterface.class);
    PlayerStrategyInterface aiStrategy = mock(PlayerStrategyInterface.class);

    assertThrows(
            GameEngineException.class,
            () -> new GameEngine(null, aiStrategy)
    );
    assertThrows(
            GameEngineException.class,
            () -> new GameEngine(gameService, null)
    );

    LOGGER.info("A GameEngine elutasította a null függőséget.");
  }

  private void verifyNoInteractionsAfterMove(
          GameServiceInterface gameService,
          PlayerStrategyInterface aiStrategy,
          Board board
  ) {
    verify(gameService).getLegalMoves(board);
    verify(aiStrategy).chooseMove(Map.of());
  }
}