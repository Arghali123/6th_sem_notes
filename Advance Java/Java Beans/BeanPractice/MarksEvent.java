package BeanPractice;

import java.util.EventObject;

public class MarksEvent extends EventObject{

    private final double oldMarks;
    private final double newMarks;


    public MarksEvent(Object source,double oldMarks,double newMarks)
    {
      super(source);

      this.oldMarks=oldMarks;
      this.newMarks=newMarks;
    }

    public double getOldMarks()
    {
        return  oldMarks;
    }

    public double getNewMarks()
    {
        return newMarks;
    }
    
}
