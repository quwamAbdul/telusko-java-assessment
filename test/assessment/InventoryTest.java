package assessment;

/** Dependency-free baseline regression tests; failures do not depend on -ea. */
public final class InventoryTest {
    private static int checks;

    public static void main(String[] args) {
        Inventory inventory = new Inventory();
        InventorySummary inventorySummary = new InventorySummary(inventory);
        check(inventory.list().isEmpty(), "starts empty");
        check(inventorySummary.summary()[0] == 0, "empty totals");
        // check(inventory.totals()[0] == 0, "empty totals");
        rejects(() -> inventory.add(" ", Category.TOOL, 2));
        rejects(() -> inventory.add("Drill", null, 2));
        rejects(() -> inventory.add("Drill", Category.TOOL, 0));
        Equipment drill = inventory.add(" Drill ", Category.TOOL, 3);
        check(drill.getId() == 1, "failed additions do not consume IDs");
        check(drill.getName().equals("Drill"), "trim name");
        check(inventory.search(" DRi ").size() == 1, "case-insensitive trimmed search");
        check(inventory.search("missing").isEmpty(), "no matches");
        rejects(() -> inventory.search(" "));
        rejects(() -> inventory.find(99));
        rejects(() -> inventory.borrow(1, 0));
        rejects(() -> inventory.borrow(1, -1));
        rejects(() -> inventory.borrow(1, 4));
        check(drill.getAvailable() == 3, "failed borrowing leaves stock intact");
        inventory.borrow(1, 3);
        check(drill.getAvailable() == 0 && drill.getBorrowed() == 3, "borrow exact stock");
        rejects(() -> inventory.borrow(1, 1));
        rejects(() -> inventory.returnUnits(1, 4));
        rejects(() -> inventory.returnUnits(1, -1));
        check(drill.getBorrowed() == 3, "failed return leaves stock intact");
        inventory.returnUnits(1, 1);
        check(drill.getAvailable() == 1 && drill.getBorrowed() == 2, "partial return");
        inventory.returnUnits(1, 2);
        rejects(() -> inventory.returnUnits(1, 1));
        inventory.add("Laptop", Category.COMPUTER, Integer.MAX_VALUE);
        // check(inventory.totals()[0] == 2147483650L, "aggregate uses long without overflow");
        check(inventorySummary.summary()[0] == 2147483650L, "aggregate uses long without overflow");
        // check(inventory.totals()[0] == inventory.totals()[1] + inventory.totals()[2], "stock invariant");
        check(inventorySummary.summary()[0] == inventorySummary.summary()[1] + inventorySummary.summary()[2], "stock invariant");
        try {
            inventory.list().clear();
            throw new AssertionError("list must protect collection membership");
        } catch (UnsupportedOperationException expected) { checks++; }
        System.out.println("PASS: " + checks + " baseline checks. Assessment extensions are not tested here.");
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
        checks++;
    }

    private static void rejects(Runnable operation) {
        try { operation.run(); }
        catch (IllegalArgumentException expected) { checks++; return; }
        throw new AssertionError("Expected IllegalArgumentException");
    }
}