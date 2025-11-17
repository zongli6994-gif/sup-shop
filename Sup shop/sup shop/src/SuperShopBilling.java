
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.print.*;
import java.io.FileWriter;
import java.io.File;
import java.awt.Desktop;
import java.io.FileOutputStream;
import com.itextpdf.text.Document;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Element;
import com.itextpdf.text.pdf.PdfWriter;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

public class SuperShopBilling extends JFrame implements Printable {

    private Map<String, Double> cart = new LinkedHashMap<>();
    private JTextArea displayArea;
    private JTextField itemNameField, itemPriceField, discountField;

    // Login Components
    private JFrame loginFrame;
    private JTextField userField;
    private JPasswordField passField;

    public SuperShopBilling() {
        createLoginWindow();
    }

    // ============================================================
    //                     LOGIN WINDOW
    // ============================================================
    private void createLoginWindow() {
        loginFrame = new JFrame("Login - SuperShop");
        loginFrame.setSize(350, 250);
        loginFrame.setLayout(new GridLayout(4, 1, 5, 5));
        loginFrame.setLocationRelativeTo(null);
        loginFrame.setDefaultCloseOperation(EXIT_ON_CLOSE);

        JLabel title = new JLabel("🔐 Login", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));

        userField = new JTextField();
        passField = new JPasswordField();

        JButton loginBtn = new JButton("Login");

        loginFrame.add(title);
        loginFrame.add(labeled("Username:", userField));
        loginFrame.add(labeled("Password:", passField));
        loginFrame.add(loginBtn);

        loginBtn.addActionListener(e -> validateLogin());
        loginFrame.setVisible(true);
    }

    private JPanel labeled(String text, JComponent field) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(new JLabel(text), BorderLayout.WEST);
        panel.add(field, BorderLayout.CENTER);
        return panel;
    }

    private void validateLogin() {
        String user = userField.getText().trim();
        String pass = new String(passField.getPassword());

        if (user.equals("sadiaislam") && pass.equals("08108605")) {
            loginFrame.dispose();
            initializeMainWindow();
        } else {
            JOptionPane.showMessageDialog(loginFrame, "❌ Wrong Username or Password!");
        }
    }

    // ============================================================
    //                     MAIN WINDOW
    // ============================================================
    private void initializeMainWindow() {
        setTitle("SuperShop Billing System");
        setSize(600, 550);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Header
        JPanel topPanel = new JPanel(new BorderLayout());
        JLabel title = new JLabel("🛒 SuperShop Billing System", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.addActionListener(e -> logout());

        topPanel.add(title, BorderLayout.CENTER);
        topPanel.add(logoutBtn, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);

        // Display Area
        displayArea = new JTextArea();
        displayArea.setEditable(false);
        add(new JScrollPane(displayArea), BorderLayout.CENTER);

        // Input Panel
        JPanel inputPanel = new JPanel(new GridLayout(3, 2, 5, 5));
        inputPanel.setBorder(BorderFactory.createTitledBorder("Add / Discount"));
        itemNameField = new JTextField();
        itemPriceField = new JTextField();
        discountField = new JTextField();

        inputPanel.add(new JLabel("Item Name:"));
        inputPanel.add(itemNameField);
        inputPanel.add(new JLabel("Item Price:"));
        inputPanel.add(itemPriceField);
        inputPanel.add(new JLabel("Discount (%):"));
        inputPanel.add(discountField);
        add(inputPanel, BorderLayout.NORTH);

        // Button Panel
        JPanel buttonPanel = new JPanel(new GridLayout(3, 3, 10, 10));
        JButton addBtn = new JButton("Add Item");
        JButton removeBtn = new JButton("Remove Item");
        JButton viewBtn = new JButton("View Cart");
        JButton discountBtn = new JButton("Apply Discount");
        JButton billBtn = new JButton("Generate Bill");
        JButton clearBtn = new JButton("Clear Cart");
        JButton saveBtn = new JButton("Save Bill");
        JButton printBtn = new JButton("Print Bill");

        buttonPanel.add(addBtn);
        buttonPanel.add(removeBtn);
        buttonPanel.add(viewBtn);
        buttonPanel.add(discountBtn);
        buttonPanel.add(billBtn);
        buttonPanel.add(clearBtn);
        buttonPanel.add(saveBtn);
        buttonPanel.add(printBtn);

        add(buttonPanel, BorderLayout.SOUTH);

        // Button Actions
        addBtn.addActionListener(e -> addItem());
        removeBtn.addActionListener(e -> removeItem());
        viewBtn.addActionListener(e -> viewCart());
        discountBtn.addActionListener(e -> applyDiscount());
        billBtn.addActionListener(e -> generateBill());
        clearBtn.addActionListener(e -> clearCart());
        saveBtn.addActionListener(e -> saveBill());
        printBtn.addActionListener(e -> generatePdfAndOpen());

        setVisible(true);
    }

    // ============================================================
    //                    BILLING FUNCTIONS
    // ============================================================
    private void addItem() {
        String name = itemNameField.getText().trim();
        String priceText = itemPriceField.getText().trim();
        if (name.isEmpty() || priceText.isEmpty()) {
            showMessage("Please enter both name and price!");
            return;
        }
        try {
            double price = Double.parseDouble(priceText);
            cart.put(name, price);
            showMessage("✅ Item added: " + name + " - Tk " + price);
        } catch (NumberFormatException ex) {
            showMessage("⚠️ Invalid price!");
        }
        itemNameField.setText("");
        itemPriceField.setText("");
    }

    private void removeItem() {
        String name = itemNameField.getText().trim();
        if (cart.containsKey(name)) {
            cart.remove(name);
            showMessage("🗑️ Removed: " + name);
        } else {
            showMessage("⚠️ Item not found!");
        }
    }

    private void viewCart() {
        if (cart.isEmpty()) {
            displayArea.setText("🛒 Cart is empty!");
            return;
        }
        StringBuilder sb = new StringBuilder("🧾 Items in Cart:\n");
        double total = 0;
        for (Map.Entry<String, Double> entry : cart.entrySet()) {
            sb.append(entry.getKey()).append(" - Tk ").append(entry.getValue()).append("\n");
            total += entry.getValue();
        }
        sb.append("\nTotal: Tk ").append(total);
        displayArea.setText(sb.toString());
    }

    private void applyDiscount() {
        if (cart.isEmpty()) {
            showMessage("Cart is empty!");
            return;
        }
        try {
            double discount = Double.parseDouble(discountField.getText().trim());
            if (discount < 0 || discount > 100) {
                showMessage("⚠️ Enter a valid discount (0–100%)!");
                return;
            }

            for (String key : cart.keySet()) {
                double newPrice = cart.get(key) * (1 - discount / 100);
                cart.put(key, newPrice);
            }
            showMessage("🎉 Discount of " + discount + "% applied!");
            viewCart();
        } catch (NumberFormatException ex) {
            showMessage("⚠️ Invalid discount value!");
        }
    }

    private void generateBill() {
        if (cart.isEmpty()) {
            showMessage("Cart is empty!");
            return;
        }
        double total = cart.values().stream().mapToDouble(Double::doubleValue).sum();

        displayArea.setText("🧾 Final Bill\n------------------\n");
        for (Map.Entry<String, Double> entry : cart.entrySet()) {
            displayArea.append(entry.getKey() + " - Tk " + entry.getValue() + "\n");
        }
        displayArea.append("\nTotal: Tk " + total + "\nThank you for shopping! 🛍️");
    }

    private void clearCart() {
        cart.clear();
        displayArea.setText("");
        showMessage("🧹 Cart cleared!");
    }

    // ============================================================
    //                    SAVE BILL FUNCTION
    // ============================================================
    private void saveBill() {
        try {
            String bill = displayArea.getText();
            if (bill.isEmpty()) {
                showMessage("Generate bill first!");
                return;
            }

            String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String fileName = "Bill_" + time + ".txt";

            FileWriter writer = new FileWriter(fileName);
            writer.write(bill);
            writer.close();

            showMessage("📁 Bill saved as: " + fileName);
        } catch (IOException e) {
            showMessage("❌ Error saving bill!");
        }
    }

    // ============================================================
    //                    PRINT BILL FUNCTION
    // ============================================================
    private void printBill() {
        PrinterJob job = PrinterJob.getPrinterJob();
        job.setPrintable(this);

        if (job.printDialog()) {
            try {
                job.print();
            } catch (Exception ex) {
                showMessage("❌ Print failed!");
            }
        }
    }

    // ============================================================
    //                   PDF GENERATION
    // ============================================================
    private void generatePdfAndOpen() {
        if (displayArea.getText() == null || displayArea.getText().trim().isEmpty()) {
            // if no bill generated, generate it first
            generateBill();
        }

        String content = displayArea.getText();
        String printedTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        String fileTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String fileName = "Bill_" + fileTime + ".pdf";

        try {
            Document pdfDoc = new Document(PageSize.LETTER);
            PdfWriter.getInstance(pdfDoc, new FileOutputStream(fileName));
            pdfDoc.open();

            com.itextpdf.text.Font titleFont = new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 16, com.itextpdf.text.Font.BOLD);
            Paragraph title = new Paragraph("SuperShop Billing System", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            pdfDoc.add(title);
            pdfDoc.add(new Paragraph(" "));

            com.itextpdf.text.Font bodyFont = new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 12, com.itextpdf.text.Font.NORMAL);
            String[] lines = content.split("\\r?\\n");
            for (String line : lines) {
                Paragraph p = new Paragraph(line, bodyFont);
                p.setAlignment(Element.ALIGN_LEFT);
                pdfDoc.add(p);
            }

            pdfDoc.add(new Paragraph(" "));
            Paragraph printed = new Paragraph("Printed: " + printedTime, bodyFont);
            printed.setAlignment(Element.ALIGN_RIGHT);
            pdfDoc.add(printed);

            pdfDoc.close();

            // Open created PDF with default application
            try {
                if (Desktop.isDesktopSupported()) {
                    Desktop.getDesktop().open(new File(fileName));
                } else {
                    showMessage("📁 PDF saved as: " + fileName);
                }
            } catch (IOException ex) {
                showMessage("PDF created but could not be opened automatically: " + fileName);
            }

            showMessage("📄 PDF generated: " + fileName);
        } catch (NoClassDefFoundError ncd) {
            showMessage("❌ iText library not found. Add iText jar to classpath.");
        } catch (Exception e) {
            showMessage("❌ PDF generation failed: " + e.getMessage());
        }
    }

    @Override
    public int print(Graphics g, PageFormat pf, int pageIndex) throws PrinterException {
        if (pageIndex > 0) return NO_SUCH_PAGE;
        Graphics2D g2d = (Graphics2D) g;
        g2d.translate(pf.getImageableX(), pf.getImageableY());
        displayArea.printAll(g);
        return PAGE_EXISTS;
    }

    // ============================================================
    //                    LOGOUT FUNCTION
    // ============================================================
    private void logout() {
        dispose();
        createLoginWindow();
    }

    // ============================================================
    private void showMessage(String msg) {
        JOptionPane.showMessageDialog(this, msg);
    }

    // ============================================================
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SuperShopBilling());
    }
}