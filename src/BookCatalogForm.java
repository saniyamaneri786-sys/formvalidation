import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class BookCatalogForm extends JFrame {

    private static final String URL = "jdbc:mysql://localhost:3306/library_db";
    private static final String USER = "root";
    private static final String PASS = "root";

    public BookCatalogForm() {
        setTitle("Book Catalog Entry");
        setSize(620, 420);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        add(createBookForm());
    }

    private JPanel createBookForm() {

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 1. HEADING PANEL
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT));
        header.setBackground(new Color(30, 65, 170));

        JLabel heading = new JLabel(" Book Catalog Entry");
        heading.setForeground(Color.WHITE);
        heading.setFont(new Font("Arial", Font.BOLD, 18));

        header.add(heading);
        mainPanel.add(header, BorderLayout.NORTH);

        // 2. CENTER PANEL
        JPanel center = new JPanel(new BorderLayout(10, 10));
        center.setBackground(Color.WHITE);

        // 3. FORM PANEL
        JPanel panel = new JPanel(new GridLayout(6, 2, 10, 12));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 5, 15, 5));

        panel.add(new JLabel("Book Title:"));
        JTextField bookTitle = new JTextField();
        panel.add(bookTitle);

        panel.add(new JLabel("Author:"));
        JTextField author = new JTextField();
        panel.add(author);

        panel.add(new JLabel("Category:"));
        JComboBox<String> category = new JComboBox<>(
                new String[]{
                        "Computer Science",
                        "Mathematics",
                        "Science",
                        "Literature"
                }
        );
        panel.add(category);

        panel.add(new JLabel("ISBN Code:"));
        JTextField ISBNCode = new JTextField();
        panel.add(ISBNCode);

        panel.add(new JLabel("Copies:"));
        JTextField copies = new JTextField();
        panel.add(copies);

        panel.add(new JLabel("Rack Number:"));
        JTextField rackNumber = new JTextField();
        panel.add(rackNumber);

        center.add(panel, BorderLayout.CENTER);

        // 4. RIGHT SIDE BOOK PANEL
        JPanel bookPanel = new JPanel();
        bookPanel.setLayout(new BoxLayout(bookPanel, BoxLayout.Y_AXIS));

        bookPanel.setBackground(new Color(235, 245, 255));
        bookPanel.setBorder(BorderFactory.createLineBorder(new Color(190, 210, 235), 2));

        JLabel icon = new JLabel("BOOK");
        icon.setFont(new Font("Arial", Font.BOLD, 25));
        icon.setForeground(new Color(30, 90, 210));
        icon.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel text = new JLabel("NEW BOOK");
        text.setFont(new Font("Arial", Font.BOLD, 14));
        text.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel inventory = new JLabel("INVENTORY");
        inventory.setFont(new Font("Arial", Font.BOLD, 14));
        inventory.setAlignmentX(Component.CENTER_ALIGNMENT);

        bookPanel.add(Box.createVerticalGlue());
        bookPanel.add(icon);
        bookPanel.add(Box.createVerticalStrut(15));
        bookPanel.add(text);
        bookPanel.add(inventory);
        bookPanel.add(Box.createVerticalGlue());

        bookPanel.setPreferredSize(new Dimension(125, 160));

        center.add(bookPanel, BorderLayout.EAST);
        mainPanel.add(center, BorderLayout.CENTER);

        // 5. BUTTON PANEL
        JPanel buttonPanel = new JPanel(new GridLayout(1, 3, 10, 0));
        buttonPanel.setBackground(Color.WHITE);

        JButton add = new JButton("+ Add");
        JButton update = new JButton("Update");
        JButton reset = new JButton("Reset");

        add.setBackground(new Color(35, 100, 220));
        update.setBackground(new Color(15, 150, 125));
        reset.setBackground(new Color(210, 40, 40));

        add.setForeground(Color.WHITE);
        update.setForeground(Color.WHITE);
        reset.setForeground(Color.WHITE);

        buttonPanel.add(add);
        buttonPanel.add(update);
        buttonPanel.add(reset);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        // 6. BUTTON ACTIONS
        add.addActionListener(e -> {
            String titleText = bookTitle.getText().trim();
            String authorText = author.getText().trim();
            String categoryText = (String) category.getSelectedItem();
            String isbnText = ISBNCode.getText().trim();
            String copiesText = copies.getText().trim();
            String rackText = rackNumber.getText().trim();

            if (titleText.isEmpty() || authorText.isEmpty() || isbnText.isEmpty()
                    || copiesText.isEmpty() || rackText.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in all fields.");
                return;
            }

            int copiesCount;
            try {
                copiesCount = Integer.parseInt(copiesText);
                if (copiesCount < 0) {
                    JOptionPane.showMessageDialog(this, "Copies cannot be negative.");
                    return;
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Copies must be a valid whole number.");
                return;
            }

            String sql = "INSERT INTO books (isbn_code, book_title, author, category, copies, rack_number) "
                    + "VALUES (?, ?, ?, ?, ?, ?)";

            try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {

                pstmt.setString(1, isbnText);
                pstmt.setString(2, titleText);
                pstmt.setString(3, authorText);
                pstmt.setString(4, categoryText);
                pstmt.setInt(5, copiesCount);
                pstmt.setString(6, rackText);

                int rows = pstmt.executeUpdate();
                if (rows > 0) {
                    JOptionPane.showMessageDialog(this, "Book added successfully!");
                    clearFields(bookTitle, author, category, ISBNCode, copies, rackNumber);
                }

            } catch (SQLIntegrityConstraintViolationException ex) {
                JOptionPane.showMessageDialog(this, "A book with this ISBN Code already exists!");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage());
            }
        });

        // UPDATE
        update.addActionListener(e -> {
            String titleText = bookTitle.getText().trim();
            String authorText = author.getText().trim();
            String categoryText = (String) category.getSelectedItem();
            String isbnText = ISBNCode.getText().trim();
            String copiesText = copies.getText().trim();
            String rackText = rackNumber.getText().trim();

            if (titleText.isEmpty() || authorText.isEmpty() || isbnText.isEmpty()
                    || copiesText.isEmpty() || rackText.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Fill in all fields using the existing ISBN Code to update.");
                return;
            }

            int copiesCount;
            try {
                copiesCount = Integer.parseInt(copiesText);
                if (copiesCount < 0) {
                    JOptionPane.showMessageDialog(this, "Copies cannot be negative.");
                    return;
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Copies must be a valid whole number.");
                return;
            }

            String sql = "UPDATE books SET book_title = ?, author = ?, category = ?, "
                    + "copies = ?, rack_number = ? WHERE isbn_code = ?";

            try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {

                pstmt.setString(1, titleText);
                pstmt.setString(2, authorText);
                pstmt.setString(3, categoryText);
                pstmt.setInt(4, copiesCount);
                pstmt.setString(5, rackText);
                pstmt.setString(6, isbnText);

                int rows = pstmt.executeUpdate();
                if (rows > 0) {
                    JOptionPane.showMessageDialog(this, "Book updated successfully!");
                } else {
                    JOptionPane.showMessageDialog(this, "No book found with ISBN Code: " + isbnText);
                }

            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage());
            }
        });

        // RESET
        reset.addActionListener(e ->
                clearFields(bookTitle, author, category, ISBNCode, copies, rackNumber)
        );

        return mainPanel;
    }

    private void clearFields(JTextField bookTitle, JTextField author, JComboBox<String> category,
                             JTextField ISBNCode, JTextField copies, JTextField rackNumber) {
        bookTitle.setText("");
        author.setText("");
        category.setSelectedIndex(0);
        ISBNCode.setText("");
        copies.setText("");
        rackNumber.setText("");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new BookCatalogForm().setVisible(true));
    }
}