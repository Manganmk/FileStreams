import javax.swing.*;
import java.awt.*;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.RandomAccessFile;

public class RandProductSearch extends JFrame
{
    private JPanel mainPanel;
    private JPanel topPanel;
    private JPanel bottomPanel;

    private JLabel titleLabel;
    private JTextField searchField;
    private JTextArea resultArea;
    private JLabel statusLabel;

    private JButton searchButton;
    private JButton showAllButton;
    private JButton quitButton;

    private Font titleFont = new Font("SansSerif", Font.BOLD, 30);
    private Font labelFont = new Font("SansSerif", Font.BOLD, 15);
    private Font resultFont = new Font("Monospaced", Font.PLAIN, 14);

    public static void main(String[] args)
    {
        RandProductSearch frame = new RandProductSearch();
        frame.setTitle("Random Product Search");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);
    }

    public RandProductSearch()
    {
        mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        createTopPanel();
        mainPanel.add(topPanel, BorderLayout.NORTH);

        resultArea = new JTextArea();
        resultArea.setEditable(false);
        resultArea.setFont(resultFont);
        resultArea.setText("Type part of a product name and click Search.");
        JScrollPane scroller = new JScrollPane(resultArea);
        scroller.setBorder(BorderFactory.createTitledBorder("Matching Products"));
        mainPanel.add(scroller, BorderLayout.CENTER);

        createBottomPanel();
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainPanel);

        setSize(1100, 550);
        setLocationRelativeTo(null);
    }

    private void createTopPanel()
    {
        topPanel = new JPanel(new GridLayout(3, 1, 5, 5));

        titleLabel = new JLabel("Random Product Search", JLabel.CENTER);
        titleLabel.setFont(titleFont);
        titleLabel.setForeground(new Color(120, 60, 20));
        topPanel.add(titleLabel);

        JLabel fileLabel = new JLabel("Searching " + RandProductMaker.FILE_NAME, JLabel.CENTER);
        fileLabel.setFont(labelFont);
        topPanel.add(fileLabel);

        JPanel searchRow = new JPanel(new BorderLayout(10, 0));
        JLabel searchLabel = new JLabel("Partial product name:");
        searchLabel.setFont(labelFont);
        searchField = new JTextField();
        searchField.setFont(labelFont);
        searchField.addActionListener(e -> searchProducts());
        searchRow.add(searchLabel, BorderLayout.WEST);
        searchRow.add(searchField, BorderLayout.CENTER);
        topPanel.add(searchRow);
    }

    private void createBottomPanel()
    {
        bottomPanel = new JPanel(new BorderLayout(5, 5));

        statusLabel = new JLabel(" ", JLabel.CENTER);
        statusLabel.setFont(labelFont);
        bottomPanel.add(statusLabel, BorderLayout.NORTH);

        JPanel buttonPanel = new JPanel(new GridLayout(1, 3, 20, 0));
        searchButton = new JButton("Search");
        showAllButton = new JButton("Show All");
        quitButton = new JButton("Quit");

        for (JButton button : new JButton[] {searchButton, showAllButton, quitButton})
        {
            button.setFont(labelFont);
            buttonPanel.add(button);
        }

        searchButton.addActionListener(e -> searchProducts());
        showAllButton.addActionListener(e -> showProducts(""));
        quitButton.addActionListener(e -> confirmQuit());

        bottomPanel.add(buttonPanel, BorderLayout.CENTER);
    }

    private void searchProducts()
    {
        String partialName = searchField.getText().trim();
        if (partialName.isEmpty())
        {
            showError("Please type part of a product name to search for.");
            return;
        }
        showProducts(partialName);
    }

    private void showProducts(String partialName)
    {
        String lookFor = partialName.toLowerCase();
        StringBuilder text = new StringBuilder();
        text.append(String.format("%-5s %-8s %-36s %-45s %10s%n", "Rec#", "ID", "Name", "Description", "Cost"));
        text.append("=".repeat(108)).append("\n");

        int matches = 0;
        long totalRecords;

        try (RandomAccessFile file = new RandomAccessFile(RandProductMaker.FILE_NAME, "r"))
        {
            totalRecords = file.length() / Product.RECORD_SIZE;
            for (int i = 0; i < totalRecords; i++)
            {
                file.seek((long) i * Product.RECORD_SIZE);
                Product product = Product.readRandomRecord(file);

                if (product.getName().toLowerCase().contains(lookFor))
                {
                    matches++;
                    text.append(String.format("%-5d %-8s %-36s %-45s %10.2f%n", i + 1,
                            product.getID(), product.getName(), product.getDescription(), product.getCost()));
                }
            }
        }
        catch (FileNotFoundException ex)
        {
            showError(RandProductMaker.FILE_NAME + " was not found.\nRun RandProductMaker first to create it.");
            return;
        }
        catch (IOException ex)
        {
            showError("Could not read " + RandProductMaker.FILE_NAME + ":\n" + ex.getMessage());
            return;
        }

        if (matches == 0)
        {
            text.append("No products found.\n");
        }

        resultArea.setText(text.toString());
        resultArea.setCaretPosition(0);

        if (partialName.isEmpty())
        {
            statusLabel.setText("Showing all " + totalRecords + " products");
        }
        else
        {
            statusLabel.setText(matches + " of " + totalRecords + " products have \"" + partialName + "\" in the name");
        }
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
