package dk.dtu.compute.se.pisd.roborally.controller;

import dk.dtu.compute.se.pisd.roborally.fileaccess.LoadBoard;
import dk.dtu.compute.se.pisd.roborally.model.Board;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A factory for creating boards. The factory itself is implemented as a singleton.
 *
 * @author Ekkart Kindler, ekki@dtu.dk
 */
// XXX A3: might be used for creating a first slightly more interesting board.
public class BoardFactory {

    private static final String DEFAULT_BOARD_NAME = "defaultboard";
    private static final String SECOND_BOARD_NAME = "loopboard";

    private static final List<String> BOARD_NAMES =
            Collections.unmodifiableList(List.of(DEFAULT_BOARD_NAME, SECOND_BOARD_NAME));

    /**
     * The single instance of this class, which is lazily instantiated on demand.
     */
    static private BoardFactory instance = null;

    /**
     * Constructor for BoardFactory. It is private in order to make the factory a singleton.
     */
    private BoardFactory() {
    }

    /**
     * Returns the single instance of this factory. The instance is lazily
     * instantiated when requested for the first time.
     *
     * @return the single instance of the BoardFactory
     */
    public static BoardFactory getInstance() {
        if (instance == null) {
            instance = new BoardFactory();
        }
        return instance;
    }

    /**
     * Creates a new board of given name of a board, which indicates
     * which type of board should be created. For now the name is ignored.
     *
     * @param name the given name board
     * @return the new board corresponding to that name
     */
    public Board createBoard(String name) {
        String boardName = name;
        if (boardName == null || !getBoardNames().contains(boardName)) {
            boardName = DEFAULT_BOARD_NAME;
        }

        return LoadBoard.loadBoard(boardName);
    }

    /**
     * Returns the names of all boards that can be created by this factory.
     *
     * @return a list with all available board names
     */
    public List<String> getBoardNames() {
        return new ArrayList<>(BOARD_NAMES);
    }

}
