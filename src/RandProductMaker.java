import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.ArrayList;

public class RandProductMaker extends JFrame
{
    public static final String FILE_NAME = "RandProductData.dat";

    private int recordCount = 0;

    private JPanel mainPanel;
    private JPanel formPanel;
    private JPanel bottomPanel;

    private JLabel titleLabel;
    private JLabel fileLabel;
    private JTextField idField;
    private JTextField nameField;
    private JTextField descriptionField;
    private JTextField costField;
    private JTextField countField;
    private JLabel statusLabel;

    private JButton addButton;
    private JButton clearButton;
    private JButton quitButton;

    private Font titleFont = new Font("SansSerif", Font.BOLD, 30);
    private Font labelFont = new Font("SansSerif", Font.BOLD, 15);
    private Font fieldFont = new Font("SansSerif", Font.PLAIN, 15);

    public static void main(String[] args)
    {
        RandProductMaker frame = new RandProductMaker();
        frame.setTitle("Random Product Maker");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);
        frame.checkExistingFile();
    }

    public RandProductMaker()
    {
        mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JPanel topPanel = new JPanel(new GridLayout(2, 1));
        titleLabel = new JLabel("Random Product Maker", JLabel.CENTER);
        titleLabel.setFont(titleFont);
        titleLabel.setForeground(new Color(120, 60, 20));
        topPanel.add(titleLabel);

        fileLabel = new JLabel("Saving to " + FILE_NAME + "  (" + Product.RECORD_SIZE + " bytes per record)", JLabel.CENTER);
        fileLabel.setFont(fieldFont);
        topPanel.add(fileLabel);
        mainPanel.add(topPanel, BorderLayout.NORTH);

        createFormPanel();
        mainPanel.add(formPanel, BorderLayout.CENTER);

        createBottomPanel();
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainPanel);

        setSize(850, 480);
        setLocationRelativeTo(null);
    }

    private void createFormPanel()
    {
        formPanel = new JPanel(new GridLayout(5, 1, 8, 8));
        formPanel.setBorder(BorderFactory.createTitledBorder("Product"));

        idField = new JTextField();
        nameField = new JTextField();
        descriptionField = new JTextField();
        costField = new JTextField();
        countField = new JTextField("0");
        countField.setEditable(false);

        formPanel.add(makeRow("ID (max " + Product.ID_LENGTH + "):", idField));
        formPanel.add(makeRow("Name (max " + Product.NAME_LENGTH + "):", nameField));
        formPanel.add(makeRow("Description (max " + Product.DESCRIPTION_LENGTH + "):", descriptionField));
        formPanel.add(makeRow("Cost:", costField));
        formPanel.add(makeRow("Record count:", countField));
    }

    private JPanel makeRow(String labelText, JTextField field)
    {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        JLabel label = new JLabel(labelText);
        label.setFont(labelFont);
        label.setPreferredSize(new Dimension(200, 30));
        field.setFont(fieldFont);
        row.add(label, BorderLayout.WEST);
        row.add(field, BorderLayout.CENTER);
        return row;
    }

    private void createBottomPanel()
    {
        bottomPanel = new JPanel(new BorderLayout(5, 5));

        statusLabel = new JLabel("Fill in every field, then click Add.", JLabel.CENTER);
        statusLabel.setFont(labelFont);
        bottomPanel.add(statusLabel, BorderLayout.NORTH);

        JPanel buttonPanel = new JPanel(new GridLayout(1, 3, 20, 0));
        addButton = new JButton("Add");
        clearButton = new JButton("Clear");
        quitButton = new JButton("Quit");

        for (JButton button : new JButton[] {addButton, clearButton, quitButton})
        {
            button.setFont(labelFont);
            buttonPanel.add(button);
        }

        addButton.addActionListener(e -> addProduct());
        clearButton.addActionListener(e -> clearFields());
        quitButton.addActionListener(e -> confirmQuit());

        bottomPanel.add(buttonPanel, BorderLayout.CENTER);
    }

    private void checkExistingFile()
    {
        File dataFile = new File(FILE_NAME);
        long existing = dataFile.length() / Product.RECORD_SIZE;
        if (!dataFile.exists() || existing == 0)
        {
            return;
        }

        String[] choices = {"Start a New File", "Add to It"};
        int answer = JOptionPane.showOptionDialog(this,
                FILE_NAME + " already has " + existing + " products.\nDo you want to start a new empty file or add to it?",
                "Product File Found", JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE,
                null, choices, choices[0]);

        try (RandomAccessFile file = new RandomAccessFile(FILE_NAME, "rw"))
        {
            if (answer == 0)
            {
                file.setLength(0);
            }
            recordCount = (int) (file.length() / Product.RECORD_SIZE);
            countField.setText(String.valueOf(recordCount));
        }
        catch (IOException ex)
        {
            showError("Could not open " + FILE_NAME + ":\n" + ex.getMessage());
        }
    }

    private void addProduct()
    {
        String id = idField.getText().trim();
        String name = nameField.getText().trim();
        String description = descriptionField.getText().trim();
        String costText = costField.getText().trim();

        ArrayList<String> problems = new ArrayList<>();
        checkText(problems, "ID", id, Product.ID_LENGTH);
        checkText(problems, "Name", name, Product.NAME_LENGTH);
        checkText(problems, "Description", description, Product.DESCRIPTION_LENGTH);

        double cost = 0;
        if (costText.isEmpty())
        {
            problems.add("Cost is required.");
        }
        else
        {
            try
            {
                cost = Double.parseDouble(costText);
                if (cost < 0)
                {
                    problems.add("Cost cannot be negative.");
                }
            }
            catch (NumberFormatException ex)
            {
                problems.add("Cost must be a number, like 600.0");
            }
        }

        if (!problems.isEmpty())
        {
            showError(String.join("\n", problems));
            return;
        }

        Product product = new Product(id, name, description, cost);

        try (RandomAccessFile file = new RandomAccessFile(FILE_NAME, "rw"))
        {
            file.seek(file.length());
            product.writeRandomRecord(file);
            recordCount = (int) (file.length() / Product.RECORD_SIZE);
        }
        catch (IOException ex)
        {
            showError("Could not save the product:\n" + ex.getMessage());
            return;
        }

        countField.setText(String.valueOf(recordCount));
        statusLabel.setText("Saved record #" + recordCount + ": " + name);
        clearFields();
    }

    private void checkText(ArrayList<String> problems, String fieldName, String text, int maxLength)
    {
        if (text.isEmpty())
        {
            problems.add(fieldName + " is required.");
        }
        else if (text.length() > maxLength)
        {
            problems.add(fieldName + " can be at most " + maxLength + " characters (you typed " + text.length() + ").");
        }
    }

    private void clearFields()
    {
        idField.setText("");
        nameField.setText("");
        descriptionField.setText("");
        costField.setText("");
        idField.requestFocusInWindow();
    }

    private void confirmQuit()
    {
        int answer = JOptionPane.showConfirmDialog(this, "Are you sure you want to quit?",
                "Quit", JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION)
        {
            System.exit(0);
        }
    }

    private void showError(String message)
    {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
