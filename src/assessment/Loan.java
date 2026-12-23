package assessment;

import java.util.List;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

final public class Loan {

    // create all the necessary fields for the Loan class
    private final LoanPolicy loanPolicy;
    // private final List<Loan> loans; // List to store all the loans
    private Inventory inventory; // Reference to the Inventory class to access equipment
    // private final Borrower borrowerManager; 
    private final int loanId; // Unique identifier for each loan
    private Borrower borrowers; // Reference to the Borrower class to access borrower details
    private Equipment equipment; // Reference to the Equipment class to access equipment details
    // private final int originalQuantity; // The original quantity of equipment borrowed
    private int outstandingQuantity; // The remaining quantity of equipment that has not been returned
    private int borrowerId;
    private int equipmentId;
    private int loanQuantity;
    private Boolean loanStatus;


    // Constructor for the Loan class that initializes the loans list, inventory, and borrowerManager
    // this will be initialized in the main class and passed to the Loan class (inventory, borrowerManager)

    // public Loan(int )
    public Loan(Inventory inventory, Borrower borrower, LoanPolicy loanPolicy) {
        // this.loans = new ArrayList<>();
        this.inventory = inventory;
        this.borrowers = borrower;
        this.loanPolicy = loanPolicy;
        this.loanId = 0;
        // this.borrower = null;
        // this.equipment = null;
        // this.originalQuantity = 0;
    }


    public Loan(int loan_id, int borrower_id, int equipment_id, int loan_quantity, Boolean loan_status){
        this.loanId = loan_id;
        this.borrowerId = borrower_id;
        this.equipmentId = equipment_id;
        this.loanQuantity = loan_quantity;
        this.loanStatus = loan_status;
        this.loanPolicy = null;
    }

    // initialize the method, you know, encapulation type shii.
    public int getLoanId() { return loanId; }
    public Borrower getBorrower() { return borrowers; }
    public int getBorrowerId() { return borrowerId; }
    public int getEquipmentId() { return equipmentId; }
    public Equipment getEquipment() { return equipment; }
    // public int getOriginalQuantity() { return originalQuantity; }
    public int getOutstandingQuantity() { return outstandingQuantity; }

    // and yeah, this is interesting. An addition to indicate if the loan is still open or all outstanding units
    // have been returned. just check if the outstanding quantity is greater than 0, if so, return true, else false.
    // the implemtatin was done with ternary operator, cool, innit?
    public boolean isOpen() { return outstandingQuantity > 0; }

    public void registerLoan(int borrowerId, int equipmentId, int loanQuantity) {

        // Retrieve the borrower and equipment records using their respective IDs.
        Borrower borrower = borrowers.find(borrowerId);
        Equipment equipment = inventory.find(equipmentId);

        if (borrower == null) {
            throw new IllegalArgumentException("Borrower not found.");
                    }

        if (equipment == null) {
            throw new IllegalArgumentException("Equipment not found.");
        }

        // Get the maximum borrowing limit allowed for the borrower's category.
        int borrowerLimit = loanPolicy.borrowingLimit(borrower.getBorrowerType());

        // Check whether the new loan would exceed the borrower's permitted borrowing limit.
        // The existing outstanding quantity is added to the requested loan quantity.
        if ((borrower.getBorrowerOutstanding() + loanQuantity) > borrowerLimit) {
            throw new IllegalArgumentException(
                    "Borrowing limit exceeded. Maximum allowed: "
                            + borrowerLimit + " for Borrower: " + borrower.getBorrowerName());
        }

        // Ensure the requested quantity is positive and does not exceed the available equipment stock.
        if ((loanQuantity <= 0) || loanQuantity > equipment.getAvailable()) {
            throw new IllegalArgumentException(
                    "Quantity must be positive and no greater than available stock. The current available stock for "
                            + equipment.getName() + " is: " + equipment.getAvailable());
        }

        // Proceed with creating the loan and updating the related database records.
        // The addLoan method handles the database transaction, including equipment quantities,
        // the borrower's outstanding balance and the new loan record.
        addLoan(borrowerId, equipmentId, loanQuantity);
    }

    private void addLoan(int borrowerId, int equipmentId, int loanQuantity) {

        // Prevent invalid loan quantities from being processed.
        if (loanQuantity <= 0) {
            System.out.println("Loan quantity must be greater than zero.");
            return;
        }

        try (Connection connection = ConnectionConfig.getConnection()) {

            // Disable auto-commit so all database operations can be treated as one transaction.
            // Changes will only be saved permanently when the transaction is committed.
            connection.setAutoCommit(false);

            try {

                // Reduce the available equipment quantity and increase the borrowed quantity.
                // The availability condition prevents borrowers from taking more than what is in stock.
                String updateEquipmentQuery = """
                        UPDATE equipment
                        SET available_quantity = available_quantity - ?,
                            borrowed_quantity = borrowed_quantity + ?
                        WHERE equipment_id = ?
                        AND available_quantity >= ?
                        """;

                // Add the newly borrowed quantity to the borrower's existing outstanding balance.
                String updateOutstandingQuery = """
                        UPDATE borrower
                        SET total_outstanding = total_outstanding + ?
                        WHERE borrower_id = ?
                        """;

                // Create a loan record to keep track of the equipment borrowed and its current status.
                String loanInsertQuery = """
                        INSERT INTO loan (borrower_id, equipment_id, loan_quantity, is_open)
                        VALUES (?, ?, ?, ?)
                        """;

                // Prepare the SQL statements for execution within the same transaction.
                try (PreparedStatement equipmentStatement = connection.prepareStatement(updateEquipmentQuery);
                    PreparedStatement borrowerStatement = connection.prepareStatement(updateOutstandingQuery);
                    PreparedStatement loanStatement = connection.prepareStatement(loanInsertQuery)) {

                    // Update equipment quantities and check whether the requested quantity is available.
                    equipmentStatement.setInt(1, loanQuantity);
                    equipmentStatement.setInt(2, loanQuantity);
                    equipmentStatement.setInt(3, equipmentId);
                    equipmentStatement.setInt(4, loanQuantity);

                    int equipmentUpdated = equipmentStatement.executeUpdate();

                    // Stop the transaction if the equipment does not exist or there is insufficient stock.
                    if (equipmentUpdated == 0) {
                        throw new SQLException("Equipment not found or insufficient available quantity.");
                    }

                    // Update the borrower's outstanding balance with the newly borrowed quantity.
                    borrowerStatement.setInt(1, loanQuantity);
                    borrowerStatement.setInt(2, borrowerId);

                    int borrowerUpdated = borrowerStatement.executeUpdate();

                    // Stop the transaction if the specified borrower does not exist.
                    if (borrowerUpdated == 0) {
                        throw new SQLException("Borrower not found.");
                    }

                    // Insert the loan details and mark the loan as open since the equipment has not been returned.
                    loanStatement.setInt(1, borrowerId);
                    loanStatement.setInt(2, equipmentId);
                    loanStatement.setInt(3, loanQuantity);
                    loanStatement.setBoolean(4, true);

                    loanStatement.executeUpdate();

                    // Save all three database changes once every operation has completed successfully.
                    connection.commit();

                    System.out.println("Loan successfully created.");

                }

            } catch (SQLException e) {

                // Undo all changes made during the transaction if any operation fails.
                connection.rollback();

                // Pass the exception to the outer catch block for error handling.
                throw e;
            }

        } catch (SQLException e) {
            System.out.println("An Error Occurred: " + e.getMessage());
        }
    }

    // yeah, this bro here, he well, finds a loan based on the specified identifier, and then bro
    // checks if the quantity to be returned is valid, and if so, he updates the equipment's available quantity,
    // the loan's outstanding quantity, and the borrower's total outstanding quantity.
    //  If any of the checks fail, he throws an IllegalArgumentException with an appropriate message.

    public void returnUnits(int loanId, int quantity) {
        Loan loan = find(loanId);
        if (quantity <= 0 || quantity > loan.outstandingQuantity) {
            throw new IllegalArgumentException(
                    "Quantity must be positive and no greater than the loan's outstanding quantity.");
        }

        loan.equipment.returnUnits(quantity); // can we say this is method overlaoding? 
        // I think so, but I don't know if this is the right term for it, n*gga! lol!
        loan.outstandingQuantity -= quantity;
        loan.borrowers.setBorrowerOutstanding(loan.borrowers.getBorrowerOutstanding() - quantity);
    }

    // well, this method here, it just returns a copy of the list of all loans that have been registered.
    // public List<Loan> listAllLoans() {
    //     return List.copyOf(loans);
    // }

    // this is the function that finds the loan based on the identifier.
    // remember the `returnUnits` method above? yeah, this is the one that is called in that method 
    // to find the loan based on the identifier. Interesting, innit? lol!

        // this is the core method responsible for finding the borrower and retutning the borrower details
    public Loan find(int loanId) {
        try (Connection connection = ConnectionConfig.getConnection()){
            String searchLoan = """
                                        SELECT
                                            l.loan_id,
                                            l.loan_quantity,
                                            l.is_open,
                                            b.borrower_id,
                                            b.borrower_name,
                                            b.borrower_type,
                                            b.total_outstanding,
                                            e.equipment_id,
                                            e.equipment_name,
                                            e.category,
                                            e.total_quantity,
                                            e.available_quantity,
                                            e.borrowed_quantity
                                        FROM loan l
                                        JOIN borrower b ON l.borrower_id = b.borrower_id
                                        JOIN equipment e ON l.equipment_id = e.equipment_id
                                        WHERE l.loan_id = ?;
                                    """;

            PreparedStatement statement = connection.prepareStatement(searchLoan);

            statement.setInt(1, loanId); // pass the loanId to the query's placeholder.

            try (ResultSet result = statement.executeQuery()){

                if (result.next()){

                    return new Loan(
                            result.getInt("loan_id"),
                            result.getInt("borrower_id"),
                            result.getInt("equipment_id"),
                            result.getInt("loan_quantity"),
                            result.getBoolean("is_open"));
                    
                }
            } return null;


        } catch (SQLException e){e.printStackTrace();}
        return null;

    }

    // private Loan findLoan(int id) {
    //     for (Loan loan : loans) {
    //         if (loan.loanId == id) return loan;
    //     }
    //     throw new IllegalArgumentException("No loan with ID " + id + ".");
    // }
}
