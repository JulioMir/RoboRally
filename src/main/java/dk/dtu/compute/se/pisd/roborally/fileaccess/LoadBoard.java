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
package dk.dtu.compute.se.pisd.roborally.fileaccess;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;
import dk.dtu.compute.se.pisd.roborally.controller.AppController;
import dk.dtu.compute.se.pisd.roborally.controller.BoardFactory;
import dk.dtu.compute.se.pisd.roborally.controller.CheckPoint;
import dk.dtu.compute.se.pisd.roborally.controller.ConveyorBelt;
import dk.dtu.compute.se.pisd.roborally.controller.FieldAction;
import dk.dtu.compute.se.pisd.roborally.fileaccess.model.ActionTemplate;
import dk.dtu.compute.se.pisd.roborally.fileaccess.model.BoardTemplate;
import dk.dtu.compute.se.pisd.roborally.fileaccess.model.CheckPointTemplate;
import dk.dtu.compute.se.pisd.roborally.fileaccess.model.ConveyorBeltTemplate;
import dk.dtu.compute.se.pisd.roborally.fileaccess.model.SpaceTemplate;
import dk.dtu.compute.se.pisd.roborally.model.Board;
import dk.dtu.compute.se.pisd.roborally.model.Space;

import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

/**
 * Loads and saves board templates from JSON resources.
 *
 * @author Ekkart Kindler, ekki@dtu.dk
 */
public class LoadBoard {

    private static final String BOARDSFOLDER = "boards";
    private static final String DEFAULTBOARD = "defaultboard";
    private static final String JSON_EXT = "json";

    /**
     * Loads a board with the given name from the board resources folder.
     *
     * @param boardname the board resource name without extension; null loads the default board
     * @return the loaded board, or null if loading fails
     */
    public static Board loadBoard(String boardname) {
        if (boardname == null) {
            boardname = DEFAULTBOARD;
        }

        ClassLoader classLoader = LoadBoard.class.getClassLoader();
        InputStream inputStream = classLoader.getResourceAsStream(BOARDSFOLDER + "/" + boardname + "." + JSON_EXT);
        if (inputStream == null) {
            return BoardFactory.getInstance().createBoard(boardname);
        }

		// In simple cases, we can create a Gson object with new Gson():
        GsonBuilder simpleBuilder = new GsonBuilder().
                registerTypeAdapter(ActionTemplate.class, new Adapter<ActionTemplate>());
        Gson gson = simpleBuilder.create();

		Board result;
        JsonReader reader = null;
		try {
			reader = gson.newJsonReader(new InputStreamReader(inputStream));
			BoardTemplate template = gson.fromJson(reader, BoardTemplate.class);
			result = convert(template, boardname);
			reader.close();
			return result;
		} catch (IOException e1) {
            if (reader != null) {
                try {
                    reader.close();
                    inputStream = null;
                } catch (IOException e2) {}
            }
            if (inputStream != null) {
				try {
					inputStream.close();
				} catch (IOException e2) {}
			}
		}
		return null;
    }

    /**
     * Converts a JSON board template to a runtime board model.
     *
     * @param template the loaded board template
     * @param boardname the board resource name
     * @return the converted board
     */
    private static Board convert(BoardTemplate template, String boardname) {
        Board result = new Board(template.width, template.height, boardname);
        for (SpaceTemplate spaceTemplate: template.spaces) {
            Space space = result.getSpace(spaceTemplate.x, spaceTemplate.y);
            if (space != null) {
                space.getActions().addAll(convert(spaceTemplate.actions));
                space.getWalls().addAll(spaceTemplate.walls);
            }
        }
        return result;
    }

    /**
     * Converts JSON field-action templates to runtime field actions.
     *
     * @param actionTemplates the action templates from a space template
     * @return the converted field actions
     */
    private static List<FieldAction> convert(List<ActionTemplate> actionTemplates) {
        List<FieldAction> result = new ArrayList<>();

        for (ActionTemplate template: actionTemplates) {
            FieldAction fieldAction = convert(template);
            if (fieldAction != null) {
                result.add(fieldAction);
            }
        }

        return result;
    }

    /**
     * Converts one JSON field-action template to a runtime field action.
     *
     * @param actionTemplate the action template to convert
     * @return the converted field action, or null for unsupported templates
     */
    private static FieldAction convert(ActionTemplate actionTemplate) {
        if (actionTemplate instanceof ConveyorBeltTemplate) {
            ConveyorBeltTemplate template = (ConveyorBeltTemplate) actionTemplate;
            ConveyorBelt conveyorBelt = new ConveyorBelt();
            conveyorBelt.setHeading(template.heading);
            return conveyorBelt;
        } else if (actionTemplate instanceof CheckPointTemplate) {
            CheckPointTemplate template = (CheckPointTemplate) actionTemplate;
            CheckPoint checkPoint = new CheckPoint();
            checkPoint.setNumber(template.number);
            checkPoint.setLast(template.last);
            return checkPoint;
        }

        return null;
    }

    /**
     * Saves a board as a JSON board template resource.
     *
     * @param board the board to save
     * @param name the output board resource name without extension
     */
    public static void saveBoard(Board board, String name) {
        BoardTemplate template = convertToTemplate(board);
        template.width = board.width;
        template.height = board.height;

        ClassLoader classLoader = AppController.class.getClassLoader();
        String filename =
                classLoader.getResource(BOARDSFOLDER).getPath() + "/" + name + "." + JSON_EXT;

        GsonBuilder simpleBuilder = new GsonBuilder().
                registerTypeAdapter(ActionTemplate.class, new Adapter<ActionTemplate>()).
                setPrettyPrinting();
        Gson gson = simpleBuilder.create();

        FileWriter fileWriter = null;
        JsonWriter writer = null;
        try {
            fileWriter = new FileWriter(filename);
            writer = gson.newJsonWriter(fileWriter);
            gson.toJson(template, template.getClass(), writer);
            writer.close();
        } catch (IOException e1) {
            if (writer != null) {
                try {
                    writer.close();
                    fileWriter = null;
                } catch (IOException e2) {}
            }
            if (fileWriter != null) {
                try {
                    fileWriter.close();
                } catch (IOException e2) {}
            }
        }
    }

    /**
     * Converts a runtime board to a serializable board template.
     *
     * @param board the board to convert
     * @return the serializable board template
     */
    private static BoardTemplate convertToTemplate(Board board) {
        BoardTemplate result = new BoardTemplate();
        result.width = board.width;
        result.height = board.height;

        for (int x = 0; x < board.width; x++) {
            for (int y= 0; y < board.height; y++) {
                Space space = board.getSpace(x,y);
                if (space != null && ( !space.getActions().isEmpty() || !space.getWalls().isEmpty()) ) {
                    SpaceTemplate spaceTemplate = new SpaceTemplate();
                    spaceTemplate.x = x;
                    spaceTemplate.y = y;
                    spaceTemplate.actions = convertToTemplate(space.getActions());
                    spaceTemplate.walls = new ArrayList<>(space.getWalls());
                }
            }
        }
        return result;
    }

    /**
     * Converts runtime field actions to serializable templates.
     *
     * @param actions the field actions to convert
     * @return the converted action templates
     */
    private static List<ActionTemplate> convertToTemplate(List<FieldAction> actions) {
        List<ActionTemplate> result = new ArrayList<>();

        for (FieldAction action: actions) {
            ActionTemplate template = convertToTemplate(action);
            if (template != null) {
                result.add(template);
            }
        }

        return result;
    }

    /**
     * Converts one runtime field action to a serializable template.
     *
     * @param action the field action to convert
     * @return the converted action template, or null for unsupported actions
     */
    private static ActionTemplate convertToTemplate(FieldAction action) {
        if (action instanceof ConveyorBelt) {
            ConveyorBelt conveyorBelt = (ConveyorBelt) action;
            ConveyorBeltTemplate conveyorBeltTemplate = new ConveyorBeltTemplate();
            conveyorBeltTemplate.heading = conveyorBelt.getHeading();
            return conveyorBeltTemplate;
        } else if (action instanceof CheckPoint) {
            CheckPoint checkPoint = (CheckPoint) action;
            CheckPointTemplate checkPointTemplate = new CheckPointTemplate();
            checkPointTemplate.number = checkPoint.getNumber();
            checkPointTemplate.last = checkPoint.isLast();
            return checkPointTemplate;
        }

        return null;
    }

}
