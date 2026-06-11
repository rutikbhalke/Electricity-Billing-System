/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package electricity.billing.system;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.net.*;
import java.nio.charset.StandardCharsets;

public class Paytm extends JFrame implements ActionListener{

    String meter, month, amount;
    JButton back;
    Paytm(String meter, String month, String amount, String upiId, String payeeName, String notePrefix, String merchantCode) {
        this.meter = meter;
        this.month = month;
        this.amount = amount;
        
        setLayout(null);
        getContentPane().setBackground(Color.WHITE);
        
        JLabel heading = new JLabel("UPI Payment QR");
        heading.setFont(new Font("Tahoma", Font.BOLD, 24));
        heading.setBounds(270, 20, 260, 30);
        add(heading);

        JLabel lblMeter = new JLabel("Meter Number");
        lblMeter.setBounds(80, 90, 160, 20);
        add(lblMeter);

        JLabel labelMeter = new JLabel(meter);
        labelMeter.setBounds(250, 90, 250, 20);
        add(labelMeter);

        JLabel lblMonth = new JLabel("Month");
        lblMonth.setBounds(80, 130, 160, 20);
        add(lblMonth);

        JLabel labelMonth = new JLabel(month);
        labelMonth.setBounds(250, 130, 250, 20);
        add(labelMonth);

        JLabel lblAmount = new JLabel("Total Bill");
        lblAmount.setBounds(80, 170, 160, 20);
        add(lblAmount);

        JLabel labelAmount = new JLabel(amount);
        labelAmount.setBounds(250, 170, 250, 20);
        add(labelAmount);

        JLabel lblUpi = new JLabel("UPI ID");
        lblUpi.setBounds(80, 210, 160, 20);
        add(lblUpi);

        JLabel labelUpi = new JLabel(upiId);
        labelUpi.setBounds(250, 210, 320, 20);
        add(labelUpi);

        JLabel qrLabel = new JLabel("Loading QR...", SwingConstants.CENTER);
        qrLabel.setBounds(500, 100, 260, 260);
        qrLabel.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        add(qrLabel);

        try {
            String upiUri = buildUpiUri(upiId, payeeName, amount, notePrefix, merchantCode);
            String qrUrl = "https://api.qrserver.com/v1/create-qr-code/?size=260x260&data="
                + URLEncoder.encode(upiUri, StandardCharsets.UTF_8);
            qrLabel.setText("");
            qrLabel.setIcon(new ImageIcon(new URL(qrUrl)));
        } catch (Exception e) {
            e.printStackTrace();
            qrLabel.setText("Could not load QR");
        }

        JLabel message = new JLabel("Scan this QR code in any UPI app to complete the payment.");
        message.setBounds(120, 390, 520, 25);
        add(message);

        back = new JButton("Back");
        back.setBackground(Color.BLACK);
        back.setForeground(Color.WHITE);
        back.setBounds(340, 460, 100, 25);
        back.addActionListener(this);
        add(back);
        
        setSize(800, 600);
        setLocation(400, 150);
        setVisible(true);
        
    }

    private String buildUpiUri(String upiId, String payeeName, String amount, String notePrefix, String merchantCode) throws Exception {
        String note = notePrefix + " " + meter + " " + month;
        StringBuilder uri = new StringBuilder("upi://pay");
        uri.append("?pa=").append(URLEncoder.encode(upiId, StandardCharsets.UTF_8));
        uri.append("&pn=").append(URLEncoder.encode(payeeName, StandardCharsets.UTF_8));
        uri.append("&am=").append(URLEncoder.encode(amount, StandardCharsets.UTF_8));
        uri.append("&cu=INR");
        uri.append("&tn=").append(URLEncoder.encode(note, StandardCharsets.UTF_8));
        if (merchantCode != null && !merchantCode.trim().isEmpty()) {
            uri.append("&mc=").append(URLEncoder.encode(merchantCode.trim(), StandardCharsets.UTF_8));
        }
        return uri.toString();
    }
    
    public void actionPerformed(ActionEvent ae) {
        setVisible(false);
        new PayBill(meter);
    }
    
    public static void main(String[] args) {
        new Paytm("", "", "", "", "", "Electricity Bill", "");
    }
}
