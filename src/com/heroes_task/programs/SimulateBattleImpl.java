package com.heroes_task.programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.PrintBattleLog;
import com.battle.heroes.army.programs.SimulateBattle;
import java.util.*;

public class SimulateBattleImpl implements SimulateBattle {
    // The game can inject its own logger into this field.
    private PrintBattleLog printBattleLog = (unit, target) ->
            System.out.println(unit.getName() + " -> " + (target == null ? "no target" : target.getName()));

    public void setPrintBattleLog(PrintBattleLog logger) {
        this.printBattleLog = Objects.requireNonNull(logger);
    }

    @Override
    public void simulate(Army playerArmy, Army computerArmy) throws InterruptedException {
        Objects.requireNonNull(playerArmy);
        Objects.requireNonNull(computerArmy);
        while (hasAlive(playerArmy) && hasAlive(computerArmy)) {
            if (Thread.currentThread().isInterrupted()) throw new InterruptedException();
            List<Unit> player = roundOrder(playerArmy);
            List<Unit> computer = roundOrder(computerArmy);
            List<Integer> before = state(playerArmy, computerArmy);
            int p = 0, c = 0;
            boolean playerTurn = player.get(0).getBaseAttack() >= computer.get(0).getBaseAttack();

            while (hasAlive(playerArmy) && hasAlive(computerArmy)) {
                if (Thread.currentThread().isInterrupted()) throw new InterruptedException();
                while (p < player.size() && !player.get(p).isAlive()) p++;
                while (c < computer.size() && !computer.get(c).isAlive()) c++;
                if (p == player.size() && c == computer.size()) break;

                Unit unit;
                if ((playerTurn && p < player.size()) || c == computer.size()) {
                    unit = player.get(p++);
                    playerTurn = false;
                } else {
                    unit = computer.get(c++);
                    playerTurn = true;
                }

                Unit target = unit.getProgram() == null ? null : unit.getProgram().attack();
                printBattleLog.printBattleLog(unit, target);
            }

            // Avoid an infinite battle if a complete round changes neither health nor positions.
            if (before.equals(state(playerArmy, computerArmy))) break;
        }
    }

    private boolean hasAlive(Army army) {
        for (Unit unit : army.getUnits()) if (unit != null && unit.isAlive()) return true;
        return false;
    }

    private List<Unit> roundOrder(Army army) {
        List<Unit> result = new ArrayList<>();
        for (Unit unit : army.getUnits()) if (unit != null && unit.isAlive()) result.add(unit);
        result.sort(Comparator.comparingInt(Unit::getBaseAttack).reversed());
        return result;
    }

    private List<Integer> state(Army a, Army b) {
        List<Integer> result = new ArrayList<>();
        for (Army army : List.of(a, b)) {
            for (Unit unit : army.getUnits()) {
                if (unit == null) continue;
                result.add(unit.isAlive() ? 1 : 0);
                result.add(unit.getHealth());
                result.add(unit.getxCoordinate());
                result.add(unit.getyCoordinate());
            }
        }
        return result;
    }
}
