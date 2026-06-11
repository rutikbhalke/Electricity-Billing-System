package electricity.billing.system;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class PaymentDetails extends JFrame implements ActionListener {

    JTextField upiId, payeeName, notePrefix, merchantCode;
    JButton save, cancel;

    PaymentDetails() {
        super("Payment Details");
        setLayout(null);
        setBounds(420, 170, 560, 360);
        getContentPane().setBackground(Color.WHITE);

        JLabel heading = new JLabel("Payment Details");
        heading.setBounds(170, 20, 250, 30);
        heading.setFont(new Font("Tahoma", Font.BOLD, 24));
        add(heading);

        JLabel lblUpiId = new JLabel("UPI ID");
        lblUpiId.setBounds(70, 85, 150, 20);
        add(lblUpiId);

        upiId = new JTextField();
        upiId.setBounds(230, 85, 230, 22);
        add(upiId);

        JLabel lblPayeeName = new JLabel("Payee Name");
        lblPayeeName.setBounds(70, 125, 150, 20);
        add(lblPayeeName);

        payeeName = new JTextField();
        payeeName.setBounds(230, 125, 230, 22);
        add(payeeName);

        JLabel lblNotePrefix = new JLabel("Payment Note");
        lblNotePrefix.setBounds(70, 165, 150, 20);
        add(lblNotePrefix);

        notePrefix = new JTextField("Electricity Bill");
        notePrefix.setBounds(230, 165, 230, 22);
        add(notePrefix);

        JLabel lblMerchantCode = new JLabel("Merchant Code");
        lblMerchantCode.setBounds(70, 205, 150, 20);
        add(lblMerchantCode);

        merchantCode = new JTextField();
        merchantCode.setBounds(230, 205, 230, 22);
        add(merchantCode);

        save = new JButton("Save");
        save.setBackground(Color.BLACK);
        save.setForeground(Color.WHITE);
        save.setBounds(150, 270, 100, 25);
        save.addActionListener(this);
        add(save);

        cancel = new JButton("Cancel");
        cancel.setBackground(Color.BLACK);
        cancel.setForeground(Color.WHITE);
        cancel.setBounds(290, 270, 100, 25);
        cancel.addActionListener(this);
        add(cancel);

        loadPaymentDetails();
        setVisible(true);
    }

    private void loadPaymentDetails() {
        try {
            Conn c = new Conn();
            PreparedStatement ps = c.c.prepareStatement(
                "select upi_id, payee_name, note_prefix, merchant_code from payment_settings where id = 1"
            );
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                upiId.setText(rs.getString("upi_id"));
                payeeName.setText(rs.getString("payee_name"));
                notePrefix.setText(rs.getString("note_prefix"));
                merchantCode.setText(rs.getString("merchant_code"));
            }
            rs.close();
            ps.close();
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Unable to load payment details");
        }
    }

    private void savePaymentDetails() {
        String upi = upiId.getText().trim();
        String name = payeeName.getText().trim();
        String note = notePrefix.getText().trim();
        String code = merchantCode.getText().trim();

        if (upi.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Please enter UPI ID");
            return;
        }

        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Please enter payee name");
            return;
        }

        if (note.isEmpty()) {
            note = "Electricity Bill";
        }

        try {
            Conn c = new Conn();
            PreparedStatement ps = c.c.prepareStatement(
                "update payment_settings set upi_id = ?, payee_name = ?, note_prefix = ?, merchant_code = ? where id = 1"
            );
            ps.setString(1, upi);
            ps.setString(2, name);
            ps.setString(3, note);
            ps.setString(4, code);
            int updated = ps.executeUpdate();
            ps.close();

            if (updated == 0) {
                PreparedStatement insert = c.c.prepareStatement(
                    "insert into payment_settings (id, upi_id, payee_name, note_prefix, merchant_code) values (1, ?, ?, ?, ?)"
                );
                insert.setString(1, upi);
                insert.setString(2, name);
                insert.setString(3, note);
                insert.setString(4, code);
                insert.executeUpdate();
                insert.close();
            }

            JOptionPane.showMessageDialog(null, "Payment details saved successfully");
            setVisible(false);
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Unable to save payment details");
        }
    }

    public void actionPerformed(ActionEvent ae) {
        if (ae.getSource() == save) {
            savePaymentDetails();
        } else {
            setVisible(false);
        }
    }

    public static void main(String[] args) {
        new PaymentDetails();
    }
}
