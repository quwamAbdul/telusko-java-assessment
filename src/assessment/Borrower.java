package assessment;

import java.sql.Connection;
import java.sql.Statement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class Borrower {
    private final List<Borrower> borrowers = new ArrayList<>();

    // here, we have a private fileds for the Borrower class, 
    // including borrowerName, borrowerType, totalOutstanding, and nextId, encapsulation type shii.
    private String borrowerName;
    private BorrowerTypes borrowerType;
    private int totalOutstanding; 
    // private Connection connection = ConnectionConfig.getConnection(); // i made this private, what is the effect if i made it public so 
    private int id;

    // Yeah, the constructor, i believe we all know what this means, right?
    // You got it! to parametrize the Borrower class, and initialize the fields with the provided values.
    public Borrower(int id, String borrowerName, BorrowerTypes borrowerType, int totalOutstanding) {
        this.id = id;
        this.borrowerName = borrowerName;
        this.borrowerType = borrowerType;
        this.totalOutstanding = totalOutstanding;
    }

    public Borrower (){}


    public int getBorrowerId(){
        return id;
    }

    public void addBorrower(String borrowerName, BorrowerTypes borrowerType, int totalOutstanding) {
        
        try(Connection connection = ConnectionConfig.getConnection()){ // try-with resources automatically close the connection
            // Connection connection = ConnectionConfig.getConnection(); 
            String borrowerInsertionQuery = """
                                        INSERT INTO borrower (borrower_name, borrower_type, total_outstanding)
                                        VALUES (?, ?, ?)
                                        """;
            PreparedStatement statement = connection.prepareStatement(borrowerInsertionQuery);

            statement.setString(1, borrowerName);
            statement.setString(2, borrowerType.name());
            statement.setInt(3, totalOutstanding);

            statement.executeUpdate();

        }

        catch(SQLException e){
            throw new RuntimeException("Unable to insert borrower.", e);}
    }

    public Borrower find(int borrowerId) {
        try (Connection connection = ConnectionConfig.getConnection()){
            String searchBorrower = """
                                        SELECT * FROM borrower WHERE borrower_id = ?
                                    """;

            PreparedStatement statement = connection.prepareStatement(searchBorrower);

            statement.setInt(1, borrowerId); // pass the borrowerId to the query's placeholder.

            try (ResultSet result = statement.executeQuery()){

                if (result.next()){

                    return new Borrower(
                            result.getInt("borrower_id"),
                            result.getString("borrower_name"),
                            BorrowerTypes.valueOf(result.getString("borrower_type")),
                            result.getInt("total_outstanding")
                    );
                }
            } return null;


        } catch (SQLException e){throw new RuntimeException("No borrower with ID " + borrowerId);}

    }
    // a method to list all borrowers, this will return a copy of the list of borrowers,
    // so that the original list cannot be modified outside of this class.
    public List<Borrower> allBorrowers() { 

        try(Connection connection = ConnectionConfig.getConnection()){

            String query = """
                                SELECT * FROM borrower
                            """; 

            Statement statement = connection.createStatement();

            ResultSet result = statement.executeQuery(query);

            while (result.next()){
                borrowers.add(new Borrower(
                        result.getInt("borrower_id"),
                        result.getString("borrower_name"),
                        BorrowerTypes.valueOf(result.getString("borrower_type")),
                        result.getInt("total_outstanding")
                ));
            } return borrowers;
            
        } catch (SQLException e){e.printStackTrace();}
        return null;
     }


    // now, we expose the private fields  using the getter method, sharp!
    // public int getBorrowerId() { return nextId; }
    public String getBorrowerName() { return borrowerName; }
    public BorrowerTypes getBorrowerType() { return borrowerType; }
    public int getBorrowerOutstanding() { return totalOutstanding; }

    public void setBorrowerOutstanding(int totalOutstanding) {
        if (totalOutstanding < 0) {
            throw new IllegalArgumentException("Total outstanding cannot be negative.");
        }
        this.totalOutstanding = totalOutstanding;
    }
}
