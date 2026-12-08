package mn.edu.must.sqat;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

import static mn.edu.must.sqat.GumballMachine.State.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

class ExplorerTest {
    @Test
    void allSequencesUpToDepthFivePreserveInvariants() {
        String[] events = {"insertCoin", "ejectCoin", "turnCrank", "refill(2)"};
        int checked = 0, violations = 0;
        String shortest = null;
        for (int depth = 0; depth <= 5; depth++) {
            int depthChecked = 0, depthViolations = 0;
            for (int initial : new int[]{0, 1, 3}) {
                for (int code = 0; code < (1 << (2 * depth)); code++) {
                    GumballMachine m = new GumballMachine(initial);
                    List<String> path = new ArrayList<>();
                    for (int step = depth - 1; step >= 0; step--) {
                        String event = events[(code >> (2 * step)) & 3];
                        path.add(event);
                        switch (event) {
                            case "insertCoin" -> m.insertCoin();
                            case "ejectCoin" -> m.ejectCoin();
                            case "turnCrank" -> m.turnCrank();
                            case "refill(2)" -> m.refill(2);
                            default -> throw new IllegalStateException(event);
                        }
                    }
                    List<String> broken = new ArrayList<>();
                    if (m.getGumballs() < 0) broken.add("I1");
                    if ((m.getState() == SOLD_OUT) != (m.getGumballs() == 0)) broken.add("I2");
                    if (m.hasCoin() != (m.getState() == READY)) broken.add("I3");
                    checked++;
                    depthChecked++;
                    if (!broken.isEmpty()) {
                        violations++;
                        depthViolations++;
                        if (shortest == null) shortest = "initial=" + initial + ", events=" + path
                                + ", violated=" + broken + ", state=" + m.getState()
                                + ", gumballs=" + m.getGumballs() + ", hasCoin=" + m.hasCoin()
                                + ", dispensed=" + m.getDispensed();
                    }
                }
            }
            System.out.printf("Depth %d: checked=%d, violations=%d%n", depth, depthChecked, depthViolations);
        }
        System.out.println("Total sequences checked: " + checked);
        System.out.println("Violating sequences: " + violations);
        System.out.println("Shortest counterexample: " + (shortest == null ? "none" : shortest));
        assertEquals(4095, checked, "All sequences at depths 0 through 5 must be checked");
        assertEquals(0, violations, "Invariant violation: " + shortest);
    }
}
