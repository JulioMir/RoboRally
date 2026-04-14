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

import java.util.List;

/**
 * Controller for the game flow and for executing robot commands and programs.
 *
 * @author Ekkart Kindler, ekki@dtu.dk
 *
 */
public class GameController {

    final public Board board;

    /**
     * Creates a controller for the given board.
     *
     * @param board the board whose game state this controller manages
     */
    public GameController(@NotNull Board board) {
        this.board = board;
    }

    /**
     * Moves the current player to an empty space on the same board and then
     * selects the next player. This method is kept as a manual testing helper
     * for Assignment 6a.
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
        if (board.getPhase() == Phase.FINISHED) {
            return;
        }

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
        if (board.getPhase() == Phase.FINISHED) {
            return;
        }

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
        if (board.getPhase() == Phase.FINISHED) {
            return;
        }

        board.setStepMode(false);
        continuePrograms();
    }

    /**
     * Executes exactly one activation step and then stops in step mode.
     */
    public void executeStep() {
        if (board.getPhase() == Phase.FINISHED) {
            return;
        }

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
                    if (command.isInteractive()) {
                        board.setPhase(Phase.PLAYER_INTERACTION);
                        return;
                    }
                    executeCommand(currentPlayer, command);
                }
                advanceActivationState(currentPlayer);
            } else {
                // this should not happen
                assert false;
            }
        } else if (board.getPhase() != Phase.FINISHED) {
            // this should not happen
            assert false;
        }
    }

    /**
     * Returns the choices for the current player's interactive command card.
     *
     * @param player the player shown in the view
     * @return the command options that may be selected right now
     */
    public List<Command> getInteractiveCommandOptions(@NotNull Player player) {
        if (board.getPhase() == Phase.PLAYER_INTERACTION && board.getCurrentPlayer() == player) {
            CommandCard card = player.getProgramField(board.getStep()).getCard();
            if (card != null && card.command.isInteractive()) {
                return card.command.getOptions();
            }
        }
        return List.of();
    }

    /**
     * Executes the option selected for an interactive command card and resumes activation.
     *
     * @param selectedCommand the command option chosen by the current player
     */
    public void executeInteractiveCommand(@NotNull Command selectedCommand) {
        Player currentPlayer = board.getCurrentPlayer();
        if (board.getPhase() != Phase.PLAYER_INTERACTION || currentPlayer == null) {
            return;
        }

        CommandCard card = currentPlayer.getProgramField(board.getStep()).getCard();
        if (card == null || !card.command.getOptions().contains(selectedCommand)) {
            return;
        }

        executeCommand(currentPlayer, selectedCommand);
        board.setPhase(Phase.ACTIVATION);
        advanceActivationState(currentPlayer);

        if (board.getPhase() == Phase.ACTIVATION && !board.isStepMode()) {
            continuePrograms();
        }
    }

    /**
     * Marks the player as winner and ends the current game.
     *
     * @param player the player who reached the final checkpoint
     */
    public void finishGame(@NotNull Player player) {
        if (player.board == board && board.getPhase() != Phase.FINISHED) {
            board.setWinner(player);
            board.setPhase(Phase.FINISHED);
        }
    }

    /**
     * Advances to the next player, the next register, or the next programming phase.
     *
     * @param currentPlayer the player whose current register has just finished
     */
    private void advanceActivationState(@NotNull Player currentPlayer) {
        int nextPlayerNumber = board.getPlayerNumber(currentPlayer) + 1;
        if (nextPlayerNumber < board.getPlayersNumber()) {
            board.setCurrentPlayer(board.getPlayer(nextPlayerNumber));
        } else {
            executeFieldActions();
            if (board.getPhase() == Phase.FINISHED) {
                return;
            }
            int step = board.getStep() + 1;
            if (step < Player.NO_REGISTERS) {
                makeProgramFieldsVisible(step);
                board.setStep(step);
                board.setCurrentPlayer(board.getPlayer(0));
            } else {
                startProgrammingPhase();
            }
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
     * Moves a player one space in the given heading, including recursively
     * pushing any robots blocking the target field.
     *
     * @param player the player to move
     * @param heading the direction in which the robot should move
     * @return true if the move succeeded; false if it was blocked
     */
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

    /**
     * Performs a move and recursively pushes blocking robots in the same
     * direction. If any robot in the push chain cannot move, the whole move is
     * rejected by throwing an exception before moving the original robot.
     *
     * @param player the player to move
     * @param heading the direction in which the player should move
     * @throws ImpossibleMoveException if the destination or push chain is blocked
     */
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

    /**
     * Executes all field actions on spaces occupied by players after a register
     * has been completed by every player.
     */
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
     * Fails deliberately when a view is still wired to an unimplemented controller action.
     */
    public void notImplemented() {
        assert false;
    }

}
