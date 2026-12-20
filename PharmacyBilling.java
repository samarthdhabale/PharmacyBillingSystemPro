
package pharmacy;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class PharmacyBilling extends JFrame {

    private JTextField customerName, phone;
    private JTextField medicineName, quantity, price;

    private JTable table;
    private DefaultTableModel model;

    private JLabel totalLabel;

    private final BillingBackend backend = new BillingBackend();

    public PharmacyBilling() {

        setTitle("Pharmacy Billing System Pro");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // HEADER
        JPanel header = new JPanel(new GridLayout(2, 1));
        header.setBackground(new Color(0, 150, 136));
        header.setPreferredSize(new Dimension(1000, 90));

        JLabel title = new JLabel(
            "HEALTH CARE PHARMACY",
            JLabel.CENTER
        );

        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel(
            "PHARMACY BILLING MANAGEMENT SYSTEM",
            JLabel.CENTER
        );

        subtitle.setForeground(Color.WHITE);
        subtitle.setFont(new Font("Arial", Font.BOLD, 15));

        header.add(title);
        header.add(subtitle);

        add(header, BorderLayout.NORTH);

        // MAIN PANEL
        JPanel main = new JPanel(new BorderLayout(12, 12));
        main.setBackground(new Color(232, 245, 245));
        main.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        // CUSTOMER DETAILS
        JPanel customerPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        customerPanel.setBackground(new Color(225, 245, 254));

        customerPanel.setBorder(
            BorderFactory.createTitledBorder("Customer Details")
        );

        customerName = new JTextField();
        phone = new JTextField();

        customerPanel.add(new JLabel("Customer Name:"));
        customerPanel.add(customerName);

        customerPanel.add(new JLabel("Phone Number:"));
        customerPanel.add(phone);

        // MEDICINE DETAILS
        JPanel medicinePanel = new JPanel(new GridLayout(2, 4, 10, 10));

        medicinePanel.setBackground(new Color(232, 245, 233));

        medicinePanel.setBorder(
            BorderFactory.createTitledBorder("Medicine Details")
        );

        medicineName = new JTextField();
        quantity = new JTextField();
        price = new JTextField();

        medicinePanel.add(new JLabel("Medicine Name:"));
        medicinePanel.add(new JLabel("Quantity:"));
        medicinePanel.add(new JLabel("Price (Rs.):"));
        medicinePanel.add(new JLabel(""));

        medicinePanel.add(medicineName);
        medicinePanel.add(quantity);
        medicinePanel.add(price);

        JButton addButton = new JButton("ADD MEDICINE");

        addButton.setBackground(new Color(0, 150, 136));
        addButton.setForeground(Color.WHITE);

        medicinePanel.add(addButton);

        // TOP PANEL
        JPanel topPanel = new JPanel(new GridLayout(2, 1, 10, 10));

        topPanel.setBackground(new Color(232, 245, 245));

        topPanel.add(customerPanel);
        topPanel.add(medicinePanel);

        main.add(topPanel, BorderLayout.NORTH);

        // MEDICINE TABLE
        model = new DefaultTableModel(
            new String[]{
                "Medicine Name",
                "Quantity",
                "Price",
                "Total"
            }, 0
        );

        table = new JTable(model);

        table.setRowHeight(30);
        table.setFont(new Font("Arial", Font.PLAIN, 14));

        table.getTableHeader().setBackground(
            new Color(0, 150, 136)
        );

        table.getTableHeader().setForeground(Color.WHITE);

        JScrollPane scrollPane = new JScrollPane(table);

        scrollPane.setBorder(
            BorderFactory.createTitledBorder("Billing Details")
        );

        main.add(scrollPane, BorderLayout.CENTER);

        // BOTTOM PANEL
        JPanel bottom = new JPanel(new BorderLayout());

        bottom.setBackground(new Color(232, 245, 245));

        totalLabel = new JLabel("GRAND TOTAL: Rs. 0.00");

        totalLabel.setFont(new Font("Arial", Font.BOLD, 25));
        totalLabel.setForeground(new Color(0, 121, 107));

        bottom.add(totalLabel, BorderLayout.NORTH);

        JPanel buttons = new JPanel(
            new FlowLayout(FlowLayout.CENTER, 15, 15)
        );

        buttons.setBackground(new Color(232, 245, 245));

        JButton removeButton = new JButton("REMOVE MEDICINE");
        JButton billButton = new JButton("GENERATE BILL");
        JButton clearButton = new JButton("CLEAR ALL");

        removeButton.setBackground(new Color(255, 152, 0));
        billButton.setBackground(new Color(46, 125, 50));
        clearButton.setBackground(new Color(229, 57, 53));

        removeButton.setForeground(Color.WHITE);
        billButton.setForeground(Color.WHITE);
        clearButton.setForeground(Color.WHITE);

        buttons.add(removeButton);
        buttons.add(billButton);
        buttons.add(clearButton);

        bottom.add(buttons, BorderLayout.SOUTH);

        main.add(bottom, BorderLayout.SOUTH);

        add(main, BorderLayout.CENTER);

        // BUTTON ACTIONS
        addButton.addActionListener(e -> addMedicine());

        removeButton.addActionListener(e -> removeMedicine());

        billButton.addActionListener(e -> generateBill());

        clearButton.addActionListener(e -> clearAll());
    }

    // ADD MEDICINE
    private void addMedicine() {

        try {

            String name = medicineName.getText().trim();

            int qty = Integer.parseInt(quantity.getText().trim());

            double rate = Double.parseDouble(price.getText().trim());

            if (name.isEmpty() || qty <= 0 || rate < 0) {

                JOptionPane.showMessageDialog(
                    this,
                    "Please enter valid medicine details!"
                );

                return;
            }

            double total = backend.calculateItemTotal(qty, rate);

            model.addRow(new Object[]{
                name,
                qty,
                String.format("%.2f", rate),
                String.format("%.2f", total)
            });

            updateTotal();

            medicineName.setText("");
            quantity.setText("");
            price.setText("");

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                this,
                "Enter valid quantity and price!"
            );

        } catch (IllegalArgumentException e) {

            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    // REMOVE MEDICINE
    private void removeMedicine() {

        int selected = table.getSelectedRow();

        if (selected == -1) {

            JOptionPane.showMessageDialog(
                this,
                "Please select a medicine!"
            );

            return;
        }

        model.removeRow(selected);

        updateTotal();
    }

    // CALCULATE TOTAL
    private void updateTotal() {

        double total = 0;

        for (int i = 0; i < model.getRowCount(); i++) {

            total += Double.parseDouble(
                model.getValueAt(i, 3).toString()
            );
        }

        totalLabel.setText(
            "GRAND TOTAL: Rs. " + String.format("%.2f", total)
        );
    }

    // GENERATE BILL
    private void generateBill() {

        String customer = customerName.getText().trim();

        if (customer.isEmpty()) {

            JOptionPane.showMessageDialog(
                this,
                "Please enter customer name!"
            );

            return;
        }

        if (model.getRowCount() == 0) {

            JOptionPane.showMessageDialog(
                this,
                "Please add medicines first!"
            );

            return;
        }

        StringBuilder bill = new StringBuilder();

        bill.append("       HEALTH CARE PHARMACY\n");
        bill.append("================================\n");

        bill.append("Customer: ").append(customer).append("\n");

        bill.append("Phone: ").append(phone.getText()).append("\n");

        bill.append("--------------------------------\n");

        double grandTotal = 0;

        for (int i = 0; i < model.getRowCount(); i++) {

            String name = model.getValueAt(i, 0).toString();

            String qty = model.getValueAt(i, 1).toString();

            String amount = model.getValueAt(i, 3).toString();

            bill.append(name)
                .append(" | Qty: ").append(qty)
                .append(" | Rs. ").append(amount)
                .append("\n");

            grandTotal += Double.parseDouble(amount);
        }

        bill.append("--------------------------------\n");

        bill.append("GRAND TOTAL: Rs. ")
            .append(String.format("%.2f", grandTotal));

        JTextArea billArea = new JTextArea(bill.toString());

        billArea.setFont(
            new Font("Monospaced", Font.PLAIN, 14)
        );

        billArea.setEditable(false);

        JOptionPane.showMessageDialog(
            this,
            new JScrollPane(billArea),
            "PHARMACY BILL",
            JOptionPane.INFORMATION_MESSAGE
        );
    }

    // CLEAR ALL
    private void clearAll() {

        customerName.setText("");
        phone.setText("");

        medicineName.setText("");
        quantity.setText("");
        price.setText("");

        model.setRowCount(0);

        updateTotal();
    }

    // MAIN METHOD
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            new PharmacyBilling().setVisible(true);

        });
    }
}
