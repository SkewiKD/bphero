package backpackhero.ui;

import java.awt.Color;
import com.github.forax.zen.Application;
import com.github.forax.zen.ApplicationContext;
import com.github.forax.zen.KeyboardEvent;
import com.github.forax.zen.PointerEvent;

import backpackhero.model.Floor;
import backpackhero.model.RoomType;

public class FloorDemoApp {

    public static void main(String[] args) {
        // Start the Zen application with a black background
        Application.run(Color.BLACK, FloorDemoApp::floorGame);
    }

    // Main game entry point
    private static void floorGame(ApplicationContext context) {
        // 1. Setup screen dimensions and margins
        var screenInfo = context.getScreenInfo();
        var width = screenInfo.width();
        var height = screenInfo.height();
        var margin = 50;

        var availableWidth = width - 2 * margin;
        var availableHeight = height - 2 * margin;

        int floorLevel = 1;
        // 2. Main loop for handling multiple floors
        while (true) {
            // Create a new floor model
            Floor floor = new Floor(floorLevel);
            // Initialize the view to fit the screen
            FloorView view = FloorView.initFloorGraphics(margin, margin, availableWidth, availableHeight, floor);
            // Draw the initial state
            FloorView.draw(context, floor, view);

            System.out.println("--- Floor " + floorLevel + " generated ---");

            boolean nextFloor = false;
            // 3. Inner loop for the current floor interaction
            while (true) {
                Result res = gameLoop(context, floor, view);

                if (res == Result.QUIT) {
                    System.out.println("Thank you for playing!");
                    context.dispose();
                    return; // Exit application
                }
                if (res == Result.NEXT_FLOOR) {
                    nextFloor = true;
                    break; // Break inner loop to generate next floor
                }
            }

            // 4. Increment floor level if proceeding
            if (nextFloor) {
                floorLevel++;
            }
        }
    }

    // Enum to represent the result of a game loop iteration
    private enum Result {
        CONTINUE, QUIT, NEXT_FLOOR
    }

    // Handles a single frame of the game loop
    private static Result gameLoop(ApplicationContext context, Floor floor, FloorView view) {
        // 1. Poll for events (wait up to 10ms)
        var event = context.pollOrWaitEvent(10);
        if (event == null)
            return Result.CONTINUE;

        // 2. Handle Keyboard events (Quit)
        if (event instanceof KeyboardEvent ke) {
            if (ke.action() == KeyboardEvent.Action.KEY_PRESSED && ke.key() == KeyboardEvent.Key.Q) {
                return Result.QUIT;
            }
        }

        // 3. Handle Pointer events (Click to move)
        if (event instanceof PointerEvent pe) {
            if (pe.action() == PointerEvent.Action.POINTER_DOWN) {
                return handleClick(context, floor, view, pe);
            }
        }

        return Result.CONTINUE;
    }

    // Processes mouse clicks
    private static Result handleClick(ApplicationContext context, Floor floor, FloorView view, PointerEvent pe) {
        var location = pe.location();
        try {
            // 1. Convert screen coordinates to grid indices
            int row = (int) ((location.y() - view.yOrigin()) / view.squareSize());
            int col = (int) ((location.x() - view.xOrigin()) / view.squareSize());

            // 2. Attempt to move the player
            if (floor.moveToRoom(row, col)) {
                // If move successful, redraw the view
                FloorView.draw(context, floor, view);

                // 3. Check if the new room is an Exit
                if (floor.getCurrentRoom().getType() == RoomType.EXIT) {
                    return Result.NEXT_FLOOR;
                }
            }
        } catch (Exception e) {
            // Ignore clicks outside the grid
        }
        return Result.CONTINUE;
    }
}
