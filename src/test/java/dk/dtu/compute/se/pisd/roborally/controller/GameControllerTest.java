package dk.dtu.compute.se.pisd.roborally.controller;

import dk.dtu.compute.se.pisd.roborally.model.Board;
import dk.dtu.compute.se.pisd.roborally.model.Command;
import dk.dtu.compute.se.pisd.roborally.model.CommandCard;
import dk.dtu.compute.se.pisd.roborally.model.Heading;
import dk.dtu.compute.se.pisd.roborally.model.Phase;
import dk.dtu.compute.se.pisd.roborally.model.Player;
import dk.dtu.compute.se.pisd.roborally.model.Space;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class GameControllerTest {

    private final int TEST_WIDTH = 8;
    private final int TEST_HEIGHT = 8;

    private GameController gameController;

    @BeforeEach
    void setUp() {
        Board board = new Board(TEST_WIDTH, TEST_HEIGHT);
        gameController = new GameController(board);
        for (int i = 0; i < 6; i++) {
            Player player = new Player(board, null,"Player " + i);
            board.addPlayer(player);
            player.setSpace(board.getSpace(i, i));
            player.setHeading(Heading.values()[i % Heading.values().length]);
        }
        board.setCurrentPlayer(board.getPlayer(0));
    }

    @AfterEach
    void tearDown() {
        gameController = null;
    }

    /**
     * Test for Assignment 6a (can be deleted later once Assignment 6a was shown to the teacher)
     */
    @Test
    void testV1() {
        Board board = gameController.board;

        Player player1 = board.getCurrentPlayer();
        Player player2 = board.getPlayer(1);
        gameController.moveCurrentPlayerToSpace(board.getSpace(0, 4));

        Assertions.assertEquals(player1, board.getSpace(0, 4).getPlayer(), "Player " + player1.getName() + " should be on Space (0,4)!");
        Assertions.assertNull(board.getSpace(0, 0).getPlayer(), "Space (0,0) should be empty!");
        Assertions.assertEquals(player2, board.getCurrentPlayer(), "Current player should be " + player2.getName() +"!");
        Assertions.assertTrue(board.getStatusMessage().contains("Moves = 1"), "The status message should show the move counter.");
    }

    @Test
    void moveCurrentPlayerToSpaceUpdatesCounterOnlyOnSuccessfulMove() {
        Board board = gameController.board;
        Player player1 = board.getCurrentPlayer();

        gameController.moveCurrentPlayerToSpace(board.getSpace(0, 4));

        Assertions.assertEquals(1, board.getMoveCounter(), "Successful moves should increment the move counter.");
        Assertions.assertEquals(player1, board.getSpace(0, 4).getPlayer(), "Player should be moved to the free target space.");

        Player player2 = board.getCurrentPlayer();
        gameController.moveCurrentPlayerToSpace(board.getSpace(0, 4));

        Assertions.assertEquals(1, board.getMoveCounter(), "Blocked moves must not increment the move counter.");
        Assertions.assertEquals(player2, board.getCurrentPlayer(), "Current player should stay unchanged when no move happens.");
        Assertions.assertEquals(player2, board.getSpace(1, 1).getPlayer(), "Blocked move must leave the player on the original space.");
    }

    @Test
    void moveForward() {
        Board board = gameController.board;
        Player current = board.getCurrentPlayer();

        gameController.moveForward(current);

        Assertions.assertEquals(current, board.getSpace(0, 1).getPlayer(), "Player " + current.getName() + " should beSpace (0,1)!");
        Assertions.assertEquals(Heading.SOUTH, current.getHeading(), "Player 0 should be heading SOUTH!");
        Assertions.assertNull(board.getSpace(0, 0).getPlayer(), "Space (0,0) should be empty!");
    }

    @Test
    void moveForwardDoesNotCrossWall() {
        Board board = gameController.board;
        Player current = board.getCurrentPlayer();
        board.getSpace(0, 0).getWalls().add(Heading.SOUTH);

        gameController.moveForward(current);

        Assertions.assertEquals(current, board.getSpace(0, 0).getPlayer(), "A wall on the current space should block forward movement.");
        Assertions.assertNull(board.getSpace(0, 1).getPlayer(), "The blocked target space should remain empty.");
    }

    @Test
    void moveForwardPushesSingleRobot() {
        Board board = gameController.board;
        Player current = board.getCurrentPlayer();
        Player blocking = board.getPlayer(1);
        blocking.setSpace(board.getSpace(0, 1));

        gameController.moveForward(current);

        Assertions.assertEquals(current, board.getSpace(0, 1).getPlayer(), "Moving player should take the pushed robot's old space.");
        Assertions.assertEquals(blocking, board.getSpace(0, 2).getPlayer(), "Blocking robot should be pushed forward.");
    }

    @Test
    void moveForwardDoesNotPushWhenChainBlocked() {
        Board board = gameController.board;
        Player current = board.getCurrentPlayer();
        Player blocking = board.getPlayer(1);
        blocking.setSpace(board.getSpace(0, 1));
        board.getSpace(0, 1).getWalls().add(Heading.SOUTH);

        gameController.moveForward(current);

        Assertions.assertEquals(current, board.getSpace(0, 0).getPlayer(), "Move should fail if the pushed robot is blocked by a wall.");
        Assertions.assertEquals(blocking, board.getSpace(0, 1).getPlayer(), "Blocking robot should remain in place when push fails.");
    }

    @Test
    void fastForwardMovesTwoSpacesWhenPathIsClear() {
        Board board = gameController.board;
        Player current = board.getCurrentPlayer();

        gameController.fastForward(current);

        Assertions.assertEquals(current, board.getSpace(0, 2).getPlayer(), "Fast forward should move two spaces when both steps are free.");
        Assertions.assertNull(board.getSpace(0, 0).getPlayer(), "Old space should be empty after fast forward.");
    }

    @Test
    void fastForwardStopsWhenSecondStepIsBlockedByWall() {
        Board board = gameController.board;
        Player current = board.getCurrentPlayer();
        board.getSpace(0, 1).getWalls().add(Heading.SOUTH);

        gameController.fastForward(current);

        Assertions.assertEquals(current, board.getSpace(0, 1).getPlayer(), "Fast forward should stop after the first move when the second move is blocked.");
        Assertions.assertNull(board.getSpace(0, 2).getPlayer(), "The blocked second target space should stay empty.");
    }

    @Test
    void moveBackMovesPlayerOppositeToHeading() {
        Board board = gameController.board;
        Player current = board.getPlayer(1);
        current.setHeading(Heading.SOUTH);

        gameController.moveBack(current);

        Assertions.assertEquals(current, board.getSpace(1, 0).getPlayer(), "Player should move one space backwards relative to its heading.");
        Assertions.assertNull(board.getSpace(1, 1).getPlayer(), "Old space should be empty after moving back.");
    }

    @Test
    void moveBackDoesNotCrossWall() {
        Board board = gameController.board;
        Player current = board.getCurrentPlayer();
        current.setHeading(Heading.SOUTH);

        gameController.moveBack(current);

        Assertions.assertEquals(current, board.getSpace(0, 0).getPlayer(), "The board edge should block backward movement.");
    }

    @Test
    void moveForwardDoesNotLeaveBoard() {
        Board board = gameController.board;
        Player current = board.getPlayer(2);
        current.setSpace(board.getSpace(2, 0));
        current.setHeading(Heading.NORTH);

        gameController.moveForward(current);

        Assertions.assertEquals(current, board.getSpace(2, 0).getPlayer(), "The board edge should block movement instead of wrapping.");
    }

    @Test
    void turningCommandsUpdateHeading() {
        Board board = gameController.board;
        Player current = board.getCurrentPlayer();

        gameController.turnRight(current);
        Assertions.assertEquals(Heading.EAST, current.getHeading(), "Turning right from SOUTH should face EAST.");

        gameController.turnLeft(current);
        Assertions.assertEquals(Heading.SOUTH, current.getHeading(), "Turning left should restore the original heading.");

        gameController.uTurn(current);
        Assertions.assertEquals(Heading.NORTH, current.getHeading(), "U-turn should reverse the heading.");
    }

    @Test
    void finishProgrammingPhaseSwitchesToActivation() {
        Board board = gameController.board;
        gameController.startProgrammingPhase();

        for (int i = 0; i < board.getPlayersNumber(); i++) {
            Player player = board.getPlayer(i);
            for (int register = 0; register < Player.NO_REGISTERS; register++) {
                player.getProgramField(register).setCard(new CommandCard(Command.FORWARD));
            }
        }

        gameController.finishProgrammingPhase();

        Assertions.assertEquals(Phase.ACTIVATION, board.getPhase(), "The board should switch to activation phase.");
        Assertions.assertEquals(board.getPlayer(0), board.getCurrentPlayer(), "Activation should start with player 0.");
        Assertions.assertEquals(0, board.getStep(), "Activation should start at register 0.");
        Assertions.assertTrue(board.getPlayer(0).getProgramField(0).isVisible(), "The current register should be visible.");
        Assertions.assertFalse(board.getPlayer(0).getProgramField(1).isVisible(), "Later registers should stay hidden.");
    }

    @Test
    void conveyorBeltMovesRobotAfterAllPlayersExecutedRegister() {
        Board board = gameController.board;
        Player player0 = board.getPlayer(0);
        Player player1 = board.getPlayer(1);
        player0.setSpace(board.getSpace(0, 0));
        player1.setSpace(board.getSpace(7, 7));

        ConveyorBelt conveyorBelt = new ConveyorBelt();
        conveyorBelt.setHeading(Heading.EAST);
        board.getSpace(0, 1).getActions().add(conveyorBelt);

        gameController.startProgrammingPhase();
        player0.getProgramField(0).setCard(new CommandCard(Command.FORWARD));
        player1.getProgramField(0).setCard(new CommandCard(Command.RIGHT));
        gameController.finishProgrammingPhase();
        for (int i = 0; i < board.getPlayersNumber(); i++) {
            gameController.executeStep();
        }

        Assertions.assertEquals(player0, board.getSpace(1, 1).getPlayer(), "Conveyor belt should move the robot after the register is finished.");
    }

    @Test
    void conveyorBeltDoActionReportsWhetherRobotMoved() {
        Board board = gameController.board;
        Player player = board.getCurrentPlayer();
        ConveyorBelt conveyorBelt = new ConveyorBelt();
        conveyorBelt.setHeading(Heading.SOUTH);

        Assertions.assertTrue(conveyorBelt.doAction(gameController, player.getSpace()), "A conveyor belt should move a robot when movement is possible.");
        Assertions.assertFalse(conveyorBelt.doAction(gameController, board.getSpace(7, 7)), "A conveyor belt should do nothing on an empty space.");
    }

    @Test
    void checkpointsMustBeCollectedInOrder() {
        Board board = gameController.board;
        Player player = board.getCurrentPlayer();
        Space currentSpace = player.getSpace();

        CheckPoint second = new CheckPoint();
        second.setNumber(2);
        board.getSpace(0, 0).getActions().add(second);
        second.doAction(gameController, board.getSpace(0, 0));
        Assertions.assertEquals(0, player.getCheckpoints(), "A higher checkpoint should not count before lower checkpoints.");

        CheckPoint first = new CheckPoint();
        first.setNumber(1);
        first.doAction(gameController, currentSpace);
        Assertions.assertEquals(1, player.getCheckpoints(), "The first checkpoint should be counted.");

        second.doAction(gameController, board.getSpace(0, 0));
        Assertions.assertEquals(2, player.getCheckpoints(), "The next checkpoint should count after the previous one was reached.");

        Assertions.assertFalse(first.doAction(gameController, board.getSpace(7, 7)), "A checkpoint should do nothing on an empty space.");
    }

    @Test
    void finalCheckpointFinishesGameOnlyAfterPreviousCheckpoints() {
        Board board = gameController.board;
        Player player = board.getCurrentPlayer();

        CheckPoint finalCheckpoint = new CheckPoint();
        finalCheckpoint.setNumber(2);
        finalCheckpoint.setLast(true);

        finalCheckpoint.doAction(gameController, player.getSpace());

        Assertions.assertEquals(Phase.INITIALISATION, board.getPhase(), "The game should not finish before previous checkpoints are collected.");
        Assertions.assertNull(board.getWinner(), "There should be no winner before the final checkpoint is collected in order.");

        CheckPoint firstCheckpoint = new CheckPoint();
        firstCheckpoint.setNumber(1);
        firstCheckpoint.doAction(gameController, player.getSpace());
        finalCheckpoint.doAction(gameController, player.getSpace());

        Assertions.assertEquals(Phase.FINISHED, board.getPhase(), "The game should finish when the last checkpoint is collected in order.");
        Assertions.assertEquals(player, board.getWinner(), "The player collecting the final checkpoint should be the winner.");
        Assertions.assertEquals(player.getName() + " has won this game!", board.getStatusMessage(), "The status should announce the winner.");
    }

    @Test
    void leftOrRightCommandPausesActivationUntilPlayerChoosesOption() {
        Board board = gameController.board;
        Player player = board.getPlayer(0);

        gameController.startProgrammingPhase();
        for (int i = 0; i < board.getPlayersNumber(); i++) {
            Player nextPlayer = board.getPlayer(i);
            for (int register = 0; register < Player.NO_REGISTERS; register++) {
                nextPlayer.getProgramField(register).setCard(null);
            }
        }
        player.getProgramField(0).setCard(new CommandCard(Command.LEFT_OR_RIGHT));
        gameController.finishProgrammingPhase();

        gameController.executeStep();

        Assertions.assertEquals(Phase.PLAYER_INTERACTION, board.getPhase(), "Interactive cards should pause activation.");
        Assertions.assertEquals(player, board.getCurrentPlayer(), "The current player must choose the interactive option.");
        Assertions.assertEquals(0, board.getStep(), "The current register should not advance before the choice.");
        Assertions.assertTrue(gameController.getInteractiveCommandOptions(player).contains(Command.LEFT), "Turning left should be offered.");
        Assertions.assertTrue(gameController.getInteractiveCommandOptions(player).contains(Command.RIGHT), "Turning right should be offered.");

        gameController.executeInteractiveCommand(Command.LEFT);

        Assertions.assertEquals(Heading.WEST, player.getHeading(), "The selected option should be executed.");
        Assertions.assertEquals(Phase.ACTIVATION, board.getPhase(), "Activation should resume after the choice.");
        Assertions.assertEquals(board.getPlayer(1), board.getCurrentPlayer(), "Activation should continue with the next player.");
        Assertions.assertEquals(0, board.getStep(), "Only the current player's register should be completed.");
    }

}
