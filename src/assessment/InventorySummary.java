package assessment;


public final class InventorySummary extends Inventory {
    
    private Inventory inventory;

    public InventorySummary(Inventory inventory){
        this.inventory = inventory;
    }

    public long[] summary(){
        // long[] counts = new long[3];
        
        return inventory.totals();
    }

}
