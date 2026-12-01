package entities;

import main.*;
import utils.*;

import java.awt.*;

public class Player {

    public static class Ray {
        private static double offset;

        public final double offsetFinal;
        public char tile;
        public Vector2D position;
        public double direction;
        public boolean launched;
        public Vector2D hitPos;
        public double distance;
        public double height;

        static {
            offset = -((double) Constants.FOV / 2);
        }

        public Ray() {
            offsetFinal = offset;

            position = Player.position;
            direction = Player.direction + offsetFinal;
            launched = false;
            hitPos = null;

            offset += Constants.RAY_INCREMENT;

            update();
        }

        public void update() {

            position = Player.position;
            direction = Player.direction + offsetFinal;

            if (hitPos == null) {
                while (hitPos == null) move();
            } else hitPos = null;
        }

        public void move() {

            double dirRad = Math.toRadians(direction);
            position = position.add(
                    Constants.RAY_SPEED * Math.sin(dirRad),
                    Constants.RAY_SPEED * Math.cos(dirRad)
            );

            int row = (int) (position.y() / Constants.TILE_SIZE);
            int col = (int) (position.x() / Constants.TILE_SIZE);
            char tile = MapLoader.binMap[row][col];

            if (tile == Constants.WALL_ID) {
                do {
                    position = position.subtract(
                            Constants.RAY_BACK_SPEED * Math.sin(dirRad),
                            Constants.RAY_BACK_SPEED * Math.cos(dirRad)
                    );
                } while (MapLoader.binMap
                        [(int) (position.y() / Constants.TILE_SIZE)]
                        [(int) (position.x() / Constants.TILE_SIZE)] == Constants.WALL_ID);
                hitPos = position;
                double distance = hitPos.distanceTo(Player.position) * Math.cos(Math.toRadians(offsetFinal));
                height = Constants.WALL_HEIGHT / distance;

                this.distance = hitPos.distanceTo(Player.position);

                this.tile = tile;
            }
        }
    }

    public static Ray[] rays = new Ray[Constants.RAY_AMOUNT];
    public static boolean raysNull = true;

    public static Vector2D position;
    public static double direction = (int) (Math.random() * 361);

    public static void update() {
        move();
        for (Ray ray : rays) if (ray != null) ray.update();
    }

    public static void paint() {
        if (raysNull) return;

        // Render pseudo-3D world
        for (int i = 0; i < rays.length; i++) {

            Ray ray = rays[i];

            float brightness = Math.min(
                    Constants.WALL_MAX_BRIGHTNESS,
                    (float) (Constants.TORCH_FACTOR / ray.distance) / 255
            );

            int grey = Color.getHSBColor(
                    Constants.WALL_COLOUR_HSB[0],
                    Constants.WALL_COLOUR_HSB[1],
                    brightness
            ).getRGB();

            int left = Constants.SCREEN_WIDTH - (i + 1) * Constants.RES;
            int xStart = Math.max(0, left);
            int xEnd = Math.min(Constants.SCREEN_WIDTH, left + Constants.RES);
            int yStart = Math.max(0, (int) (Constants.SCREEN_HEIGHT - ray.height) / 2);
            int yEnd = Math.min(Constants.SCREEN_HEIGHT, (int) (yStart + ray.height));

            for (int x = xStart; x < xEnd; x++)
                for (int y = yStart; y < yEnd; y++)
                    Main.window.pixels[Main.window.index(x, y)] = grey;
        }
    }

    public static void move() {

        double dirRad = Math.toRadians(direction);

        if (Main.keyHandler.UP)
            tryMove(Constants.PLAYER_SPEED * Math.sin(dirRad), Constants.PLAYER_SPEED * Math.cos(dirRad));

        if (Main.keyHandler.DOWN)
            tryMove(-Constants.PLAYER_SPEED * Math.sin(dirRad), -Constants.PLAYER_SPEED * Math.cos(dirRad));

        if (Main.keyHandler.STRAFE_L) {
            dirRad = Math.toRadians(direction + 90);
            tryMove(Constants.PLAYER_SPEED * Math.sin(dirRad), Constants.PLAYER_SPEED * Math.cos(dirRad));
        }
        if (Main.keyHandler.STRAFE_R) {
            dirRad = Math.toRadians(direction - 90);
            tryMove(Constants.PLAYER_SPEED * Math.sin(dirRad), Constants.PLAYER_SPEED * Math.cos(dirRad));
        }

        if (Main.keyHandler.LEFT) {
            direction += Constants.PLAYER_TURN_SPEED;
            if (direction >= 360) direction = 0;
        }
        if (Main.keyHandler.RIGHT) {
            direction -= Constants.PLAYER_TURN_SPEED;
            if (direction <= -360) direction = 0;
        }

        if (Main.keyHandler.NUMPAD_UP) direction = 180;
        else if (Main.keyHandler.NUMPAD_DOWN) direction = 0;
        else if (Main.keyHandler.NUMPAD_LEFT && !Main.keyHandler.WAS_NUMLEFT_PRESSED) {
            direction += 90;
            Main.keyHandler.WAS_NUMLEFT_PRESSED = true;
        }
        else if (Main.keyHandler.NUMPAD_RIGHT && !Main.keyHandler.WAS_NUMRIGHT_PRESSED) {
            direction -= 90;
            Main.keyHandler.WAS_NUMRIGHT_PRESSED = true;
        }
    }

    public static void tryMove(double dx, double dy) {

        position = position.add(dx, 0);

        int row = (int) (position.y() / Constants.TILE_SIZE);
        int col = (int) (position.x() / Constants.TILE_SIZE);
        int tile = MapLoader.binMap[row][col];

        while (tile == Constants.WALL_ID) {
            position = position.subtract(dx, 0);

            row = (int) (position.y() / Constants.TILE_SIZE);
            col = (int) (position.x() / Constants.TILE_SIZE);
            tile = MapLoader.binMap[row][col];
        }

        position = position.add(0, dy);
        row = (int) (position.y() / Constants.TILE_SIZE);
        col = (int) (position.x() / Constants.TILE_SIZE);
        tile = MapLoader.binMap[row][col];

        while (tile == Constants.WALL_ID) {
            position = position.subtract(0, dy);

            row = (int) (position.y() / Constants.TILE_SIZE);
            col = (int) (position.x() / Constants.TILE_SIZE);
            tile = MapLoader.binMap[row][col];
        }
    }
}