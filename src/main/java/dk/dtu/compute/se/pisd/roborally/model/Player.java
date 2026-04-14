/*
 *  This file is part of the initial project provided for the
 *  course "Project in Software Development (02362)" held at
 *  DTU Compute at the Technical University of Denmark.
 *
 *  Copyright (C) 2019, 2020: Ekkart Kindler, ekki@dtu.dk
 *
 *  This software is free software; you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation; version 2 of the License.
 *
 *  This project is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with this project; if not, write to the Free Software
 *  Foundation, Inc., 59 Temple Place, Suite 330, Boston, MA  02111-1307  USA
 *
 */
package dk.dtu.compute.se.pisd.roborally.model;

import dk.dtu.compute.se.pisd.designpatterns.observer.Subject;
import org.jetbrains.annotations.NotNull;

import static dk.dtu.compute.se.pisd.roborally.model.Heading.SOUTH;

/**
 * Represents a RoboRally player and robot, including command cards, program
 * registers, position, heading, and checkpoint progress.
 *
 * @author Ekkart Kindler, ekki@dtu.dk
 *
 */
public class Player extends Subject {

    final public static int NO_REGISTERS = 5;
    final public static int NO_CARDS = 8;

    final public Board board;

    private String name;
    private String color;

    private Space space;
    private Heading heading = SOUTH;
    private int checkpoints = 0;

    private CommandCardField[] program;
    private CommandCardField[] cards;

    /**
     * Creates a player with empty program registers and card fields.
     *
     * @param board the board this player belongs to
     * @param color the display color for this player
     * @param name the player name
     */
    public Player(@NotNull Board board, String color, @NotNull String name) {
        this.board = board;
        this.name = name;
        this.color = color;

        this.space = null;

        program = new CommandCardField[NO_REGISTERS];
        for (int i = 0; i < program.length; i++) {
            program[i] = new CommandCardField(this);
        }

        cards = new CommandCardField[NO_CARDS];
        for (int i = 0; i < cards.length; i++) {
            cards[i] = new CommandCardField(this);
        }
    }

    /**
     * Returns the player's display name.
     *
     * @return the player name
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the player's display name.
     *
     * @param name the new player name
     */
    public void setName(String name) {
        if (name != null && !name.equals(this.name)) {
            this.name = name;
            notifyChange();
            if (space != null) {
                space.playerChanged();
            }
        }
    }

    /**
     * Returns the player's display color.
     *
     * @return the display color
     */
    public String getColor() {
        return color;
    }

    /**
     * Sets the player's display color.
     *
     * @param color the new display color
     */
    public void setColor(String color) {
        this.color = color;
        notifyChange();
        if (space != null) {
            space.playerChanged();
        }
    }

    /**
     * Returns the space occupied by the player's robot.
     *
     * @return the occupied space, or null if the robot is not on the board
     */
    public Space getSpace() {
        return space;
    }

    /**
     * Places the player's robot on a space and keeps the space occupant
     * reference consistent.
     *
     * @param space the target space, or null to remove the robot from the board
     */
    public void setSpace(Space space) {
        Space oldSpace = this.space;
        if (space != oldSpace &&
                (space == null || space.board == this.board)) {
            this.space = space;
            if (oldSpace != null) {
                oldSpace.setPlayer(null);
            }
            if (space != null) {
                space.setPlayer(this);
            }
            notifyChange();
        }
    }

    /**
     * Returns the robot heading.
     *
     * @return the current heading
     */
    public Heading getHeading() {
        return heading;
    }

    /**
     * Sets the robot heading.
     *
     * @param heading the new heading
     */
    public void setHeading(@NotNull Heading heading) {
        if (heading != this.heading) {
            this.heading = heading;
            notifyChange();
            if (space != null) {
                space.playerChanged();
            }
        }
    }

    /**
     * Returns the highest checkpoint number collected in order.
     *
     * @return the checkpoint progress
     */
    public int getCheckpoints() {
        return checkpoints;
    }

    /**
     * Sets the highest checkpoint number collected in order.
     *
     * @param checkpoints the checkpoint progress
     */
    public void setCheckpoints(int checkpoints) {
        if (checkpoints != this.checkpoints) {
            this.checkpoints = checkpoints;
            notifyChange();
            if (space != null) {
                space.playerChanged();
            }
        }
    }

    /**
     * Returns one program register field.
     *
     * @param i the register index
     * @return the command-card field at that index
     */
    public CommandCardField getProgramField(int i) {
        return program[i];
    }

    /**
     * Returns one card field from the player's hand.
     *
     * @param i the card index
     * @return the command-card field at that index
     */
    public CommandCardField getCardField(int i) {
        return cards[i];
    }

}
