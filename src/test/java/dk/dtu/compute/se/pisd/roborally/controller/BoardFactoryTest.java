package dk.dtu.compute.se.pisd.roborally.controller;

import dk.dtu.compute.se.pisd.roborally.model.Board;
import dk.dtu.compute.se.pisd.roborally.model.Space;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.List;

class BoardFactoryTest {

    @Test
    void getBoardNamesContainsDefaultBoard() {
        List<String> boardNames = BoardFactory.getInstance().getBoardNames();

        Assertions.assertTrue(boardNames.contains("defaultboard"), "The default board should be selectable.");
        Assertions.assertTrue(boardNames.contains("loopboard"), "A second board should be selectable.");
        Assertions.assertTrue(boardNames.size() >= 2, "At least two boards should be available.");
    }

    @Test
    void createBoardLoadsDefaultBoardFromResources() {
        Board board = BoardFactory.getInstance().createBoard("defaultboard");

        Assertions.assertNotNull(board, "The board factory should return a board instance.");
        Assertions.assertEquals("defaultboard", board.boardName, "The default board name should be preserved.");

        Space checkPointSpace = board.getSpace(4, 0);
        Assertions.assertEquals(1, checkPointSpace.getActions().size(), "The checkpoint on the default board should be loaded.");
        Assertions.assertTrue(checkPointSpace.getActions().get(0) instanceof CheckPoint, "Checkpoint actions should be deserialized.");
    }

    @Test
    void createBoardLoadsSecondBoardFromResources() {
        Board board = BoardFactory.getInstance().createBoard("loopboard");

        Assertions.assertNotNull(board, "The board factory should return the second board instance.");
        Assertions.assertEquals("loopboard", board.boardName, "The second board name should be preserved.");

        Space checkPointSpace = board.getSpace(7, 1);
        Assertions.assertEquals(1, checkPointSpace.getActions().size(), "The final checkpoint on the second board should be loaded.");
        Assertions.assertTrue(checkPointSpace.getActions().get(0) instanceof CheckPoint, "Second-board checkpoints should be deserialized.");
    }
}
