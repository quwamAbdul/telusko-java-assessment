package assessment;

import java.util.ArrayList;
import java.util.List;

public class Borrower {
    private final List<Borrower> borrowers = new ArrayList<>();


    // here, we have a private fileds for the Borrower class, 
    // including borrowerName, borrowerType, totalOutstanding, and nextId, encapsulation type shii.
    private String borrowerName;
    private BorrowerTypes borrowerType;
    private int totalOutstanding;
    private int nextId = 1;

    // Yeah, the constructor, i believe we all know what this means, right?
    // You got it! to parametrize the Borrower class, and initialize the fields with the provided values.
    public Borrower(int id, String borrowerName, BorrowerTypes borrowerType) {
        this.nextId = id;
        this.borrowerName = borrowerName;
        this.borrowerType = borrowerType;
    }

    public Borrower (){}

    public List<Borrower> addBorrower(String borrowerName, BorrowerTypes borrowerType) {
        
        Borrower newBorrower = new Borrower(nextId++, borrowerName, borrowerType);
        borrowers.add(newBorrower);
        return borrowers;
    }

    public Borrower find(int id) {
        for (Borrower borrower : borrowers) {
            if (borrower.getBorrowerId() == id) return borrower;
        }
        throw new IllegalArgumentException("No borrower with ID " + id + ".");
    }

    // a method to list all borrowers, this will return a copy of the list of borrowers,
    // so that the original list cannot be modified outside of this class.
    public List<Borrower> allBorrowers() { return List.copyOf(borrowers); }


    // now, we expose the private fields  using the getter method, sharp!
    public int getBorrowerId() { return nextId; }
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
