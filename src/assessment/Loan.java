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
    private final List<Loan> loans; // List to store all the loans
    private final Inventory inventory; // Reference to the Inventory class to access equipment
    private final Borrower borrowerManager; 
    private final int loanId; // Unique identifier for each loan
    private final Borrower borrower; // Reference to the Borrower class to access borrower details
    private final Equipment equipment; // Reference to the Equipment class to access equipment details
    private final int originalQuantity; // The original quantity of equipment borrowed
    private int outstandingQuantity; // The remaining quantity of equipment that has not been returned

    // Constructor for the Loan class that initializes the loans list, inventory, and borrowerManager
    // this will be initialized in the main class and passed to the Loan class (inventory, borrowerManager)
    public Loan(Inventory inventory, Borrower borrowerManager, LoanPolicy loanPolicy) {
        this.loans = new ArrayList<>();
        this.inventory = inventory;
        this.borrowerManager = borrowerManager;
        this.loanPolicy = loanPolicy;
        this.loanId = 0;
        this.borrower = null;
        this.equipment = null;
        this.originalQuantity = 0;
    }

    // this constructor is used to create a new loan with the specified loanId, borrower, equipment, and quantity 
    // in the addLoan method, we will create a new loan using this constructor and add it to the loans list
    private Loan(int loanId, Borrower borrower, Equipment equipment, int quantity) {
        this.loans = List.of();
        this.inventory = null;
        this.borrowerManager = null;
        this.loanPolicy = null;
        this.loanId = loanId;
        this.borrower = borrower;
        this.equipment = equipment;
        this.originalQuantity = quantity;
        this.outstandingQuantity = quantity;
    }

    // initialize a variable to keep track of the next loan ID incremented for each new loan created
    private int nextLoanId = 1;
   
    // initialize the method, you know, encapulation type shii.
    public int getLoanId() { return loanId; }
    public Borrower getBorrower() { return borrower; }
    public Equipment getEquipment() { return equipment; }
    public int getOriginalQuantity() { return originalQuantity; }
    public int getOutstandingQuantity() { return outstandingQuantity; }

    // and yeah, this is interesting. An addition to indicate if the loan is still open or all outstanding units
    // have been returned. just check if the outstanding quantity is greater than 0, if so, return true, else false.
    // the implemtatin was done with ternary operator, cool, innit?
    public boolean isOpen() { return outstandingQuantity > 0; }

    // woooooooah! this is the method that registers a new loan. 
    // It takes in the borrower ID, equipment ID, and the quantity of items to be borrowed.
    // It first finds the borrower and equipment using their respective managers. Then it checks if the
    // borrower is allowed to borrow the specified quantity based on their type (student or staff) 
    // and the equipment's availability. If all checks pass, it creates a new Loan object, 
    // updates the equipment's available quantity, adds the loan to the list of loans, and increments
    // the borrower's total outstanding quantity.
    // If any of the checks fail, it throws an IllegalArgumentException with an appropriate message
    // public void registerLoan(int borrowerId, int equipmentId, int loanQuantity) {
    public void registerLoan(int borrowerId, int equipmentId, int loanQuantity) {

        Borrower borrower = borrowerManager.find(borrowerId);
        Equipment equipment = inventory.find(equipmentId);
        int borrowerLimit = loanPolicy.borrowingLimit(borrower.getBorrowerType());

        // try(Connection connection = ConnectionConfig.getConnection()){
        // }
        
        if ((borrower.getBorrowerOutstanding() + loanQuantity) > borrowerLimit) {
                throw new IllegalArgumentException("Borrowing limit exceeded. Maximum allowed: " 
                        + borrowerLimit);
        }

        // Check equipment availability
        if ((loanQuantity <= 0) || loanQuantity > equipment.getAvailable()) {
            throw new IllegalArgumentException(
                    "Quantity must be positive and no greater than available stock. The current available stock for "
                            + equipment.getName() + " is: " + equipment.getAvailable());
        }

        // Loan loan = new Loan(nextLoanId, borrower, equipment, loanQuantity);
        equipment.borrow(loanQuantity);

        addLoan(borrowerId, equipmentId, loanQuantity, isOpen());
        // loans.add(loan);
        borrower.setBorrowerOutstanding(borrower.getBorrowerOutstanding() + loanQuantity);
        // nextLoanId++;
    }


    private void addLoan(int borrowerId, int equipmentId, int loanQuantity, Boolean loanStatus){

        try(Connection connection = ConnectionConfig.getConnection()){

            String loanInsertQuery = """
                                INSERT INTO loan (borrower_id, equipment_id, loan_quantity)   
                                VALUES(?, ?, ?, ?, ?, ?)
                            """;
            PreparedStatement statement = connection.prepareStatement(loanInsertQuery);

            statement.setInt(1, borrowerId);
            statement.setInt(2, equipmentId);
            statement.setInt(3, loanQuantity);
            statement.setBoolean(4, loanStatus);
  
            statement.executeQuery();
        } catch (SQLException e){System.out.println("An Error Occured: " + e);}
    }

    // yeah, this bro here, he well, finds a loan based on the specified identifier, and then bro
    // checks if the quantity to be returned is valid, and if so, he updates the equipment's available quantity,
    // the loan's outstanding quantity, and the borrower's total outstanding quantity.
    //  If any of the checks fail, he throws an IllegalArgumentException with an appropriate message.

    public void returnUnits(int loanId, int quantity) {
        Loan loan = findLoan(loanId);
        if (quantity <= 0 || quantity > loan.outstandingQuantity) {
            throw new IllegalArgumentException(
                    "Quantity must be positive and no greater than the loan's outstanding quantity.");
        }

        loan.equipment.returnUnits(quantity); // can we say this is method overlaoding? 
        // I think so, but I don't know if this is the right term for it, n*gga! lol!
        loan.outstandingQuantity -= quantity;
        loan.borrower.setBorrowerOutstanding(loan.borrower.getBorrowerOutstanding() - quantity);
    }

    // well, this method here, it just returns a copy of the list of all loans that have been registered.
    public List<Loan> listAllLoans() {
        return List.copyOf(loans);
    }

    // this is the function that finds the loan based on the identifier.
    // remember the `returnUnits` method above? yeah, this is the one that is called in that method 
    // to find the loan based on the identifier. Interesting, innit? lol!
    private Loan findLoan(int id) {
        for (Loan loan : loans) {
            if (loan.loanId == id) return loan;
        }
        throw new IllegalArgumentException("No loan with ID " + id + ".");
    }
}
