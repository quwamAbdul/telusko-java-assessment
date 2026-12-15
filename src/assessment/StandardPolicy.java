package assessment;

// Note: Interface is basically a blueprint which is implemented to provide a structured
// implementation. Interface provides polymorphism in the sense that, the template/methods
// specified in the parent interface can be overridden in the child class

// Although abstract class also supports polymorphism, but the main difference is that extend is to class, while 
// implement is to interface. More importantly, an interface supports multiple implementations, 
// but class doesnt support multiple inheritance, capeeesh?

// here, we implement the Loan policy interface
public final class StandardPolicy implements LoanPolicy{
    @Override
    public int borrowingLimit(BorrowerTypes borrower){

        if (borrower == BorrowerTypes.STUDENT) {
             return 3;
        }
        
        return 5; 
            
    };
}
