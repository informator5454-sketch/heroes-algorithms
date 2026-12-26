package com.heroes_task.programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.GeneratePreset;
import java.util.*;

public class GeneratePresetImpl implements GeneratePreset {
    private static final int TYPE_LIMIT = 11;
    private static final int ROWS = 3;
    private static final int HEIGHT = 21;

    @Override
    public Army generate(List<Unit> unitList, int maxPoints) {
        List<Unit> result = new ArrayList<>();
        Army army = new Army(result);
        if (unitList == null || maxPoints <= 0) {
            army.setPoints(0);
            return army;
        }

        List<Unit> types = new ArrayList<>();
        for (Unit unit : unitList) {
            if (unit != null && unit.getCost() > 0) {
                types.add(unit);
            }
        }
        // Compare ratios exactly using cross multiplication.
        types.sort((a, b) -> {
            int byAttack = Long.compare((long) b.getBaseAttack() * a.getCost(),
                    (long) a.getBaseAttack() * b.getCost());
            if (byAttack != 0) return byAttack;
            return Long.compare((long) b.getHealth() * a.getCost(),
                    (long) a.getHealth() * b.getCost());
        });

        Map<String, Integer> counts = new HashMap<>();
        int remaining = maxPoints;
        for (Unit type : types) {
            int used = counts.getOrDefault(type.getUnitType(), 0);
            int amount = Math.min(TYPE_LIMIT - used, remaining / type.getCost());
            amount = Math.min(amount, ROWS * HEIGHT - result.size());
            for (int i = 0; i < amount; i++) {
                int slot = result.size();
                // Computer units occupy the left three columns; all cells are unique.
                int x = ROWS - 1 - slot / HEIGHT;
                int y = slot % HEIGHT;
                Unit unit = new Unit(type.getUnitType() + "-" + (slot + 1),
                        type.getUnitType(), type.getHealth(), type.getBaseAttack(),
                        type.getCost(), type.getAttackType(), copy(type.getAttackBonuses()),
                        copy(type.getDefenceBonuses()), x, y);
                result.add(unit);
            }
            counts.put(type.getUnitType(), used + amount);
            remaining -= amount * type.getCost();
            if (remaining == 0 || result.size() == ROWS * HEIGHT) break;
        }
        army.setUnits(result);
        army.setPoints(maxPoints - remaining);
        return army;
    }

    private Map<String, Double> copy(Map<String, Double> bonuses) {
        return bonuses == null ? new HashMap<>() : new HashMap<>(bonuses);
    }
}
