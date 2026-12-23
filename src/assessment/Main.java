package assessment;

import java.util.List;
import java.util.Locale;
import java.util.Scanner;

public final class Main {
    private final Scanner input;
    private final Inventory inventory;
    private final Borrower borrower;
    private final Loan loan;
    // private final LoanPolicy loanPolicy;
    private final InventorySummary inventorySummary;
    private final CategorySummary categorySummary;


    private Main(Scanner input, Inventory inventory, Borrower borrower, Loan loan, 
                   InventorySummary inventorySummary, 
                    CategorySummary categorySummary) {
        
        this.input = input;
        this.inventory = inventory;
        this.borrower = borrower;
        this.loan = loan;
        // this.loanPolicy = loanPolicy;
        this.inventorySummary = inventorySummary;
        this.categorySummary = categorySummary;
    }

    public static void main(String[] args) {

        // ConnectionConfig connectionConfig = new ConnectionConfig();
        Inventory inventory = new Inventory();


        // Add Borrowers
        Borrower borrower = new Borrower();

        // Here, we initialize the standard policy which implements the loan policy for borrower types
        LoanPolicy loanPolicy = new StandardPolicy();

        // remember we had two constructors in the Loan class, one that takes in the inventory and
        //  borrowerManager as parameters, and another that takes in the loanId, borrower, equipment, 
        // and quantity as parameters. Here, we are using the first constructor to create a new Loan object, 
        // and passing in the inventory and borrowerManager as parameters. Cool, right?
        // Loan loan = new Loan(inventory, borrower, loanPolicy);

        InventorySummary inventorySummary = new InventorySummary(inventory);

        CategorySummary categorySummary = new CategorySummary(inventory);
        Loan loan = new Loan(inventory, borrower, loanPolicy);

        try (Scanner scanner = new Scanner(System.in)) {
            new Main(scanner, inventory, borrower, loan, inventorySummary, 
                            categorySummary).run();
        }
    }

    private void run() {

        System.out.println("Equipment Lending Desk — in-memory Java CLI");
        while (true) {
            System.out.println("\n 1 Equipment List | 2 Add Equipment | 3 Search | 4 Get Loan | 5 Return | 6 Summary | 7 Loans | 8 Find Borrowers | 9 Category Summary | 10 Add Borrower |11 List Borrowers | 12 Find Loan | 0 Exit");
            try {
                int choice = readInt("Choose: ");
                switch (choice) {
                    case 0: 
                        System.out.println("Goodbye. Session data is discarded."); return;
                    case 1: 
                        listEquipments(inventory.allEquipments()); break;
                    
                    case 2: 
                        inventory.add(readLine("Name: "), Category.valueOf(readLine("Category (COMPUTER/AUDIO/TOOL): ")), readInt("Total units: ")); break;
                    
                    case 3: 
                        findEquipment(readInt("Equipment ID : ")); break;

                    // this is the case where we register a loan, and it takes in the borrower ID, 
                    // equipment ID, and quantity as parameters.
                    case 4:
                        loan.registerLoan(readInt("Borrower ID: "), readInt("Equipment ID: "), readInt("Quantity: "));
                        break;

                    case 5:
                        loan.returnUnits(readInt("Loan ID: "), readInt("Quantity: "));
                        // System.out.println("Returned successfully.");
                        break;

                    case 6:
                        long[] counts = inventorySummary.summary();
                        // long[] counts = inventory.totals();
                        System.out.printf("Total: %d | Available: %d | Borrowed: %d%n", counts[0], counts[1], counts[2]);
                        break;

                    case 7:
                        printLoans(loan.allLoans());
                        break;

                    case 8:
                        // search for a borrower, provided the borrower ID.
                        findBorrower(readInt("Enter the borrower ID: "))
;
                        // System.out.println("Borrower Details: " + br);
                        break;

                    case 9:
                        categorySummary.summary();
                        break;

                    case 10:
                        addBorrower();

                    case 11:
                        listBorrowers(borrower.allBorrowers());

                    case 12:
                        findLoan(readInt("Enter A Loan ID: "));
                    default: System.out.println("Choose an option from 0 to 8.");
                }
            } catch (EndOfInputException exception) {
                System.out.println("\nInput ended. Goodbye.");
                return;
            } catch (IllegalArgumentException exception) {
                System.out.println("Error: " + exception.getMessage());
            }
        }
    }

    private String readLine(String prompt) {
        System.out.print(prompt);
        if (!input.hasNextLine()) throw new EndOfInputException();
        return input.nextLine();
    }

    private int readInt(String prompt) {
        try {
            return Integer.parseInt(readLine(prompt).trim());
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Enter a whole number within Java's int range.");
        }
    }

    // this is the method that handles the addition of new borrowers into the db
    private void addBorrower(){
        // use a try and except block here to return a custom exception
        // if an illegal argument is passed for the borrower type when adding a borrower
        try{
            BorrowerTypes type = BorrowerTypes.valueOf(readLine("Borrower's Type: ").toUpperCase());
            borrower.addBorrower(readLine("Borrower's Name: "), type, readInt("Enter Borrower Outstanding: "));
       
        } catch (IllegalArgumentException e){
            System.out.println("Invalid borrower type. Please enter STUDENT or STAFF.");
        }
    }

    // this too , it prints all the borrowers that have been registered in the system,
    // and it does this by taking in a list of borrowers as a parameter.

    // this is for printing a single borrower
    // private void printBorrowers(Borrower borrower) {
    //     if (borrower == null) { 
    //             System.out.println("No borrowers found.");  return; 
    //         }

    //     System.out.println("\nBORROWER DETAILS");
    //     System.out.println("----------------------------------------------------------------");
    //     System.out.printf("%-8s %-25s %-15s %-18s%n",
    //         "ID", "NAME", "TYPE", "OUTSTANDING");
    //     System.out.println("----------------------------------------------------------------");

    //     System.out.printf("%-8d %-25s %-15s %-18d%n",
    //         borrower.getBorrowerId(),
    //         borrower.getBorrowerName(),
    //         borrower.getBorrowerType(),
    //         borrower.getBorrowerOutstanding());
    //     System.out.println("----------------------------------------------------------------");
    // }

    private void findBorrower(int borrowerId){
        Borrower foundBorrower = borrower.find(borrowerId);
        if (foundBorrower != null) {
            System.out.println("Borrower ID: " + foundBorrower.getBorrowerId());
            System.out.println("Borrower Name: " + foundBorrower.getBorrowerName());
            System.out.println("Borrower Type: " + foundBorrower.getBorrowerType());
            System.out.println("Total Outstanding: " + foundBorrower.getBorrowerOutstanding());
        } else {
            System.out.println("Borrower with the ID : " + borrowerId + " not found.");
        }
    }

        // this helps format the listing of all borrowers in a tabular format.
    private void listBorrowers(List<Borrower> borrowers) {
        if (borrowers == null || borrowers.isEmpty()) {
            System.out.println("No borrowers found.");
            return;
        }

        System.out.println("\nBORROWER DETAILS");
        System.out.println("----------------------------------------------------------------");
        System.out.printf("%-8s %-25s %-15s %-18s%n",
            "ID", "NAME", "TYPE", "OUTSTANDING");
        System.out.println("----------------------------------------------------------------");

        for (Borrower borrower : borrowers) {
            System.out.printf("%-8d %-25s %-15s %-18d%n",
                borrower.getBorrowerId(),
                borrower.getBorrowerName(),
                borrower.getBorrowerType(),
                borrower.getBorrowerOutstanding());
        }

        System.out.println("----------------------------------------------------------------");
    }
 
 
    private void findLoan(int loanId) {

        Loan foundLoan = loan.find(loanId);

        if (foundLoan == null) {
            System.out.println("Loan with ID " + loanId + " not found.");
            return;
        }

        Borrower borrow = borrower.find(foundLoan.getBorrowerId());
        Equipment equipment = inventory.find(foundLoan.getEquipmentId());

        System.out.println("\nLOAN DETAILS");
        System.out.println("----------------------------------------");

        System.out.println("Loan ID: " + foundLoan.getLoanId());
        System.out.println("Borrower Name: " + borrow.getBorrowerName());
        System.out.println("Equipment: " + equipment.getName());
        System.out.println("Quantity: " + foundLoan.getOutstandingQuantity());

        System.out.println("----------------------------------------");
    }

    private void printLoans(List<Loan> loans) {

        if (loans == null || loans.isEmpty()) {
            System.out.println("No loans found.");
            return;
        }

        System.out.println("\nLOAN DETAILS");
        System.out.println("--------------------------------------------------------------------------");

        System.out.printf("%-8s %-22s %-22s %-10s %-12s%n",
                "LOAN ID", "BORROWER", "EQUIPMENT", "QUANTITY", "STATUS");

        System.out.println("--------------------------------------------------------------------------");

        for (Loan loan : loans) {

            // Retrieve the borrower and equipment associated with each loan.
            Borrower borrow = borrower.find(loan.getBorrowerId());
            Equipment equipment = inventory.find(loan.getEquipmentId());

            System.out.printf("%-8d %-22s %-22s %-10d %-12s%n",
                    loan.getLoanId(),
                    borrow.getBorrowerName(),
                    equipment.getName(),
                    loan.getOutstandingQuantity(),
                    loan.getLoanStatus() ? "Open" : "Closed");
        }

        System.out.println("--------------------------------------------------------------------------");
    }

    // this method is responsible for fetching/finding equipment
    // provided the equipment ID and returing the details or an exception if the 
    // ID is not found.
    private void findEquipment(int equipmentId){
        Equipment foundEquipment = inventory.find(equipmentId);
        if (foundEquipment != null) {
            System.out.println("Equipment ID: " + foundEquipment.getId());
            System.out.println("Equipment Name: " + foundEquipment.getName());
            System.out.println("Equipment Category: " + foundEquipment.getCategory());
            System.out.println("Total: " + foundEquipment.getTotal());
            System.out.println("Available: " + foundEquipment.getAvailable());
            System.out.println("Borrowed: " + foundEquipment.getBorrowed());
        } else {
            System.out.println("Equipment with the ID : " + equipmentId + " not found.");
        }
    }

    
    //  this helps format the listing of all equipments on the database in a tabular format.
    private void listEquipments(List<Equipment> equipments) {

        if (equipments == null || equipments.isEmpty()) {
            System.out.println("No equipment found.");
            return;
        }

        System.out.println("\nEQUIPMENT DETAILS");
        System.out.println("--------------------------------------------------------------------------");

        System.out.printf("%-8s %-25s %-15s %-10s %-12s %-10s%n",
            "ID", "NAME", "CATEGORY", "TOTAL", "AVAILABLE", "BORROWED");

        System.out.println("--------------------------------------------------------------------------");

        for (Equipment equipment : equipments) {
            System.out.printf("%-8d %-25s %-15s %-10d %-12d %-10d%n",
                equipment.getId(),
                equipment.getName(),
                equipment.getCategory(),
                equipment.getTotal(),
                equipment.getAvailable(),
                equipment.getBorrowed());
        }

        System.out.println("--------------------------------------------------------------------------");
    }

    // Alrighty!!! this method here, it prints all the loans that have been registered in the system.
    // DOnt mind my bulky code.. Na beginner i be, lol!
    // private void printAllLoans(List<Loan> loans) {
    //     if (loans.isEmpty()) { System.out.println("No loans found."); return; }
    //     System.out.printf("%-5s %-11s %-24s %-5s %-24s %-9s %-12s %-5s %-12s%n",
    //             "ID", "Borrower ID", "Borrower", "Type", "Equipment", "Equipment ID",
    //             "Original", "Outstanding", "Status");
    //     for (Loan loan : loans) {
    //         System.out.printf("%-5d %-11d %-24s %-5s %-24s %-12d %-9d %-15d %-15s%n",
    //                 loan.getLoanId(),
    //                 loan.getBorrower().getBorrowerId(),
    //                 loan.getBorrower().getBorrowerName(),
    //                 loan.getBorrower().getBorrowerType(),
    //                 loan.getEquipment().getName(),
    //                 loan.getEquipment().getId(),
    //                 loan.getOriginalQuantity(),
    //                 loan.getOutstandingQuantity(),
    //                 loan.isOpen() ? "OPEN" : "CLOSED");
    //     }
    // }


    private static final class EndOfInputException extends RuntimeException { }
}
