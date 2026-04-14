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

import java.util.ArrayList;
import java.util.List;

import static dk.dtu.compute.se.pisd.roborally.model.Phase.INITIALISATION;

/**
 * This represents a RoboRally game board. Which gives access to
 * all the information of current state of the games. Note that
 * the terms board and game are used almost interchangeably.
 *
 * @author Ekkart Kindler, ekki@dtu.dk
 *
 */
public class Board extends Subject {

    public final int width;

    public final int height;

    public final String boardName;

    private Integer gameId;

    private final Space[][] spaces;

    private final List<Player> players = new ArrayList<>();

    private Player current;

    private Player winner;

    private Phase phase = INITIALISATION;

    private int step = 0;

    private boolean stepMode;

    private int moveCounter = 0;

    /**
     * Creates a board with the given dimensions and resource name.
     *
     * @param width the board width
     * @param height the board height
     * @param boardName the board resource name
     */
    public Board(int width, int height, @NotNull String boardName) {
        this.boardName = boardName;
        this.width = width;
        this.height = height;
        spaces = new Space[width][height];
        for (int x = 0; x < width; x++) {
            for(int y = 0; y < height; y++) {
                Space space = new Space(this, x, y);
                spaces[x][y] = space;
            }
        }
        this.stepMode = false;
    }

    /**
     * Creates a default-named board with the given dimensions.
     *
     * @param width the board width
     * @param height the board height
     */
    public Board(int width, int height) {
        this(width, height, "defaultboard");
    }

    /**
     * Returns the persistent database id for this game, if one has been set.
     *
     * @return the database id, or null for unsaved games
     */
    public Integer getGameId() {
        return gameId;
    }

    /**
     * Sets the persistent database id once.
     *
     * @param gameId the database id
     */
    public void setGameId(int gameId) {
        if (this.gameId == null) {
            this.gameId = gameId;
        } else {
            if (!this.gameId.equals(gameId)) {
                throw new IllegalStateException("A game with a set id may not be assigned a new id!");
            }
        }
    }

    /**
     * Returns the space at the given coordinates.
     *
     * @param x the x coordinate
     * @param y the y coordinate
     * @return the space, or null when the coordinates are outside the board
     */
    public Space getSpace(int x, int y) {
        if (x >= 0 && x < width &&
                y >= 0 && y < height) {
            return spaces[x][y];
        } else {
            return null;
        }
    }

    /**
     * Returns the number of players on this board.
     *
     * @return the player count
     */
    public int getPlayersNumber() {
        return players.size();
    }

    /**
     * Adds a player to this board if the player belongs to this board and is
     * not already registered.
     *
     * @param player the player to add
     */
    public void addPlayer(@NotNull Player player) {
        if (player.board == this && !players.contains(player)) {
            players.add(player);
            notifyChange();
        }
    }

    /**
     * Returns the player at the given turn-order index.
     *
     * @param i the player index
     * @return the player, or null if the index is invalid
     */
    public Player getPlayer(int i) {
        if (i >= 0 && i < players.size()) {
            return players.get(i);
        } else {
            return null;
        }
    }

    /**
     * Returns the player whose turn or activation step is current.
     *
     * @return the current player, or null if none is selected
     */
    public Player getCurrentPlayer() {
        return current;
    }

    /**
     * Sets the current player and notifies observers.
     *
     * @param player the player to make current
     */
    public void setCurrentPlayer(Player player) {
        if (player != this.current && players.contains(player)) {
            this.current = player;
            notifyChange();
        }
    }

    /**
     * Returns the current game phase.
     *
     * @return the current phase
     */
    public Phase getPhase() {
        return phase;
    }

    /**
     * Changes the current game phase and notifies observers.
     *
     * @param phase the new phase
     */
    public void setPhase(Phase phase) {
        if (phase != this.phase) {
            this.phase = phase;
            notifyChange();
        }
    }

    /**
     * Returns the player who has won the game.
     *
     * @return the winner, or null if the game has not been won
     */
    public Player getWinner() {
        return winner;
    }

    /**
     * Sets the player who has won the game and notifies observers.
     *
     * @param winner the winning player, or null to clear the winner
     */
    public void setWinner(Player winner) {
        if (winner != this.winner && (winner == null || players.contains(winner))) {
            this.winner = winner;
            notifyChange();
        }
    }

    /**
     * Returns the active program register index.
     *
     * @return the active register index
     */
    public int getStep() {
        return step;
    }

    /**
     * Sets the active program register index and notifies observers.
     *
     * @param step the active register index
     */
    public void setStep(int step) {
        if (step != this.step) {
            this.step = step;
            notifyChange();
        }
    }

    /**
     * Returns whether activation should pause after one execution step.
     *
     * @return true when step mode is enabled
     */
    public boolean isStepMode() {
        return stepMode;
    }

    /**
     * Sets whether activation should pause after one execution step.
     *
     * @param stepMode true to execute one step at a time
     */
    public void setStepMode(boolean stepMode) {
        if (stepMode != this.stepMode) {
            this.stepMode = stepMode;
            notifyChange();
        }
    }

    /**
     * Returns the number of successful manual test moves made with
     * {@code moveCurrentPlayerToSpace}.
     *
     * @return the manual move counter
     */
    public int getMoveCounter() {
        return moveCounter;
    }

    /**
     * Sets the manual move counter shown in the board status.
     *
     * @param moveCounter the new move counter value
     */
    public void setMoveCounter(int moveCounter) {
        if (moveCounter != this.moveCounter) {
            this.moveCounter = moveCounter;
            notifyChange();
        }
    }

    /**
     * Returns the turn-order index of the given player.
     *
     * @param player the player to look up
     * @return the player index, or -1 if the player is not on this board
     */
    public int getPlayerNumber(@NotNull Player player) {
        if (player.board == this) {
            return players.indexOf(player);
        } else {
            return -1;
        }
    }

    /**
     * Returns the neighbour of the given space of the board in the given heading.
     * The neighbour is returned only, if it can be reached from the given space
     * (no walls or obstacles in either of the involved spaces); otherwise,
     * null will be returned.
     *
     * @param space the space for which the neighbour should be computed
     * @param heading the heading of the neighbour
     * @return the space in the given direction; null if there is no (reachable) neighbour
     */
    public Space getNeighbour(@NotNull Space space, @NotNull Heading heading) {
        if (space.getWalls().contains(heading)) {
            return null;
        }

        int x = space.x;
        int y = space.y;
        switch (heading) {
            case SOUTH:
                y = y + 1;
                break;
            case WEST:
                x = x - 1;
                break;
            case NORTH:
                y = y - 1;
                break;
            case EAST:
                x = x + 1;
                break;
        }

        Space neighbour = getSpace(x, y);
        if (neighbour == null) {
            return null;
        }

        if (neighbour.getWalls().contains(opposite(heading))) {
            return null;
        }

        return neighbour;
    }

    /**
     * Returns the opposite heading.
     *
     * @param heading the heading for which the opposite should be computed
     * @return the opposite heading
     */
    private Heading opposite(@NotNull Heading heading) {
        switch (heading) {
            case NORTH:
                return Heading.SOUTH;
            case SOUTH:
                return Heading.NORTH;
            case EAST:
                return Heading.WEST;
            case WEST:
                return Heading.EAST;
            default:
                assert false;
                return heading;
        }
    }

    /**
     * Returns the text shown in the board status line.
     *
     * @return a status string containing phase, current player, and active register
     */
    public String getStatusMessage() {
        // this is actually a view aspect, but for making assignment V1 easy for
        // the students, this method gives a string representation of the current
        // status of the game

        Player winner = getWinner();
        if (phase == Phase.FINISHED && winner != null) {
            return winner.getName() + " has won this game!";
        }

        Player currentPlayer = getCurrentPlayer();
        String playerName = currentPlayer != null ? currentPlayer.getName() : "<none>";
        String register = phase == Phase.ACTIVATION || phase == Phase.PLAYER_INTERACTION ? Integer.toString(step + 1) : "-";
        return "Phase = " + phase + ", Player = " + playerName + ", Register = " + register + ", Moves = " + moveCounter;
    }

}
