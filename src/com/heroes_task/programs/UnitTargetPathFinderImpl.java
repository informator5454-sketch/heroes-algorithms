package com.heroes_task.programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import com.battle.heroes.army.programs.UnitTargetPathFinder;
import java.util.*;

public class UnitTargetPathFinderImpl implements UnitTargetPathFinder {
    private static final int WIDTH = 27;
    private static final int HEIGHT = 21;
    private static final int SIZE = WIDTH * HEIGHT;
    @Override
    public List<Edge> getTargetPath(Unit attackUnit, Unit targetUnit, List<Unit> existingUnitList) {
        if (attackUnit == null || targetUnit == null) return Collections.emptyList();
        int start = index(attackUnit.getxCoordinate(), attackUnit.getyCoordinate());
        int target = index(targetUnit.getxCoordinate(), targetUnit.getyCoordinate());
        if (start < 0 || target < 0) return Collections.emptyList();

        boolean[] blocked = new boolean[SIZE];
        if (existingUnitList != null) {
            for (Unit unit : existingUnitList) {
                if (unit == null || !unit.isAlive() || unit == attackUnit || unit == targetUnit) continue;
                int cell = index(unit.getxCoordinate(), unit.getyCoordinate());
                if (cell >= 0) blocked[cell] = true;
            }
        }
        blocked[start] = blocked[target] = false;
        int[] previous = new int[SIZE];
        Arrays.fill(previous, -1);
        int[] queue = new int[SIZE];
        int head = 0, tail = 0;
        previous[start] = start;
        queue[tail++] = start;

        // Every neighboring cell, including diagonals, costs one move.
        while (head < tail && previous[target] == -1) {
            int cell = queue[head++];
            int x = cell / HEIGHT, y = cell % HEIGHT;
            for (int dx = -1; dx <= 1; dx++) {
                for (int dy = -1; dy <= 1; dy++) {
                    if (dx == 0 && dy == 0) continue;
                    int next = index(x + dx, y + dy);
                    if (next < 0 || blocked[next] || previous[next] != -1) continue;
                    previous[next] = cell;
                    queue[tail++] = next;
                }
            }
        }
        if (previous[target] == -1) return Collections.emptyList();
        List<Edge> path = new ArrayList<>();
        for (int cell = target;; cell = previous[cell]) {
            path.add(new Edge(cell / HEIGHT, cell % HEIGHT));
            if (cell == start) break;
        }
        Collections.reverse(path);
        return path;
    }

    private int index(int x, int y) {
        return x >= 0 && x < WIDTH && y >= 0 && y < HEIGHT ? x * HEIGHT + y : -1;
    }
}
