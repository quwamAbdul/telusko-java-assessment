// package assessment;

// import java.util.ArrayList;
// import java.util.List;

// // I know you'll be thinking why do we need a Borrower Manager class, 
// // well, this class is responsible for managing the borrowers in the system. 
// // You know, to break things down type shii.
// public final class BorrowerManager {

//     // yeah...... encapsulation!!!
//     private final List<Borrower> borrowers = new ArrayList<>();
//     private int nextId = 1;

//     // public BorrowerManager(){

//     // }

//     // a method to add borrower, yeah considering we have a Borrower class, 
//     // we can use that to create a new borrower and add it to the list of borrowers.
//     // the method will take in the borrower name, borrower type, and total outstanding as parameters

//     // Division of labour type shii, lol.
//     public BorrowerManager addBorrower(String borrowerName, BorrowerTypes borrowerType) {
        
//         Borrower newBorrower = new Borrower(nextId++, borrowerName, borrowerType);
//         borrowers.add(newBorrower);
//         return this;
//     }

//     // a method to list all borrowers, this will return a copy of the list of borrowers,
//     // so that the original list cannot be modified outside of this class.
//     public List<Borrower> allBorrowers() { return List.copyOf(borrowers); }

//     // a method to find a borrower by id, this will return the borrower with the specified id,
//     // or throw an exception if no borrower with that id exists.
//     public Borrower find(int id) {
//         for (Borrower borrower : borrowers) {
//             if (borrower.getBorrowerId() == id) return borrower;
//         }
//         throw new IllegalArgumentException("No borrower with ID " + id + ".");
//     }

//     // a method to get the total outstanding for a borrower, this will return the total outstanding 
//     // for the borrower with the specified id,
//     // or throw an exception if no borrower with that id exists.
//     public int getTotalOutstanding(int id) {
//         Borrower borrower = find(id);
//         return borrower.getBorrowerOutstanding();
//     }

//     // a setter method to set the total outstanding for a borrower, this will set the total outstanding
//     // for the borrower with the specified id, or throw an exception if no borrower with that id exists.
//     public void setTotalOutstanding(int id, int totalOutstanding) {
//         Borrower borrower = find(id);
//         borrower.setBorrowerOutstanding(totalOutstanding);
//     }
// }
 
