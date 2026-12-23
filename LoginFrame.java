package clashfree.ui;

import clashfree.AppData;
import clashfree.logic.LoginManager;
import clashfree.model.User;
import javax.swing.JOptionPane;

public class LoginFrame extends javax.swing.JFrame {
    private AppData data;
    private LoginManager manager;

    public LoginFrame(AppData data) {
        this.data = data;
        this.manager = new LoginManager(data.getUsers());
        initComponents();
        setSize(440, 460);
        setLocationRelativeTo(null);
        getRootPane().setDefaultButton(loginBtn);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        headerPanel = new javax.swing.JPanel();
        titleLabel = new javax.swing.JLabel();
        subtitleLabel = new javax.swing.JLabel();
        formPanel = new javax.swing.JPanel();
        userLabel = new javax.swing.JLabel();
        userField = new javax.swing.JTextField();
        passLabel = new javax.swing.JLabel();
        passField = new javax.swing.JPasswordField();
        messageLabel = new javax.swing.JLabel();
        loginBtnPanel = new javax.swing.JPanel();
        loginBtn = new javax.swing.JButton();
        footerPanel = new javax.swing.JPanel();
        footerLabel = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("ClashFree - Login");
        setResizable(false);
        getContentPane().setLayout(new java.awt.BorderLayout());

        headerPanel.setBackground(new java.awt.Color(26, 35, 126));
        headerPanel.setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 20, 24, 20));
        headerPanel.setLayout(new java.awt.GridLayout(2, 1, 0, 4));

        titleLabel.setFont(new java.awt.Font("Segoe UI", 1, 28)); // NOI18N
        titleLabel.setForeground(new java.awt.Color(255, 255, 255));
        titleLabel.setText("ClashFree");
        titleLabel.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        headerPanel.add(titleLabel);

        subtitleLabel.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        subtitleLabel.setForeground(new java.awt.Color(197, 202, 233));
        subtitleLabel.setText("Smart University Timetable Management System");
        subtitleLabel.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        headerPanel.add(subtitleLabel);

        getContentPane().add(headerPanel, java.awt.BorderLayout.NORTH);

        formPanel.setBackground(new java.awt.Color(255, 255, 255));
        formPanel.setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 48, 16, 48));
        formPanel.setLayout(new java.awt.GridLayout(0, 1, 0, 8));

        userLabel.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        userLabel.setForeground(new java.awt.Color(57, 73, 171));
        userLabel.setText("Username");
        formPanel.add(userLabel);

        userField.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        formPanel.add(userField);

        passLabel.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        passLabel.setForeground(new java.awt.Color(57, 73, 171));
        passLabel.setText("Password");
        formPanel.add(passLabel);

        passField.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        formPanel.add(passField);

        messageLabel.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        messageLabel.setForeground(new java.awt.Color(198, 40, 40));
        messageLabel.setText(" ");
        formPanel.add(messageLabel);

        loginBtnPanel.setBackground(new java.awt.Color(57, 73, 171));
        loginBtnPanel.setLayout(new java.awt.BorderLayout());

        loginBtn.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        loginBtn.setForeground(new java.awt.Color(255, 255, 255));
        loginBtn.setText("Login");
        loginBtn.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 14, 8, 14));
        loginBtn.setContentAreaFilled(false);
        loginBtn.setFocusPainted(false);
        loginBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                loginBtnActionPerformed(evt);
            }
        });
        loginBtnPanel.add(loginBtn, java.awt.BorderLayout.CENTER);

        formPanel.add(loginBtnPanel);

        getContentPane().add(formPanel, java.awt.BorderLayout.CENTER);

        footerPanel.setBackground(new java.awt.Color(244, 246, 251));
        footerPanel.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.CENTER, 5, 8));

        footerLabel.setFont(new java.awt.Font("Segoe UI", 0, 11)); // NOI18N
        footerLabel.setForeground(new java.awt.Color(96, 125, 139));
        footerLabel.setText("Object Oriented Programming Lab - Bahria University");
        footerPanel.add(footerLabel);

        getContentPane().add(footerPanel, java.awt.BorderLayout.SOUTH);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void loginBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_loginBtnActionPerformed
        User u;
        try {
            u = manager.login(userField.getText(), new String(passField.getPassword()));
        } catch (Exception e) {
            messageLabel.setText(e.getMessage());
            passField.setText("");
            if (manager.isBlocked()) {
                userField.setEnabled(false);
                passField.setEnabled(false);
                loginBtn.setEnabled(false);
            }
            return;
        }
        try {
            MainFrame main = new MainFrame(data, u);
            main.setVisible(true);
            dispose();
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Could not open the main window:\n" + e, "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_loginBtnActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel footerLabel;
    private javax.swing.JPanel footerPanel;
    private javax.swing.JPanel formPanel;
    private javax.swing.JPanel headerPanel;
    private javax.swing.JButton loginBtn;
    private javax.swing.JPanel loginBtnPanel;
    private javax.swing.JLabel messageLabel;
    private javax.swing.JPasswordField passField;
    private javax.swing.JLabel passLabel;
    private javax.swing.JLabel subtitleLabel;
    private javax.swing.JLabel titleLabel;
    private javax.swing.JTextField userField;
    private javax.swing.JLabel userLabel;
    // End of variables declaration//GEN-END:variables
}
