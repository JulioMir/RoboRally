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
package dk.dtu.compute.se.pisd.roborally.controller;

import dk.dtu.compute.se.pisd.roborally.model.*;
import org.jetbrains.annotations.NotNull;

/**
 * Controller for the game flow and for executing robot commands and programs.
 *
 * @author Ekkart Kindler, ekki@dtu.dk
 *
 */
public class GameController {

    final public Board board;

    public GameController(@NotNull Board board) {
        this.board = board;
    }

    /**
     * This is just some dummy controller operation to make a simple move to see something
     * happening on the board. This method should eventually be deleted!
     *
     * @param space the space to which the current player should move
     */
    public void moveCurrentPlayerToSpace(@NotNull Space space)  {
        Player currentPlayer = board.getCurrentPlayer();
        if (currentPlayer == null || space.board != board || space.getPlayer() != null) {
            return;
        }

        currentPlayer.setSpace(space);
        board.setMoveCounter(board.getMoveCounter() + 1);

        int currentPlayerNumber = board.getPlayerNumber(currentPlayer);
        if (currentPlayerNumber >= 0 && board.getPlayersNumber() > 0) {
            int nextPlayerNumber = (currentPlayerNumber + 1) % board.getPlayersNumber();
            board.setCurrentPlayer(board.getPlayer(nextPlayerNumber));
        }
    }

    /**
     * Switches the game to the programming phase, clears all registers, and deals
     * a fresh set of command cards to every player.
     */
    public void startProgrammingPhase() {
        board.setPhase(Phase.PROGRAMMING);
        board.setCurrentPlayer(board.getPlayer(0));
        board.setStep(0);

        for (int i = 0; i < board.getPlayersNumber(); i++) {
            Player player = board.getPlayer(i);
            if (player != null) {
                for (int j = 0; j < Player.NO_REGISTERS; j++) {
                    CommandCardField field = player.getProgramField(j);
                    field.setCard(null);
                    field.setVisible(true);
                }
                for (int j = 0; j < Player.NO_CARDS; j++) {
                    CommandCardField field = player.getCardField(j);
                    field.setCard(generateRandomCommandCard());
                    field.setVisible(true);
                }
            }
        }
    }

    /**
     * Creates a random command card for the current command set.
     *
     * @return a randomly chosen command card
     */
    private CommandCard generateRandomCommandCard() {
        Command[] commands = Command.values();
        int random = (int) (Math.random() * commands.length);
        return new CommandCard(commands[random]);
    }

    /**
     * Switches the game from programming to activation mode and reveals the first register.
     */
    public void finishProgrammingPhase() {
        makeProgramFieldsInvisible();
        makeProgramFieldsVisible(0);
        board.setPhase(Phase.ACTIVATION);
        board.setCurrentPlayer(board.getPlayer(0));
        board.setStep(0);
    }

    /**
     * Makes the given register visible for all players.
     *
     * @param register the register index to reveal
     */
    private void makeProgramFieldsVisible(int register) {
        if (register >= 0 && register < Player.NO_REGISTERS) {
            for (int i = 0; i < board.getPlayersNumber(); i++) {
                Player player = board.getPlayer(i);
                CommandCardField field = player.getProgramField(register);
                field.setVisible(true);
            }
        }
    }

    /**
     * Hides all program registers for all players.
     */
    private void makeProgramFieldsInvisible() {
        for (int i = 0; i < board.getPlayersNumber(); i++) {
            Player player = board.getPlayer(i);
            for (int j = 0; j < Player.NO_REGISTERS; j++) {
                CommandCardField field = player.getProgramField(j);
                field.setVisible(false);
            }
        }
    }

    /**
     * Executes the remaining registers of all players without stopping between steps.
     */
    public void executePrograms() {
        board.setStepMode(false);
        continuePrograms();
    }

    /**
     * Executes exactly one activation step and then stops in step mode.
     */
    public void executeStep() {
        board.setStepMode(true);
        continuePrograms();
    }

    /**
     * Continues program execution until activation is finished or step mode stops execution.
     */
    private void continuePrograms() {
        do {
            executeNextStep();
        } while (board.getPhase() == Phase.ACTIVATION && !board.isStepMode());
    }

    // TODO A6d: add the execution of the field actions at the right
    //      place in this method
    // TODO A6e: implement the execution af an interactive card to
    //     this method (e.g. by switching to the PLAYER_INTERACTION phase
    //     at the right point)
    /**
     * Executes the next register for the current player and advances the activation state.
     */
    private void executeNextStep() {
        Player currentPlayer = board.getCurrentPlayer();
        if (board.getPhase() == Phase.ACTIVATION && currentPlayer != null) {
            int step = board.getStep();
            if (step >= 0 && step < Player.NO_REGISTERS) {
                CommandCard card = currentPlayer.getProgramField(step).getCard();
                if (card != null) {
                    Command command = card.command;
                    executeCommand(currentPlayer, command);
                }
                int nextPlayerNumber = board.getPlayerNumber(currentPlayer) + 1;
                if (nextPlayerNumber < board.getPlayersNumber()) {
                    board.setCurrentPlayer(board.getPlayer(nextPlayerNumber));
                } else {
                    executeFieldActions();
                    step++;
                    if (step < Player.NO_REGISTERS) {
                        makeProgramFieldsVisible(step);
                        board.setStep(step);
                        board.setCurrentPlayer(board.getPlayer(0));
                    } else {
                        startProgrammingPhase();
                    }
                }
            } else {
                // this should not happen
                assert false;
            }
        } else {
            // this should not happen
            assert false;
        }
    }

    /**
     * Executes a single non-interactive command for the given player.
     *
     * @param player the player whose robot should execute the command
     * @param command the command to execute
     */
    private void executeCommand(@NotNull Player player, Command command) {
        if (player != null && player.board == board && command != null) {
            // XXX This is a very simplistic way of dealing with some basic cards and
            //     their execution. This should eventually be done in a more elegant way
            //     (this concerns the way cards are modelled as well as the way they are executed).

            switch (command) {
                case FORWARD:
                    this.moveForward(player);
                    break;
                case RIGHT:
                    this.turnRight(player);
                    break;
                case LEFT:
                    this.turnLeft(player);
                    break;
                case FAST_FORWARD:
                    this.fastForward(player);
                    break;
                case BACK:
                    this.moveBack(player);
                    break;
                case UTURN:
                    this.uTurn(player);
                    break;
                default:
                    // DO NOTHING (for now)//
            }
        }
    }

    /**
     * Moves the player one space forward if the neighbouring space is reachable.
     *
     * @param player the player to move
     */
    public void moveForward(@NotNull Player player) {
        move(player, player.getHeading());
    }

    /**
     * Moves the player up to two spaces forward, stopping early if movement is blocked.
     *
     * @param player the player to move
     */
    public void fastForward(@NotNull Player player) {
        moveForward(player);
        moveForward(player);
    }

    /**
     * Rotates the player 90 degrees clockwise.
     *
     * @param player the player to rotate
     */
    public void turnRight(@NotNull Player player) {
        player.setHeading(player.getHeading().prev());
    }

    /**
     * Rotates the player 90 degrees counter-clockwise.
     *
     * @param player the player to rotate
     */
    public void turnLeft(@NotNull Player player) {
        player.setHeading(player.getHeading().next());
    }

    /**
     * Moves the player one space backwards if the neighbouring space is reachable.
     *
     * @param player the player to move
     */
    public void moveBack(@NotNull Player player) {
        move(player, player.getHeading().next().next());
    }

    /**
     * Rotates the player 180 degrees.
     *
     * @param player the player to rotate
     */
    public void uTurn(@NotNull Player player) {
        player.setHeading(player.getHeading().next().next());
    }

    /**
     * Moves a player to the given space if a reachable destination was provided.
     *
     * @param player the player to move
     * @param space the target space; {@code null} means movement is blocked
     */
    private void moveToSpace(@NotNull Player player, Space space) {
        if (space != null) {
            player.setSpace(space);
        }
    }

    public boolean move(@NotNull Player player, @NotNull Heading heading) {
        if (player.board != board || player.getSpace() == null) {
            return false;
        }
        try {
            moveWithPushing(player, heading);
            return true;
        } catch (ImpossibleMoveException e) {
            return false;
        }
    }

    private void moveWithPushing(@NotNull Player player, @NotNull Heading heading) throws ImpossibleMoveException {
        Space currentSpace = player.getSpace();
        Space targetSpace = board.getNeighbour(currentSpace, heading);
        if (targetSpace == null) {
            throw new ImpossibleMoveException();
        }

        Player blockingPlayer = targetSpace.getPlayer();
        if (blockingPlayer != null) {
            moveWithPushing(blockingPlayer, heading);
        }

        player.setSpace(targetSpace);
    }

    private void executeFieldActions() {
        for (int i = 0; i < board.getPlayersNumber(); i++) {
            Player player = board.getPlayer(i);
            Space space = player.getSpace();
            if (space != null) {
                for (FieldAction action : space.getActions()) {
                    action.doAction(this, space);
                }
            }
        }
    }

    private static class ImpossibleMoveException extends Exception {
    }

    /**
     * A method called when no corresponding controller operation is implemented yet.
     * This should eventually be removed.
     */
    public void notImplemented() {
        // XXX just for now to indicate that the actual method is not yet implemented
        assert false;
    }

}
