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
public class Inventory{

    public List<Equipment> equipments = new ArrayList<>();
    // private Category category;
    // private final List<Equipment> equipments = new ArrayList<>();

    // private int nextId = 1;

    // public Equipment add(String name, Category category, int quantity) {
    //     Equipment item = new Equipment(nextId, name, category, quantity);
    //     equipments.add(item);
    //     nextId++;
    //     return item;
    // }

    public void add(String name, Category category, int quantity){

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

            statement.executeUpdate();

            // retu

        } catch(SQLException e){ System.out.println("An Error Occured " + e);}

    }


    public List<Equipment> allEquipments() {

        List<Equipment> equipments = new ArrayList<>();

        try (Connection connection = ConnectionConfig.getConnection()) {

            String query = """
                                SELECT * FROM equipment
                            """;

            Statement statement = connection.createStatement();

            ResultSet rs = statement.executeQuery(query);

            while (rs.next()) {
                equipments.add(new Equipment(
                    rs.getInt("equipment_id"),
                    rs.getString("equipment_name"),
                    Category.valueOf(rs.getString("category")),
                    rs.getInt("total_quantity"),
                    rs.getInt("available_quantity"),
                    rs.getInt("borrowed_quantity")
                ));
            }

            return equipments;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return equipments;
    }

    
    public Equipment find(int equipmentId) {
        try (Connection connection = ConnectionConfig.getConnection()){
            String searchEquipment = """
                                        SELECT * FROM equipment WHERE equipment_id = ?
                                    """;

            PreparedStatement statement = connection.prepareStatement(searchEquipment);

            statement.setInt(1, equipmentId); // pass the equipmentId to the query's placeholder.

            try (ResultSet result = statement.executeQuery()){

                if (result.next()){
                    
                    return new Equipment(
                        result.getInt("equipment_id"),
                        result.getString("equipment_name"),
                        Category.valueOf(result.getString("category")),
                        result.getInt("total_quantity"),
                        result.getInt("available_quantity"),
                        result.getInt("borrowed_quantity")
                    );
                }
            } return null; //else(return null)

        } catch (SQLException e){throw new RuntimeException("No Equipment with ID " + equipmentId);}
    }

    // public List<Equipment> search(String query) {
    //     if (query == null || query.isBlank()) {
    //         throw new IllegalArgumentException("Search text cannot be blank.");
    //     }
    //     List<Equipment> matches = new ArrayList<>();
    //     String normalized = query.trim().toLowerCase(Locale.ROOT);
    //     for (Equipment item : equipments) {
    //         if (item.getName().toLowerCase(Locale.ROOT).contains(normalized)) matches.add(item);
    //     }
    //     return matches;
    // }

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
