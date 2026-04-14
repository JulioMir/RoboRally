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

import dk.dtu.compute.se.pisd.roborally.model.Heading;
import dk.dtu.compute.se.pisd.roborally.model.Space;
import org.jetbrains.annotations.NotNull;

/**
 * This class represents a conveyor belt on a space.
 *
 * @author Ekkart Kindler, ekki@dtu.dk
 *
 */
public class  ConveyorBelt extends FieldAction {

    private Heading heading;

    /**
     * Returns the direction in which this conveyor belt moves robots.
     *
     * @return the conveyor belt heading
     */
    public Heading getHeading() {
        return heading;
    }

    /**
     * Sets the direction in which this conveyor belt moves robots.
     *
     * @param heading the conveyor belt heading
     */
    public void setHeading(Heading heading) {
        this.heading = heading;
    }

    /**
     * Moves the robot on this space one field in the conveyor belt's heading.
     *
     * @param gameController the game controller used to perform movement
     * @param space the space containing this conveyor belt
     * @return true if a robot was moved; false if no robot is present or movement is blocked
     */
    @Override
    public boolean doAction(@NotNull GameController gameController, @NotNull Space space) {
        if (space.getPlayer() != null && heading != null) {
            return gameController.move(space.getPlayer(), heading);
        }
        return false;
    }

}
