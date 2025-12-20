package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import com.battle.heroes.army.programs.UnitTargetPathFinder;

import java.util.*;

public class UnitTargetPathFinderImpl implements UnitTargetPathFinder {

    private static final int WIDTH = 27;
    private static final int HEIGHT = 21;

    private static final int[][] DIRECTIONS = {
            {-1, 0}, {1, 0}, {0, -1}, {0, 1},
            {-1, -1}, {1, 1}, {-1, 1}, {1, -1}
    };

    @Override
    public List<Edge> getTargetPath(Unit attackUnit, Unit targetUnit, List<Unit> existingUnits) {
        int startX = attackUnit.getxCoordinate();
        int startY = attackUnit.getyCoordinate();
        int goalX = targetUnit.getxCoordinate();
        int goalY = targetUnit.getyCoordinate();

        Set<String> obstacles = new HashSet<>();
        for (Unit u : existingUnits) {
            if (u.isAlive() && u != attackUnit && u != targetUnit) {
                obstacles.add(u.getxCoordinate() + "," + u.getyCoordinate());
            }
        }

        int[][] gScore = new int[WIDTH][HEIGHT];
        for (int[] row : gScore) Arrays.fill(row, Integer.MAX_VALUE);

        Edge[][] cameFrom = new Edge[WIDTH][HEIGHT];
        gScore[startX][startY] = 0;

        PriorityQueue<Node> openSet = new PriorityQueue<>(Comparator.comparingInt(n -> n.fScore));
        openSet.add(new Node(startX, startY, 0, heuristic(startX, startY, goalX, goalY)));

        while (!openSet.isEmpty()) {
            Node current = openSet.poll();
            int x = current.x;
            int y = current.y;

            if (x == goalX && y == goalY) break;

            for (int[] dir : DIRECTIONS) {
                int nx = x + dir[0];
                int ny = y + dir[1];

                if (!isValid(nx, ny, obstacles, targetUnit)) continue;

                int stepCost = (dir[0] != 0 && dir[1] != 0) ? 14 : 10;
                int tentativeG = gScore[x][y] + stepCost;

                if (tentativeG < gScore[nx][ny]) {
                    gScore[nx][ny] = tentativeG;
                    cameFrom[nx][ny] = new Edge(x, y);
                    int fScore = tentativeG + heuristic(nx, ny, goalX, goalY);
                    openSet.add(new Node(nx, ny, tentativeG, fScore));
                }
            }
        }

        if (cameFrom[goalX][goalY] == null) {
            System.out.println("Unit " + attackUnit.getName() + " cannot find path to attack unit " + targetUnit.getName());
            return new ArrayList<>();
        }

        List<Edge> path = new ArrayList<>();
        int cx = goalX;
        int cy = goalY;
        while (cx != startX || cy != startY) {
            path.add(new Edge(cx, cy));
            Edge e = cameFrom[cx][cy];
            cx = e.getX();
            cy = e.getY();
        }
        path.add(new Edge(startX, startY));
        Collections.reverse(path);
        return path;
    }

    private boolean isValid(int x, int y, Set<String> obstacles, Unit targetUnit) {
        if (x < 0 || x >= WIDTH || y < 0 || y >= HEIGHT) return false;
        String key = x + "," + y;
        return !obstacles.contains(key) || (x == targetUnit.getxCoordinate() && y == targetUnit.getyCoordinate());
    }

    private int heuristic(int x1, int y1, int x2, int y2) {
        int dx = Math.abs(x1 - x2);
        int dy = Math.abs(y1 - y2);
        return 14 * Math.min(dx, dy) + 10 * Math.abs(dx - dy);
    }

    private static class Node {
        int x, y;
        int gScore;
        int fScore;

        Node(int x, int y, int gScore, int fScore) {
            this.x = x;
            this.y = y;
            this.gScore = gScore;
            this.fScore = fScore;
        }
    }
}
