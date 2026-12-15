package assessment;

public class CategorySummary extends Inventory {

    private Inventory inventory;
    // private Equipment equipments;

    public CategorySummary(Inventory inventory){
        this.inventory = inventory;
        // this.equipments = equipments;
    }

    public void summary() {

    long[] total = inventory.totals();

    System.out.printf("%-15s %10s %10s %10s%n",
            "Category", "Total", "Available", "Borrowed");

    System.out.printf("%-15s %10d %10d %10d%n",
            inventory.getAllCategories(),
            total[0],
            total[1],
            total[2]);
    }
    
}



    
