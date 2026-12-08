package assessment;


public class Borrower {

    // here, we have a private fileds for the Borrower class, 
    // including borrowerName, borrowerType, totalOutstanding, and nextId, encapsulation type shii.
    private String borrowerName;
    private BorrowerTypes borrowerType;
    private int totalOutstanding;
    private int nextId = 1;

    // Yeah, the constructor, i believe we all know what this means, right?
    // You got it! to parametrize the Borrower class, and initialize the fields with the provided values.
    public Borrower(int id, String borrowerName, BorrowerTypes borrowerType, int totalOutstanding) {
        this.nextId = id;
        this.borrowerName = borrowerName;
        this.borrowerType = borrowerType;
        this.totalOutstanding = totalOutstanding;
    }
    

    // now, we expose the private fields  using the getter method, sharp!
    public int getBorrowerId() { return nextId; }
    public String getBorrowerName() { return borrowerName; }
    public BorrowerTypes getBorrowerType() { return borrowerType; }
    public int getTotalOutstanding() { return totalOutstanding; }

    public void setTotalOutstanding(int totalOutstanding) {
        if (totalOutstanding < 0) {
            throw new IllegalArgumentException("Total outstanding cannot be negative.");
        }
        this.totalOutstanding = totalOutstanding;
    }
}
