package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.GeneratePreset;

import java.util.*;

public class GeneratePresetImpl implements GeneratePreset {

    private static final int WIDTH = 3;
    private static final int HEIGHT = 21;
    private final Random random = new Random();

    @Override
    public Army generate(List<Unit> unitList, int maxPoints) {
        List<Unit> sorted = new ArrayList<>(unitList);
        sorted.sort((u1, u2) -> {
            double a1 = (double) u1.getBaseAttack() / u1.getCost();
            double a2 = (double) u2.getBaseAttack() / u2.getCost();
            int cmp = Double.compare(a2, a1);
            if (cmp != 0) return cmp;
            double h1 = (double) u1.getHealth() / u1.getCost();
            double h2 = (double) u2.getHealth() / u2.getCost();
            return Double.compare(h2, h1);
        });

        LinkedList<Unit> candidates = new LinkedList<>(sorted);
        Map<String, Integer> typeCount = new HashMap<>();
        List<Unit> army = new ArrayList<>();
        int totalCost = 0;

        while (maxPoints > 0 && !candidates.isEmpty()) {
            Unit proto = candidates.peek();
            String type = proto.getUnitType();
            int count = typeCount.getOrDefault(type, 0);

            if (count >= 11) {
                candidates.poll();
                continue;
            }

            if (maxPoints < proto.getCost()) {
                candidates.poll();
                continue;
            }

            int[] coords = findAvailableCoordinates(army);
            if (coords == null) {
                break;
            }

            count++;
            typeCount.put(type, count);
            Unit unit = new Unit(
                    type + " " + count,
                    type,
                    proto.getHealth(),
                    proto.getBaseAttack(),
                    proto.getCost(),
                    proto.getAttackType(),
                    copyMap(proto.getAttackBonuses()),
                    copyMap(proto.getDefenceBonuses()),
                    coords[0], coords[1]
            );

            army.add(unit);
            totalCost += proto.getCost();
            maxPoints -= proto.getCost();
        }

        Army armyObj = new Army(army);
        armyObj.setPoints(totalCost);
        return armyObj;
    }

    private int[] findAvailableCoordinates(List<Unit> existingUnits) {
        int attempts = 0;
        while (attempts < 100) {
            int x = random.nextInt(WIDTH);
            int y = random.nextInt(HEIGHT);

            boolean occupied = existingUnits.stream()
                    .anyMatch(u -> u.getxCoordinate() == x && u.getyCoordinate() == y);

            if (!occupied) {
                return new int[]{x, y};
            }
            attempts++;
        }
        return null;
    }

    private static Map<String, Double> copyMap(Map<String, Double> original) {
        return (original != null) ? new HashMap<>(original) : new HashMap<>();
    }
}
