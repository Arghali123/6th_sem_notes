import java.awt.*;
import java.beans.*;
import javax.swing.*;
public class StudentCustomizer extends JPanel implements  Customizer{
    private  StudentBean bean;

    private final JTextField nameField=new JTextField(15);
    private  final JTextField ageField=new JTextField(5);

    private final JComboBox<String> courceBox=new JComboBox<>(new String[]{"Java","Python","React"});

    private final PropertyChangeSupport changes=new PropertyChangeSupport(this);

    public StudentCustomizer()
    {
        setLayout(new GridLayout(4,2,5,5));

        add(new JLabel("Name: "));
        add(nameField);

        add(new JLabel("Age: "));
        add(ageField);

        add(new JLabel("Cource: "));
        add(courceBox);

        JButton applyButton=new JButton("Apply");
        add(new JLabel());
        add(applyButton);

        applyButton.addActionListener(e->applyChanges());
    }

    @Override
    public void setObject(Object object)
    {
      if(!(object instanceof StudentBean))
      {
        throw new IllegalArgumentException("Exception Student Bean");
      }

      bean=(StudentBean)object;

      nameField.setText(bean.getName());
      ageField.setText(String.valueOf(bean.getAge()));
      courceBox.setSelectedItem(bean.getCourse());
    }

    private void applyChanges()
    {
        if(bean  == null)
        {
            return ;
        }

        try{
            String oldName=bean.getName();
            int oldAge=bean.getAge();
            String oldCource=bean.getCourse();


            String newName=nameField.getText().trim();
            int newAge=Integer.parseInt(ageField.getText().trim());
            String newCource=(String)courceBox.getSelectedItem();

            if(newName.isEmpty() || newAge < 0)
            {
                JOptionPane.showMessageDialog(this, "Enter valid name and age");
                return ;
            }

            bean.setName(newName);
            bean.setAge(newAge);
            bean.setCourse(newCource);

            changes.firePropertyChange("student", null, bean);

            JOptionPane.showMessageDialog(this,"Student updated!");
        }catch(NumberFormatException e)
        {
            JOptionPane.showMessageDialog(this, "Age must be number");
        }
    }

    @Override
    public void addPropertyChangeListener(PropertyChangeListener listener)
    {
        changes.addPropertyChangeListener(listener);
    }

    @Override
    public  void removePropertyChangeListener(PropertyChangeListener listener)
    {
        changes.removePropertyChangeListener(listener);
    }
}
