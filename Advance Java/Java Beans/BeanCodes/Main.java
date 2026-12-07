import java.beans.PropertyVetoException;

public class Main {
    public static void main(String[] args) {

        BankAccountInfo account=new BankAccountInfo();
        account.addVetoableChangeListener(event->{
            int proposedBalance=(Integer)event.getNewValue();

            if(proposedBalance < 0)
            {
                throw new PropertyVetoException("Balance cannot be negative", event);
            }
        });

        try{
            account.setBalance(500);

            System.out.println(account.getBalance());

            account.setBalance(-100);//vetoed
        }catch(PropertyVetoException ex)
        {
            System.out.println("Change rejected: "+ex.getMessage());
        }
    }
}
