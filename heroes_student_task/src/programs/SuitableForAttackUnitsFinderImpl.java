package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.SuitableForAttackUnitsFinder;

import java.util.ArrayList;
import java.util.List;

public class SuitableForAttackUnitsFinderImpl implements SuitableForAttackUnitsFinder {

    @Override
    public List<Unit> getSuitableUnits(List<List<Unit>> unitsByRow, boolean isLeftArmyTarget) {
        List<Unit> suitableUnits = new ArrayList<>();
        int numRows = unitsByRow.size();

        for (int x = 0; x < numRows; x++) {
            List<Unit> col = unitsByRow.get(x);
            for (Unit unit : col) {
                if (!unit.isAlive()) continue;

                int y = unit.getyCoordinate();
                boolean blocked = false;

                if (isLeftArmyTarget) {
                    if (x + 1 < numRows) {
                        for (Unit neighbor : unitsByRow.get(x + 1)) {
                            if (neighbor.isAlive() && neighbor.getyCoordinate() == y) {
                                blocked = true;
                                break;
                            }
                        }
                    }
                } else {
                    if (x - 1 >= 0) {
                        for (Unit neighbor : unitsByRow.get(x - 1)) {
                            if (neighbor.isAlive() && neighbor.getyCoordinate() == y) {
                                blocked = true;
                                break;
                            }
                        }
                    }
                }

                if (!blocked) {
                    suitableUnits.add(unit);
                }
            }
        }

        return suitableUnits;
    }
}
