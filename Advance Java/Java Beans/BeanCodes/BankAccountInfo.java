import java.beans.VetoableChangeSupport;
import java.beans.PropertyVetoException;
import java.beans.VetoableChangeListener;
public class BankAccountInfo {
    private int balance;

    private final VetoableChangeSupport vcs=new VetoableChangeSupport(this);

    public int getBalance()
    {
        return balance;
    }

    public void setBalance(int newBalance) throws PropertyVetoException
    {
      int oldBalance=balance;

      vcs.fireVetoableChange("balance",oldBalance,newBalance);

      //Assign only if listeners approve
      balance=newBalance;
    }

    public void addVetoableChangeListener(VetoableChangeListener listener)
    {
        vcs.addVetoableChangeListener(listener);
    }
    public void removeVetoableChangeListener(VetoableChangeListener listener)
    {
        vcs.removeVetoableChangeListener(listener);
    }
}
