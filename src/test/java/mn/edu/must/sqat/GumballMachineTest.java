package mn.edu.must.sqat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static mn.edu.must.sqat.GumballMachine.State.*;
import static org.junit.jupiter.api.Assertions.*;

class GumballMachineTest {

    @Test
    void positiveStockStartsIdle() {
        GumballMachine m = new GumballMachine(3);
        assertMachine(m, IDLE, 3, 0);
        assertFalse(m.hasCoin());
    }

    @Test
    void zeroStockStartsSoldOut() {
        GumballMachine m = new GumballMachine(0);
        assertMachine(m, SOLD_OUT, 0, 0);
        assertFalse(m.hasCoin());
    }

    @Test
    void idleInsertCoinBecomesReady() {
        GumballMachine m = new GumballMachine(3);
        assertOutcome(m.insertCoin(), true, m, READY, 3, 0);
    }

    @Test
    void idleEjectCoinIsIgnored() {
        GumballMachine m = new GumballMachine(3);
        assertOutcome(m.ejectCoin(), false, m, IDLE, 3, 0);
    }

    @Test
    void idleTurnCrankIsIgnored() {
        GumballMachine m = new GumballMachine(3);
        assertOutcome(m.turnCrank(), false, m, IDLE, 3, 0);
    }

    @Test
    void idleRefillStaysIdle() {
        GumballMachine m = new GumballMachine(3);
        assertOutcome(m.refill(2), true, m, IDLE, 5, 0);
    }

    @Test
    void readyInsertCoinIsIgnored() {
        GumballMachine m = new GumballMachine(3);
        assertTrue(m.insertCoin());
        assertOutcome(m.insertCoin(), false, m, READY, 3, 0);
    }

    @Test
    void readyEjectCoinBecomesIdle() {
        GumballMachine m = new GumballMachine(3);
        assertTrue(m.insertCoin());
        assertOutcome(m.ejectCoin(), true, m, IDLE, 3, 0);
    }

    @Test
    void readyTurnCrankWithStockBecomesIdle() {
        GumballMachine m = new GumballMachine(3);
        assertTrue(m.insertCoin());
        assertOutcome(m.turnCrank(), true, m, IDLE, 2, 1);
    }

    @Test
    void readyTurnCrankLastGumballBecomesSoldOut() {
        GumballMachine m = new GumballMachine(1);
        assertTrue(m.insertCoin());
        assertOutcome(m.turnCrank(), true, m, SOLD_OUT, 0, 1);
    }

    @Test
    void readyRefillStaysReady() {
        GumballMachine m = new GumballMachine(3);
        assertTrue(m.insertCoin());
        assertOutcome(m.refill(2), true, m, READY, 5, 0);
    }

    @Test
    void soldOutInsertCoinIsIgnored() {
        GumballMachine m = new GumballMachine(0);
        assertOutcome(m.insertCoin(), false, m, SOLD_OUT, 0, 0);
    }

    @Test
    void soldOutEjectCoinIsIgnored() {
        GumballMachine m = new GumballMachine(0);
        assertOutcome(m.ejectCoin(), false, m, SOLD_OUT, 0, 0);
    }

    @Test
    void soldOutTurnCrankIsIgnored() {
        GumballMachine m = new GumballMachine(0);
        assertOutcome(m.turnCrank(), false, m, SOLD_OUT, 0, 0);
    }

    @Test
    void soldOutRefillBecomesIdle() {
        GumballMachine m = new GumballMachine(0);
        assertOutcome(m.refill(2), true, m, IDLE, 2, 0);
    }

    @ParameterizedTest(name = "{0}, refill({1})")
    @CsvSource({"IDLE, 0", "IDLE, -1", "READY, 0", "READY, -1",
            "SOLD_OUT, 0", "SOLD_OUT, -1"})
    void nonPositiveRefillLeavesMachineUnchanged(GumballMachine.State state, int n) {
        int stock = state == SOLD_OUT ? 0 : 3;
        GumballMachine m = new GumballMachine(stock);
        if (state == READY) assertTrue(m.insertCoin());
        boolean coin = m.hasCoin();
        assertOutcome(m.refill(n), false, m, state, stock, 0);
        assertEquals(coin, m.hasCoin());
    }

    @Test
    void negativeInitialStockIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new GumballMachine(-1));
    }

    @Test
    void lastGumballClearsCoinAfterInsertCoinThenTurnCrank() {
        GumballMachine m = new GumballMachine(1);
        assertTrue(m.insertCoin());
        assertTrue(m.turnCrank());
        assertMachine(m, SOLD_OUT, 0, 1);
        assertFalse(m.hasCoin(), "The spent coin must be cleared after the last gumball");
    }

    private static void assertOutcome(boolean actual, boolean expected, GumballMachine m,
                                      GumballMachine.State state, int stock, int dispensed) {
        assertEquals(expected, actual);
        assertMachine(m, state, stock, dispensed);
    }

    private static void assertMachine(GumballMachine m, GumballMachine.State state,
                                      int stock, int dispensed) {
        assertAll(() -> assertEquals(state, m.getState()),
                () -> assertEquals(stock, m.getGumballs()),
                () -> assertEquals(dispensed, m.getDispensed()));
    }
}
