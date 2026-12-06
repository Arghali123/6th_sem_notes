import java.util.ArrayList;
import java.util.List;
public class StudentBean {

    private double marks;

    private final List<MarksListener> listeners=new ArrayList<>();

    public StudentBean()
    {

    }

    public double getMarks()
    {
        return marks;
    }

    public void setMarks(double marks)
    {
        if(marks < 0 || marks > 100)
        {
            throw new IllegalArgumentException("Marks must be between 0 and 100");
        }

        double oldMarks=this.marks;

        if(oldMarks == marks)
        {
            return ;
        }

        this.marks=marks;

        MarksEvent event=new MarksEvent(this, oldMarks, marks);

        for(MarksListener listener: List.copyOf(listeners))
        {
            listener.MarksChanged(event);
        }
    }

    public synchronized void addMarksListener(MarksListener listener)
    {
        listeners.add(listener);
    }

    public synchronized void removeMarksListener(MarksListener listener)
    {
        listeners.remove(listener);
    }
}