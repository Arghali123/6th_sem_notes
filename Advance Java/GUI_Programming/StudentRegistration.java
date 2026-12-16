
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class StudentRegistration extends JFrame {

    JTextField nameField;
    JRadioButton male, female;
    JComboBox<String> courseBox;
    JButton submitButton, resetButton;

    public StudentRegistration() {

        setTitle("Student Registration");
        setSize(450, 350);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Main layout
        setLayout(new BorderLayout(10, 10));

        JLabel title = new JLabel(
            "Student Registration Form",
            JLabel.CENTER
        );

        title.setFont(new Font("Arial", Font.BOLD, 20));
        add(title, BorderLayout.NORTH);

        // Form panel using GridLayout
        JPanel formPanel = new JPanel(
            new GridLayout(4, 2, 10, 10)
        );

        formPanel.setBorder(
            BorderFactory.createEmptyBorder(20, 30, 20, 30)
        );

        nameField = new JTextField();

        male = new JRadioButton("Male");
        female = new JRadioButton("Female");

        ButtonGroup genderGroup = new ButtonGroup();
        genderGroup.add(male);
        genderGroup.add(female);

        JPanel genderPanel = new JPanel(new FlowLayout());
        genderPanel.add(male);
        genderPanel.add(female);

        courseBox = new JComboBox<>(
            new String[]{
                "Java",
                "Python",
                "Web Development",
                "Database"
            }
        );

        formPanel.add(new JLabel("Student Name:"));
        formPanel.add(nameField);

        formPanel.add(new JLabel("Gender:"));
        formPanel.add(genderPanel);

        formPanel.add(new JLabel("Course:"));
        formPanel.add(courseBox);

        submitButton = new JButton("Submit");
        resetButton = new JButton("Reset");

        formPanel.add(submitButton);
        formPanel.add(resetButton);

        add(formPanel, BorderLayout.CENTER);

        // Event handling
        submitButton.addActionListener(e -> {

            String name = nameField.getText();
            String gender = male.isSelected()
                ? "Male"
                : female.isSelected()
                    ? "Female"
                    : "Not selected";

            String course =
                (String) courseBox.getSelectedItem();

            if (name.trim().isEmpty()) {
                JOptionPane.showMessageDialog(
                    this,
                    "Please enter student name!"
                );
                return;
            }

            JOptionPane.showMessageDialog(
                this,
                "Registration Successful!\n" +
                "Name: " + name + "\n" +
                "Gender: " + gender + "\n" +
                "Course: " + course
            );
        });

        resetButton.addActionListener(e -> {
            nameField.setText("");
            genderGroup.clearSelection();
            courseBox.setSelectedIndex(0);
        });

        setVisible(true);
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(
            () -> new StudentRegistration()
        );
    }
}
