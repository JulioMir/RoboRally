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
package dk.dtu.compute.se.pisd.roborally.view;

import dk.dtu.compute.se.pisd.designpatterns.observer.Subject;
import dk.dtu.compute.se.pisd.roborally.controller.CheckPoint;
import dk.dtu.compute.se.pisd.roborally.controller.ConveyorBelt;
import dk.dtu.compute.se.pisd.roborally.controller.FieldAction;
import dk.dtu.compute.se.pisd.roborally.model.Heading;
import dk.dtu.compute.se.pisd.roborally.model.Player;
import dk.dtu.compute.se.pisd.roborally.model.Space;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.StrokeLineJoin;
import org.jetbrains.annotations.NotNull;

/**
 * JavaFX view for a single board space, including walls, field actions, and
 * the robot currently occupying the space.
 *
 * @author Ekkart Kindler, ekki@dtu.dk
 *
 */
public class SpaceView extends StackPane implements ViewObserver {

    final public static int SPACE_HEIGHT = 64;
    final public static int SPACE_WIDTH = 64;

    public final Space space;


    /**
     * Creates a view for a single board space and registers it for space
     * changes.
     *
     * @param space the model space rendered by this view
     */
    public SpaceView(@NotNull Space space) {
        this.space = space;

        // XXX the following styling should better be done with styles
        this.setPrefWidth(SPACE_WIDTH);
        this.setMinWidth(SPACE_WIDTH);
        this.setMaxWidth(SPACE_WIDTH);

        this.setPrefHeight(SPACE_HEIGHT);
        this.setMinHeight(SPACE_HEIGHT);
        this.setMaxHeight(SPACE_HEIGHT);

        if ((space.x + space.y) % 2 == 0) {
            this.setStyle("-fx-background-color: white;");
        } else {
            this.setStyle("-fx-background-color: black;");
        }

        // updatePlayer();

        // This space view should listen to changes of the space
        space.attach(this);
        update(space);
    }

    /**
     * Draws the robot occupying this space, if any.
     */
    private void updatePlayer() {
        Player player = space.getPlayer();
        if (player != null) {
            Polygon arrow = new Polygon(
                    0.0, 0.0,
                    11.0, 22.0,
                    22.0, 0.0
            );
            try {
                arrow.setFill(Color.valueOf(player.getColor()));
            } catch (Exception e) {
                arrow.setFill(Color.MEDIUMPURPLE);
            }

            arrow.setRotate((90*player.getHeading().ordinal())%360);
            this.getChildren().add(arrow);
        }
    }

    /**
     * Redraws the whole space whenever the model space changes.
     *
     * @param subject the changed subject
     */
    @Override
    public void updateView(Subject subject) {
        if (subject == this.space) {
            this.getChildren().clear();

            updateWalls();
            updateActions();

            updatePlayer();
        }
    }

    /**
     * Draws the red wall segments configured on this space.
     */
    private void updateWalls() {
        final double thickness = 5.0;
        for (Heading wall : space.getWalls()) {
            Rectangle wallShape;
            switch (wall) {
                case NORTH:
                    wallShape = new Rectangle(SPACE_WIDTH, thickness, Color.RED);
                    StackPane.setAlignment(wallShape, Pos.TOP_CENTER);
                    break;
                case SOUTH:
                    wallShape = new Rectangle(SPACE_WIDTH, thickness, Color.RED);
                    StackPane.setAlignment(wallShape, Pos.BOTTOM_CENTER);
                    break;
                case EAST:
                    wallShape = new Rectangle(thickness, SPACE_HEIGHT, Color.RED);
                    StackPane.setAlignment(wallShape, Pos.CENTER_RIGHT);
                    break;
                case WEST:
                    wallShape = new Rectangle(thickness, SPACE_HEIGHT, Color.RED);
                    StackPane.setAlignment(wallShape, Pos.CENTER_LEFT);
                    break;
                default:
                    continue;
            }
            this.getChildren().add(wallShape);
        }
    }

    /**
     * Draws visual markers for conveyor belts and checkpoints on this space.
     */
    private void updateActions() {
        for (FieldAction action : space.getActions()) {
            if (action instanceof ConveyorBelt) {
                ConveyorBelt conveyorBelt = (ConveyorBelt) action;
                Polygon arrow = new Polygon(
                        32.0, 54.0,
                        10.0, 10.0,
                        54.0, 10.0
                );
                arrow.setFill(Color.LIGHTGRAY);
                arrow.setStroke(Color.GRAY);
                arrow.setStrokeWidth(3.0);
                arrow.setStrokeLineJoin(StrokeLineJoin.ROUND);
                arrow.setRotate((90 * conveyorBelt.getHeading().ordinal()) % 360);
                this.getChildren().add(arrow);
            } else if (action instanceof CheckPoint) {
                CheckPoint checkPoint = (CheckPoint) action;
                Circle circle = new Circle(21.0, Color.YELLOW);
                StackPane.setAlignment(circle, Pos.CENTER);
                this.getChildren().add(circle);

                Label label = new Label(Integer.toString(checkPoint.getNumber()));
                label.setTextFill(Color.BLACK);
                label.setStyle("-fx-font-weight: bold; -fx-font-size: 18;");
                StackPane.setAlignment(label, Pos.CENTER);
                this.getChildren().add(label);
            }
        }
    }

}
