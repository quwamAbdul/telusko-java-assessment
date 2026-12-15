package assessment;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Business rules live here, independent of terminal input/output. */
// public final class Inventory {
public class Inventory extends Equipment{
    public List<Equipment> equipments = new ArrayList<>();
    private Category category;
    // private final List<Equipment> equipments = new ArrayList<>();

    private int nextId = 1;

    public Equipment add(String name, Category category, int quantity) {
        Equipment item = new Equipment(nextId, name, category, quantity);
        equipments.add(item);
        nextId++;
        return item;
    }

    public List<Equipment> list() {
        return List.copyOf(equipments);
    }

    public Equipment find(int id) {
        for (Equipment item : equipments) {
            if (item.getId() == id) return item;
        }
        throw new IllegalArgumentException("No equipment with ID " + id + ".");
    }

    public List<Equipment> search(String query) {
        if (query == null || query.isBlank()) {
            throw new IllegalArgumentException("Search text cannot be blank.");
        }
        List<Equipment> matches = new ArrayList<>();
        String normalized = query.trim().toLowerCase(Locale.ROOT);
        for (Equipment item : equipments) {
            if (item.getName().toLowerCase(Locale.ROOT).contains(normalized)) matches.add(item);
        }
        return matches;
    }

    public void borrow(int id, int quantity) {
         find(id).borrow(quantity); 
        } // add borrower info as arg
    
    public void returnUnits(int id, int quantity) { find(id).returnUnits(quantity); }

    public long[] totals() {
        // Fixed positions: total, available, borrowed. An assessment task replaces this with a named type.
        // long[] counts = new long[3];
        long[] counts = new long[3];

        for (Equipment item : equipments) {

            counts[0] += item.getTotal();
            counts[1] += item.getAvailable();
            counts[2] += item.getBorrowed();
        }
        return counts;
    }

    
    public String getAllCategories(){
        String catStrings = "";
        for (Category item : Category.values()){
            catStrings = catStrings.isEmpty() ? item.toString() : catStrings + ", " + item.toString();
        }
        return "The categories: " +catStrings+ " are:";
    }
}
