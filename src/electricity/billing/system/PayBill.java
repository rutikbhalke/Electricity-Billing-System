/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package electricity.billing.system;
import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.awt.event.*;

public class PayBill extends JFrame implements ActionListener{

    Choice cmonth;
    JButton pay, back;
    String meter;
    JLabel labelunits, labeltotalbill, labelstatus;
    PayBill(String meter) {
        this.meter = meter;
        setLayout(null);
        setBounds(300, 150, 900, 600);
        
        JLabel heading = new JLabel("Electicity Bill");
        heading.setFont(new Font("Tahoma", Font.BOLD, 24));
        heading.setBounds(120, 5, 400, 30);
        add(heading);
        
        JLabel lblmeternumber = new JLabel("Meter Number");
        lblmeternumber.setBounds(35, 80, 200, 20);
        add(lblmeternumber);
        
        JLabel meternumber = new JLabel("");
        meternumber.setBounds(300, 80, 200, 20);
        add(meternumber);
        
        JLabel lblname = new JLabel("Name");
        lblname.setBounds(35, 140, 200, 20);
        add(lblname);
        
        JLabel labelname = new JLabel("");
        labelname.setBounds(300, 140, 200, 20);
        add(labelname);
        
        JLabel lblmonth = new JLabel("Month");
        lblmonth.setBounds(35, 200, 200, 20);
        add(lblmonth);
        
        cmonth = new Choice();
        cmonth.setBounds(300, 200, 200, 20);
        cmonth.add("January");
        cmonth.add("February");
        cmonth.add("March");
        cmonth.add("April");
        cmonth.add("May");
        cmonth.add("June");
        cmonth.add("July");
        cmonth.add("August");
        cmonth.add("September");
        cmonth.add("October");
        cmonth.add("November");
        cmonth.add("December");
        add(cmonth);
        
        JLabel lblunits = new JLabel("Units");
        lblunits.setBounds(35, 260, 200, 20);
        add(lblunits);
        
        labelunits = new JLabel("");
        labelunits.setBounds(300, 260, 200, 20);
        add(labelunits);
        
        JLabel lbltotalbill = new JLabel("Total Bill");
        lbltotalbill.setBounds(35, 320, 200, 20);
        add(lbltotalbill);
        
        labeltotalbill = new JLabel("");
        labeltotalbill.setBounds(300, 320, 200, 20);
        add(labeltotalbill);
        
        JLabel lblstatus = new JLabel("Status");
        lblstatus.setBounds(35, 380, 200, 20);
        add(lblstatus);
        
        labelstatus = new JLabel("");
        labelstatus.setBounds(300, 380, 200, 20);
        labelstatus.setForeground(Color.RED);
        add(labelstatus);
        
        try {
            Conn c = new Conn();
            ResultSet rs = c.s.executeQuery("select * from customer where meter_no = '"+meter+"'");
            while(rs.next()) {
                meternumber.setText(meter);
                labelname.setText(rs.getString("name"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        loadBillDetails();
        
        cmonth.addItemListener(new ItemListener(){
            @Override
            public void itemStateChanged(ItemEvent ae) {
                loadBillDetails();
            }
        });
        
        
        pay = new JButton("Pay");
        pay.setBackground(Color.BLACK);
        pay.setForeground(Color.WHITE);
        pay.setBounds(100, 460, 100, 25);
        pay.addActionListener(this);
        add(pay);
        
        back = new JButton("Back");
        back.setBackground(Color.BLACK);
        back.setForeground(Color.WHITE);
        back.setBounds(230, 460, 100, 25);
        back.addActionListener(this);
        add(back);
        
        getContentPane().setBackground(Color.WHITE);
        
        ImageIcon i1 = new ImageIcon(ClassLoader.getSystemResource("icon/bill.png"));
        Image i2 = i1.getImage().getScaledInstance(600, 300, Image.SCALE_DEFAULT);
        ImageIcon i3 = new ImageIcon(i2);
        JLabel image = new JLabel(i3);
        image.setBounds(400, 120, 600, 300);
        add(image);
        
        setVisible(true);
    }
    
    private void loadBillDetails() {
        labelunits.setText("");
        labeltotalbill.setText("");
        labelstatus.setText("");

        try {
            Conn c = new Conn();
            PreparedStatement ps = c.c.prepareStatement(
                "select units, totalbill, status from bill where meter_no = ? AND month = ?"
            );
            ps.setString(1, meter);
            ps.setString(2, cmonth.getSelectedItem());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                labelunits.setText(rs.getString("units"));
                labeltotalbill.setText(rs.getString("totalbill"));
                labelstatus.setText(rs.getString("status"));
            }
            rs.close();
            ps.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void paySelectedBill() {
        String month = cmonth.getSelectedItem();

        try {
            Conn c = new Conn();
            PreparedStatement billStatement = c.c.prepareStatement(
                "select totalbill, status from bill where meter_no = ? AND month = ?"
            );
            billStatement.setString(1, meter);
            billStatement.setString(2, month);
            ResultSet billResult = billStatement.executeQuery();

            if (!billResult.next()) {
                JOptionPane.showMessageDialog(null, "No bill found for selected month");
                billResult.close();
                billStatement.close();
                return;
            }

            String amount = billResult.getString("totalbill");
            String status = billResult.getString("status");
            billResult.close();
            billStatement.close();

            if (!"Not Paid".equalsIgnoreCase(status)) {
                JOptionPane.showMessageDialog(null, "This bill is already paid");
                return;
            }

            PreparedStatement settingsStatement = c.c.prepareStatement(
                "select upi_id, payee_name, note_prefix, merchant_code from payment_settings where id = 1"
            );
            ResultSet settingsResult = settingsStatement.executeQuery();

            if (!settingsResult.next()) {
                JOptionPane.showMessageDialog(null, "Please add payment details from admin login");
                settingsResult.close();
                settingsStatement.close();
                return;
            }

            String upiId = settingsResult.getString("upi_id");
            String payeeName = settingsResult.getString("payee_name");
            String notePrefix = settingsResult.getString("note_prefix");
            String merchantCode = settingsResult.getString("merchant_code");
            settingsResult.close();
            settingsStatement.close();

            if (upiId == null || upiId.trim().isEmpty() || payeeName == null || payeeName.trim().isEmpty()) {
                JOptionPane.showMessageDialog(null, "Please add UPI ID and payee name from admin login");
                return;
            }

            if (notePrefix == null || notePrefix.trim().isEmpty()) {
                notePrefix = "Electricity Bill";
            }

            PreparedStatement updateStatement = c.c.prepareStatement(
                "update bill set status = 'Paid' where meter_no = ? AND month = ?"
            );
            updateStatement.setString(1, meter);
            updateStatement.setString(2, month);
            updateStatement.executeUpdate();
            updateStatement.close();

            setVisible(false);
            new Paytm(meter, month, amount, upiId.trim(), payeeName.trim(), notePrefix.trim(), merchantCode);
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Unable to complete payment");
        }
    }
    
    public void actionPerformed(ActionEvent ae) {
        if (ae.getSource() == pay) {
            paySelectedBill();
        } else {
            setVisible(false);
        }
    }

    public static void main(String[] args){
        new PayBill("");
    }
}
