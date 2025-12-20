package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.PrintBattleLog;
import com.battle.heroes.army.programs.SimulateBattle;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;

public class SimulateBattleImpl implements SimulateBattle {

    private PrintBattleLog printBattleLog;

    @Override
    public void simulate(Army playerArmy, Army computerArmy) throws InterruptedException {

        int round = 0;

        while (hasAliveUnits(playerArmy) && hasAliveUnits(computerArmy)) {

            HashSet<Unit> processedThisRound = new HashSet<>();
            List<Unit> turnQueue = new ArrayList<>();
            collectAliveUnits(turnQueue, playerArmy.getUnits());
            collectAliveUnits(turnQueue, computerArmy.getUnits());

            if (turnQueue.isEmpty()) break;

            turnQueue.sort(Comparator.comparingInt(Unit::getBaseAttack).reversed());

            boolean roundProgress = false;

            for (Unit attacker : turnQueue) {
                if (!attacker.isAlive() || processedThisRound.contains(attacker)) continue;

                Unit target = attacker.getProgram().attack();

                if (target != null && printBattleLog != null) {
                    printBattleLog.printBattleLog(attacker, target);
                }

                roundProgress = true;
                processedThisRound.add(attacker);
            }

            if (!roundProgress) {
                break;
            }

            round++;
            System.out.println();
            System.out.println("Round " + round + " is over!");
            System.out.println("Player army has " + countAlive(playerArmy) + " units");
            System.out.println("Computer army has " + countAlive(computerArmy) + " units");
            System.out.println();
        }

        System.out.println("Battle is over!");
    }

    private boolean hasAliveUnits(Army army) {
        return army.getUnits().stream().anyMatch(Unit::isAlive);
    }

    private int countAlive(Army army) {
        return (int) army.getUnits().stream().filter(Unit::isAlive).count();
    }

    private void collectAliveUnits(List<Unit> target, List<Unit> source) {
        for (Unit unit : source) {
            if (unit.isAlive()) {
                target.add(unit);
            }
        }
    }
}
