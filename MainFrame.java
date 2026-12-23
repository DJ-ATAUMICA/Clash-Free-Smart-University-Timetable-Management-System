package clashfree.ui;

import clashfree.AppData;
import clashfree.model.User;
import clashfree.web.WebServer;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;

public class MainFrame extends javax.swing.JFrame {
    private AppData data;
    private User user;
    private List<Refreshable> panels = new ArrayList<>();
    private WebServer web;

    public MainFrame(AppData data, User user) {
        this.data = data;
        this.user = user;
        initComponents();
        boolean edit = user.canModifyData();
        setTitle("ClashFree - " + user.getRole() + ": " + user.getUsername());
        userLabel.setText(user.getRole() + ": " + user.getUsername());

        TimetablePanel timetable = new TimetablePanel(this, data, edit);
        tabs.addTab("Timetable", timetable);
        panels.add(timetable);
        if (edit) {
            TeacherPanel teachers = new TeacherPanel(this, data);
            CoursePanel courses = new CoursePanel(this, data);
            RoomPanel rooms = new RoomPanel(this, data);
            SectionPanel sections = new SectionPanel(this, data);
            tabs.addTab("Teachers", teachers);
            tabs.addTab("Courses", courses);
            tabs.addTab("Rooms", rooms);
            tabs.addTab("Sections", sections);
            panels.add(teachers);
            panels.add(courses);
            panels.add(rooms);
            panels.add(sections);
        }
        buttonPanel.setVisible(edit);
        status(data.getStatus());
        setSize(1180, 700);
        setLocationRelativeTo(null);
    }

    public void refreshAll() {
        for (Refreshable p : panels) p.refresh();
    }

    public void status(String text) { statusBar.setText(text); }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        headerPanel = new javax.swing.JPanel();
        appTitleLabel = new javax.swing.JLabel();
        userPanel = new javax.swing.JPanel();
        userLabel = new javax.swing.JLabel();
        logoutBtnPanel = new javax.swing.JPanel();
        logoutBtn = new javax.swing.JButton();
        tabs = new javax.swing.JTabbedPane();
        bottomPanel = new javax.swing.JPanel();
        statusBar = new javax.swing.JLabel();
        buttonPanel = new javax.swing.JPanel();
        saveBtnPanel = new javax.swing.JPanel();
        saveBtn = new javax.swing.JButton();
        webBtnPanel = new javax.swing.JPanel();
        webBtn = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DO_NOTHING_ON_CLOSE);
        setTitle("ClashFree");
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowClosing(java.awt.event.WindowEvent evt) {
                formWindowClosing(evt);
            }
        });
        getContentPane().setLayout(new java.awt.BorderLayout());

        headerPanel.setBackground(new java.awt.Color(26, 35, 126));
        headerPanel.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 18, 12, 18));
        headerPanel.setLayout(new java.awt.BorderLayout());

        appTitleLabel.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        appTitleLabel.setForeground(new java.awt.Color(255, 255, 255));
        appTitleLabel.setText("ClashFree Timetable System");
        headerPanel.add(appTitleLabel, java.awt.BorderLayout.WEST);

        userPanel.setBackground(new java.awt.Color(26, 35, 126));
        userPanel.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 12, 0));

        userLabel.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        userLabel.setForeground(new java.awt.Color(197, 202, 233));
        userLabel.setText("Admin: admin");
        userPanel.add(userLabel);

        logoutBtnPanel.setBackground(new java.awt.Color(198, 40, 40));
        logoutBtnPanel.setLayout(new java.awt.BorderLayout());

        logoutBtn.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        logoutBtn.setForeground(new java.awt.Color(255, 255, 255));
        logoutBtn.setText("Logout");
        logoutBtn.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 14, 8, 14));
        logoutBtn.setContentAreaFilled(false);
        logoutBtn.setFocusPainted(false);
        logoutBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                logoutBtnActionPerformed(evt);
            }
        });
        logoutBtnPanel.add(logoutBtn, java.awt.BorderLayout.CENTER);

        userPanel.add(logoutBtnPanel);

        headerPanel.add(userPanel, java.awt.BorderLayout.EAST);

        getContentPane().add(headerPanel, java.awt.BorderLayout.NORTH);

        tabs.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        getContentPane().add(tabs, java.awt.BorderLayout.CENTER);

        bottomPanel.setBackground(new java.awt.Color(197, 202, 233));
        bottomPanel.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 14, 8, 14));
        bottomPanel.setLayout(new java.awt.BorderLayout());

        statusBar.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        statusBar.setForeground(new java.awt.Color(38, 50, 56));
        statusBar.setText("Ready");
        bottomPanel.add(statusBar, java.awt.BorderLayout.CENTER);

        buttonPanel.setBackground(new java.awt.Color(197, 202, 233));
        buttonPanel.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 8, 0));

        saveBtnPanel.setBackground(new java.awt.Color(46, 125, 50));
        saveBtnPanel.setLayout(new java.awt.BorderLayout());

        saveBtn.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        saveBtn.setForeground(new java.awt.Color(255, 255, 255));
        saveBtn.setText("Save to database");
        saveBtn.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 14, 8, 14));
        saveBtn.setContentAreaFilled(false);
        saveBtn.setFocusPainted(false);
        saveBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                saveBtnActionPerformed(evt);
            }
        });
        saveBtnPanel.add(saveBtn, java.awt.BorderLayout.CENTER);

        buttonPanel.add(saveBtnPanel);

        webBtnPanel.setBackground(new java.awt.Color(0, 137, 123));
        webBtnPanel.setLayout(new java.awt.BorderLayout());

        webBtn.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        webBtn.setForeground(new java.awt.Color(255, 255, 255));
        webBtn.setText("Start web view");
        webBtn.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 14, 8, 14));
        webBtn.setContentAreaFilled(false);
        webBtn.setFocusPainted(false);
        webBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                webBtnActionPerformed(evt);
            }
        });
        webBtnPanel.add(webBtn, java.awt.BorderLayout.CENTER);

        buttonPanel.add(webBtnPanel);

        bottomPanel.add(buttonPanel, java.awt.BorderLayout.EAST);

        getContentPane().add(bottomPanel, java.awt.BorderLayout.SOUTH);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void logoutBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_logoutBtnActionPerformed
        if (web != null) web.stop();
        dispose();
        new LoginFrame(data).setVisible(true);
    }//GEN-LAST:event_logoutBtnActionPerformed

    private void saveBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_saveBtnActionPerformed
        status(data.save());
    }//GEN-LAST:event_saveBtnActionPerformed

    private void webBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_webBtnActionPerformed
        try {
            web = new WebServer(data, 8080);
            web.start();
            webBtn.setEnabled(false);
            status("Web view running at http://localhost:8080  (login with the same users)");
        } catch (Exception e) {
            status("Could not start web view: " + e.getMessage());
        }
    }//GEN-LAST:event_webBtnActionPerformed

    private void formWindowClosing(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_formWindowClosing
        if (user.canModifyData()) {
            int r = JOptionPane.showConfirmDialog(this, "Save changes to the database before closing?", "Exit", JOptionPane.YES_NO_CANCEL_OPTION);
            if (r == JOptionPane.CANCEL_OPTION) return;
            if (r == JOptionPane.YES_OPTION) data.save();
        }
        if (web != null) web.stop();
        data.close();
        System.exit(0);
    }//GEN-LAST:event_formWindowClosing

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel appTitleLabel;
    private javax.swing.JPanel bottomPanel;
    private javax.swing.JPanel buttonPanel;
    private javax.swing.JPanel headerPanel;
    private javax.swing.JButton logoutBtn;
    private javax.swing.JPanel logoutBtnPanel;
    private javax.swing.JButton saveBtn;
    private javax.swing.JPanel saveBtnPanel;
    private javax.swing.JLabel statusBar;
    private javax.swing.JTabbedPane tabs;
    private javax.swing.JLabel userLabel;
    private javax.swing.JPanel userPanel;
    private javax.swing.JButton webBtn;
    private javax.swing.JPanel webBtnPanel;
    // End of variables declaration//GEN-END:variables
}
