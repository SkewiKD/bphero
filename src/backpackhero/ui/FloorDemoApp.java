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
        Application.run(Color.BLACK, FloorDemoApp::floorGame);
    }

    private static void floorGame(ApplicationContext context) {
        var screenInfo = context.getScreenInfo();
        var width = screenInfo.width();
        var height = screenInfo.height();
        var margin = 50;

        // Calculate available space
        var availableWidth = width - 2 * margin;
        var availableHeight = height - 2 * margin;

        int floorLevel = 1;
        while (true) {
            Floor floor = new Floor(floorLevel);
            // Pass available dimensions to initFloorGraphics
            FloorView view = FloorView.initFloorGraphics(margin, margin, availableWidth, availableHeight, floor);
            FloorView.draw(context, floor, view);

            System.out.println("--- Floor " + floorLevel + " generated ---");

            boolean nextFloor = false;
            while (true) {
                Result res = gameLoop(context, floor, view);
                if (res == Result.QUIT) {
                    System.out.println("Thank you for playing!");
                    context.dispose();
                    return;
                }
                if (res == Result.NEXT_FLOOR) {
                    nextFloor = true;
                    break;
                }
            }

            if (nextFloor) {
                if (floorLevel >= 3) {
                    System.out.println("Congratulations! You have finished the game!");
                    context.dispose();
                    return;
                }
                floorLevel++;
            }
        }
    }

    private enum Result {
        CONTINUE, QUIT, NEXT_FLOOR
    }

    private static Result gameLoop(ApplicationContext context, Floor floor, FloorView view) {
        var event = context.pollOrWaitEvent(10);
        if (event == null)
            return Result.CONTINUE;

        if (event instanceof KeyboardEvent ke) {
            if (ke.action() == KeyboardEvent.Action.KEY_PRESSED && ke.key() == KeyboardEvent.Key.Q) {
                return Result.QUIT;
            }
        }

        if (event instanceof PointerEvent pe) {
            if (pe.action() == PointerEvent.Action.POINTER_DOWN) {
                return handleClick(context, floor, view, pe);
            }
        }

        return Result.CONTINUE;
    }

    private static Result handleClick(ApplicationContext context, Floor floor, FloorView view, PointerEvent pe) {
        var location = pe.location();
        try {
            int row = (int) ((location.y() - view.yOrigin()) / view.squareSize());
            int col = (int) ((location.x() - view.xOrigin()) / view.squareSize());

            if (floor.moveToRoom(row, col)) {
                FloorView.draw(context, floor, view);
                if (floor.getCurrentRoom().getType() == RoomType.EXIT) {
                    return Result.NEXT_FLOOR;
                }
            }
        } catch (Exception e) {
            // Ignore clicks outside
        }
        return Result.CONTINUE;
    }
}
