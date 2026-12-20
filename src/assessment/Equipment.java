package assessment;

/** One equipment type; quantities are units, not individually tracked assets. */
public class Equipment {
    // private final int id;
    private final int id;
    private final String name;
    private final Category category;
    private final int total; // total can also change?
    private int available;

    public Equipment(){
        this.id = 0;
        this.category = null;
        this.total = 0;
        this.available=0;
        this.name="";
    }

    // id field to be removed in the future.......
    public Equipment(int id, String name, Category category, int total) {
        if (id <= 0 || name == null || name.isBlank() || category == null || total <= 0) {
            throw new IllegalArgumentException("Positive ID/quantity, name and category are required.");
        }
        this.id = id;
        this.name = name.trim();
        this.category = category;
        this.total = total;
        this.available = total;
    }

 

    public int getId() { return id; }
    public String getName() { return name; }
    public Category getCategory() { return category; }
    public int getTotal() { return total; }
    public int getAvailable() { return available; }
    public int getBorrowed() { return total - available; }
    
    public void setAvailable(int available) {
        if (available < 0 || available > total) {
            throw new IllegalArgumentException("Available quantity must be between 0 and total.");
        }
        this.available = available;
    }

    void borrow(int quantity) {
        if (quantity <= 0 || quantity > available) {
            throw new IllegalArgumentException("Quantity must be positive and no greater than available stock.");
        }
        available -= quantity;

    }

    void returnUnits(int quantity) {
        if (quantity <= 0 || quantity > getBorrowed()) {
            throw new IllegalArgumentException("Quantity must be positive and no greater than borrowed stock.");
        }
        available += quantity;
    }
}
