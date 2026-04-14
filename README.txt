RoboRally Assignment 6 Implementation Notes
==========================================

This project implements the Assignment 6 tasks from 6a through 6e.

6a - Manual Player Movement
---------------------------
The method GameController.moveCurrentPlayerToSpace(...) lets the current player
move to an empty clicked space on the same board. After a successful move, the
move counter is incremented and the current player changes to the next player in
turn order. Blocked moves, such as clicking an occupied space, do not change the
player or move counter. The board status line includes the move counter.

This manual movement functionality has been kept because it is useful for manual
testing.

6b - Board Generation and Visualization
---------------------------------------
BoardFactory supports two board names: defaultboard and loopboard. The actual
board layouts are loaded from JSON files in src/main/resources/boards by
LoadBoard. These JSON files include walls, conveyor belts, and checkpoints.

The board view visualizes:
- black/white board squares
- red walls
- grey conveyor arrows
- yellow checkpoint circles
- player robots as colored triangles

6c - Command Cards and Program Execution
----------------------------------------
The controller supports command-card program execution through the programming
and activation phases. Players place cards into registers, finish programming,
and then execute registers in player order.

Implemented command cards include:
- Fwd
- Fast Fwd
- Back
- Turn Left
- Turn Right
- U-Turn
- Left OR Right

Movement uses Board.getNeighbour(...), which returns null if movement is blocked
by a wall or by the edge of the board. If a player moves forward at the edge of
the board, the move fails and the robot stays in place.

6d - Field Actions and Player Pushing
-------------------------------------
Robot movement supports pushing. If a robot moves into a space occupied by
another robot, the blocking robot is pushed in the same direction. Pushing is
recursive, so chains of robots can be pushed if every robot in the chain can
move. If any robot in the chain is blocked by a wall or the edge of the board,
the entire move fails and no robot in the chain moves.

Field actions are executed after all players have executed the current register.
Conveyor belts move robots one space in the belt direction. Checkpoints are
collected only in increasing order.

6e - Interactive Cards and Winning
----------------------------------
The interactive card "Left OR Right" is represented as a Command with two
options: Turn Left and Turn Right. When this card is reached during activation,
GameController changes the game phase to PLAYER_INTERACTION and pauses the main
execution loop. PlayerView then shows buttons for the available choices. When
the player clicks one of these buttons, the controller executes the selected
turn, resumes the activation phase, and continues the round.

Winning is implemented through the CheckPoint class. Each checkpoint knows
whether it is the final checkpoint on the board. When a player collects the
final checkpoint after collecting all previous checkpoints in order, the
controller sets the winner and changes the phase to FINISHED. The board status
line shows the winner, and BoardView displays a popup announcing the game has
ended.

Design Choices
--------------
Blocked movement is handled by returning false from movement methods. This keeps
command execution simple: blocked moves do not throw errors and do not move the
robot.

Walls block movement from both sides. A move is invalid if the current space has
a wall in the movement direction or the destination space has the opposite wall.

The game stops when Phase.FINISHED is reached. Programming and activation
commands return without doing anything after the game has finished.

The interactive-card logic is kept in the controller package. The view only
creates buttons for the options exposed by GameController and delegates the
selected command back to the controller.

Testing
-------
The test suite covers movement, turning, walls, pushing, program activation,
conveyor belts, checkpoint ordering, final checkpoint winning, and the
interactive Left OR Right card flow.

At the time this README was written, the test suite passed with 21 tests and
0 failures.
