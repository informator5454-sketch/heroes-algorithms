package com.heroes_task.programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.SuitableForAttackUnitsFinder;
import java.util.*;

public class SuitableForAttackUnitsFinderImpl implements SuitableForAttackUnitsFinder {
    @Override
    public List<Unit> getSuitableUnits(List<List<Unit>> unitsByRow, boolean isLeftArmyTarget) {
        List<Unit> result = new ArrayList<>();
        if (unitsByRow == null) return result;
        int direction = isLeftArmyTarget ? -1 : 1;
        for (List<Unit> row : unitsByRow) {
            if (row == null) continue;
            Set<Integer> occupied = new HashSet<>();
            for (Unit unit : row) {
                if (unit != null && unit.isAlive()) occupied.add(unit.getyCoordinate());
            }
            for (Unit unit : row) {
                if (unit != null && unit.isAlive()
                        && !occupied.contains(unit.getyCoordinate() + direction)) {
                    result.add(unit);
                }
            }
        }
        return result;
    }
}
