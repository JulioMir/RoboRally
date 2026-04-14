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

    public int getNumber() {
        return number;
    }

    public void setNumber(int number) {
        this.number = number;
    }

    public boolean isLast() {
        return last;
    }

    public void setLast(boolean last) {
        this.last = last;
    }

    @Override
    public boolean doAction(@NotNull GameController gameController, @NotNull Space space) {
        if (space.getPlayer() != null) {
            int nextCheckpoint = space.getPlayer().getCheckpoints() + 1;
            if (number == nextCheckpoint) {
                space.getPlayer().setCheckpoints(number);
                return true;
            }
        }
        return false;
    }
}
