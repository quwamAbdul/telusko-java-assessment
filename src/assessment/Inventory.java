package assessment;

import java.sql.Statement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Business rules live here, independent of terminal input/output. */
// public final class Inventory {
public class Inventory extends Equipment{
    public List<Equipment> equipments = new ArrayList<>();
    // private Category category;
    // private final List<Equipment> equipments = new ArrayList<>();

    private int nextId = 1;

    // public Equipment add(String name, Category category, int quantity) {
    //     Equipment item = new Equipment(nextId, name, category, quantity);
    //     equipments.add(item);
    //     nextId++;
    //     return item;
    // }

    public Equipment add(String name, Category category, int quantity){

        try(Connection connection = ConnectionConfig.getConnection()){
            
            String insertEquipmentQuery = """
                                            INSERT INTO equipment (equipment_name, category, total_quantity,
                                            available_quantity, borrowed_quantity)
                                            VALUES(?, ?, ?, ?, ?)
                                            """;

            PreparedStatement statement = connection.prepareStatement(insertEquipmentQuery);
            statement.setString(1, name);
            statement.setString(2, category.name());
            statement.setInt(3, quantity);
            statement.setInt(4, quantity);
            statement.setInt(5, 0);
            // return new Equipment(quantity, name, category, quantity);

            statement.executeUpdate();

        } catch(SQLException e){ System.out.println("An Error Occured " + e);}

        return new Equipment(nextId, name, category, quantity);
    }


    public void list() {

        try(Connection connection = ConnectionConfig.getConnection()){

            String query = """
                                SELECT * FROM equipment
                            """; 

            Statement statement = connection.createStatement();

            ResultSet rs = statement.executeQuery(query);

            while (rs.next()){
                System.out.println("(ID: " + rs.getInt("equipment_id") + ", Name: " +
                                    rs.getString("equipment_name") + ", Category: " +
                                    rs.getString("category") + ", Total Quantity: " +
                                    rs.getInt("total_quantity") + ", Available: " +
                                    rs.getInt("available_quantity") + ", Borrowed: " +
                                    rs.getInt("borrowed_quantity") + ")");
            }

        } catch (SQLException e){e.printStackTrace();}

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
