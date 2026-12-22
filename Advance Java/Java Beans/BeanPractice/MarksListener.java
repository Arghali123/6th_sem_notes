package BeanPractice;
import java.util.EventListener;
public interface  MarksListener extends EventListener{
    void marksChanged(MarksEvent event);
}
