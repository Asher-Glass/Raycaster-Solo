package utils;

import java.awt.*;
import java.io.*;
import java.util.*;

// Whole class made to load maps from .txt files
public class MapLoader {

    // Save the whole binary map for easier and faster raycasting
    public static char[][] binMap;

    public static char[][] loadMap(String path) {
        ArrayList<String> lines = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(path))) {

            String line;

            while ((line = br.readLine()) != null) lines.add(line);
        } catch(IOException e) {
            e.printStackTrace();
        }

        char[][] map = new char[lines.size()][lines.getFirst().split(" ").length];
        binMap = map;

        for (int y = 0; y < lines.size(); y++) {

            String[] rowArr = lines.get(y).split(" ");
            StringBuilder row = new StringBuilder();
            for (String str : rowArr) row.append(str);
            for (int x = 0; x < row.toString().length(); x++) {
                map[y][x] = row.toString().charAt(x);
            }
        }

        return map;
    }
}
