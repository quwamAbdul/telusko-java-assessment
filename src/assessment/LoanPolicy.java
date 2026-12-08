package assessment;

// i can also use a functional interface here, and practicalise lambda expressions,
// but mehn, i dont want to complicate things for myself, braaaahhhhh!
interface LoanPolicy {
    
    public int borrowingLimit(BorrowerTypes borrower);
}

class StandardPolicy implements LoanPolicy{
    @Override
    public int borrowingLimit(BorrowerTypes borrower){

        if (borrower == BorrowerTypes.STUDENT) { return 3;} else { return 5; } 
            
        };
}