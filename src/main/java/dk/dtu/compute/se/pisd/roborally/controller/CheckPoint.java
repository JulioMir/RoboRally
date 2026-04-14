package dk.dtu.compute.se.pisd.roborally.controller;

import dk.dtu.compute.se.pisd.roborally.model.Space;
import org.jetbrains.annotations.NotNull;

/**
 * This class represents a checkpoint on a space.
 *
 * @author Ekkart Kindler, ekki@dtu.dk
 */
public class CheckPoint extends FieldAction {

    private int number;

    private boolean last;

    /**
     * Returns this checkpoint's sequence number.
     *
     * @return the checkpoint number
     */
    public int getNumber() {
        return number;
    }

    /**
     * Sets this checkpoint's sequence number.
     *
     * @param number the checkpoint number
     */
    public void setNumber(int number) {
        this.number = number;
    }

    /**
     * Returns whether this checkpoint is the final checkpoint on the board.
     *
     * @return true if this is the final checkpoint
     */
    public boolean isLast() {
        return last;
    }

    /**
     * Marks whether this checkpoint is the final checkpoint on the board.
     *
     * @param last true if this is the final checkpoint
     */
    public void setLast(boolean last) {
        this.last = last;
    }

    /**
     * Collects this checkpoint for the robot on the space if it is the next
     * checkpoint in sequence. Collecting the final checkpoint ends the game.
     *
     * @param gameController the game controller used to finish the game
     * @param space the space containing this checkpoint
     * @return true if the checkpoint was collected
     */
    @Override
    public boolean doAction(@NotNull GameController gameController, @NotNull Space space) {
        if (space.getPlayer() != null) {
            int nextCheckpoint = space.getPlayer().getCheckpoints() + 1;
            if (number == nextCheckpoint) {
                space.getPlayer().setCheckpoints(number);
                if (last) {
                    gameController.finishGame(space.getPlayer());
                }
                return true;
            }
        }
        return false;
    }
}
