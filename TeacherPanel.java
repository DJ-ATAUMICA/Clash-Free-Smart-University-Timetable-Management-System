package clashfree.ui;

import clashfree.AppData;
import clashfree.model.Teacher;
import clashfree.model.TimeSlots;
import java.awt.GridLayout;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import java.util.List;
import javax.swing.table.DefaultTableModel;

public class TeacherPanel extends javax.swing.JPanel implements Refreshable {
    private AppData data;
    private MainFrame frame;
    private DefaultTableModel model;
    private List<Teacher> shown;

    public TeacherPanel(MainFrame frame, AppData data) {
        this.frame = frame;
        this.data = data;
        initComponents();
        model = UiHelper.readOnlyModel(new String[]{"ID", "Name", "Max classes / day", "Free slots", "Courses"});
        table.setModel(model);
        UiHelper.styleTable(table);
        refresh();
    }

    @Override
    public void refresh() {
        shown = data.getDepartment().searchTeachers(search());
        model.setRowCount(0);
        for (Teacher t : shown)
            model.addRow(new Object[]{t.getId(), t.getName(), t.getMaxClassesPerDay(), t.freeSlotCount() + " / " + (TimeSlots.dayCount() * TimeSlots.slotCount()), data.getDepartment().coursesOf(t).size()});
    }

    private void onAdd() {
        FormDialog f = new FormDialog("Add teacher");
        JTextField name = f.addText("Name", "");
        JTextField max = f.addText("Max classes per day", "3");
        if (!f.show(this)) return;
        Teacher t = new Teacher(data.getDepartment().nextTeacherId(), name.getText(), FormDialog.number(max, "Max classes per day"));
        data.getDepartment().getTeachers().add(t);
        editAvailability(t);
    }

    private void onEdit() {
        Teacher t = shown.get(selectedRow());
        FormDialog f = new FormDialog("Edit teacher");
        JTextField name = f.addText("Name", t.getName());
        JTextField max = f.addText("Max classes per day", "" + t.getMaxClassesPerDay());
        if (!f.show(this)) return;
        if (name.getText().trim().isEmpty()) throw new IllegalArgumentException("Teacher name is required");
        t.setName(name.getText().trim());
        t.setMaxClassesPerDay(FormDialog.number(max, "Max classes per day"));
        editAvailability(t);
    }

    private void editAvailability(Teacher t) {
        JPanel grid = new JPanel(new GridLayout(TimeSlots.dayCount() + 1, TimeSlots.slotCount() + 1, 4, 4));
        grid.add(new JLabel(""));
        for (String s : TimeSlots.SLOTS) grid.add(new JLabel(s, SwingConstants.CENTER));
        JCheckBox[][] boxes = new JCheckBox[TimeSlots.dayCount()][TimeSlots.slotCount()];
        for (int d = 0; d < TimeSlots.dayCount(); d++) {
            grid.add(new JLabel(TimeSlots.DAYS[d]));
            for (int s = 0; s < TimeSlots.slotCount(); s++) {
                boxes[d][s] = new JCheckBox("", t.isAvailable(d, s));
                boxes[d][s].setHorizontalAlignment(SwingConstants.CENTER);
                grid.add(boxes[d][s]);
            }
        }
        int r = JOptionPane.showConfirmDialog(this, grid, "Availability of " + t.getName() + " (tick = free)", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (r != JOptionPane.OK_OPTION) return;
        for (int d = 0; d < TimeSlots.dayCount(); d++)
            for (int s = 0; s < TimeSlots.slotCount(); s++) t.setAvailable(d, s, boxes[d][s].isSelected());
    }

    private void onDelete() {
        Teacher t = shown.get(selectedRow());
        if (JOptionPane.showConfirmDialog(this, "Delete " + t.getName() + "?", "Confirm", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        data.getDepartment().removeTeacher(t);
    }

    private int selectedRow() {
        int r = table.getSelectedRow();
        if (r < 0) throw new IllegalStateException("Select a row first");
        return r;
    }

    private String search() { return searchField.getText().trim(); }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        topPanel = new javax.swing.JPanel();
        headingLabel = new javax.swing.JLabel();
        searchPanel = new javax.swing.JPanel();
        searchLabel = new javax.swing.JLabel();
        searchField = new javax.swing.JTextField();
        findBtnPanel = new javax.swing.JPanel();
        findBtn = new javax.swing.JButton();
        showAllBtnPanel = new javax.swing.JPanel();
        showAllBtn = new javax.swing.JButton();
        tableScroll = new javax.swing.JScrollPane();
        table = new javax.swing.JTable();
        buttonPanel = new javax.swing.JPanel();
        addBtnPanel = new javax.swing.JPanel();
        addBtn = new javax.swing.JButton();
        editBtnPanel = new javax.swing.JPanel();
        editBtn = new javax.swing.JButton();
        deleteBtnPanel = new javax.swing.JPanel();
        deleteBtn = new javax.swing.JButton();

        setBackground(new java.awt.Color(244, 246, 251));
        setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 12, 12, 12));
        setLayout(new java.awt.BorderLayout(8, 8));

        topPanel.setBackground(new java.awt.Color(244, 246, 251));
        topPanel.setLayout(new java.awt.BorderLayout());

        headingLabel.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        headingLabel.setForeground(new java.awt.Color(26, 35, 126));
        headingLabel.setText("Teachers");
        topPanel.add(headingLabel, java.awt.BorderLayout.WEST);

        searchPanel.setBackground(new java.awt.Color(244, 246, 251));
        searchPanel.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 8, 4));

        searchLabel.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        searchLabel.setForeground(new java.awt.Color(57, 73, 171));
        searchLabel.setText("Search");
        searchPanel.add(searchLabel);

        searchField.setColumns(16);
        searchField.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        searchField.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                searchFieldActionPerformed(evt);
            }
        });
        searchPanel.add(searchField);

        findBtnPanel.setBackground(new java.awt.Color(57, 73, 171));
        findBtnPanel.setLayout(new java.awt.BorderLayout());

        findBtn.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        findBtn.setForeground(new java.awt.Color(255, 255, 255));
        findBtn.setText("Find");
        findBtn.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 14, 8, 14));
        findBtn.setContentAreaFilled(false);
        findBtn.setFocusPainted(false);
        findBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                findBtnActionPerformed(evt);
            }
        });
        findBtnPanel.add(findBtn, java.awt.BorderLayout.CENTER);

        searchPanel.add(findBtnPanel);

        showAllBtnPanel.setBackground(new java.awt.Color(96, 125, 139));
        showAllBtnPanel.setLayout(new java.awt.BorderLayout());

        showAllBtn.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        showAllBtn.setForeground(new java.awt.Color(255, 255, 255));
        showAllBtn.setText("Show all");
        showAllBtn.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 14, 8, 14));
        showAllBtn.setContentAreaFilled(false);
        showAllBtn.setFocusPainted(false);
        showAllBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                showAllBtnActionPerformed(evt);
            }
        });
        showAllBtnPanel.add(showAllBtn, java.awt.BorderLayout.CENTER);

        searchPanel.add(showAllBtnPanel);

        topPanel.add(searchPanel, java.awt.BorderLayout.EAST);

        add(topPanel, java.awt.BorderLayout.NORTH);


        table.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        table.setRowHeight(28);
        tableScroll.setViewportView(table);

        add(tableScroll, java.awt.BorderLayout.CENTER);

        buttonPanel.setBackground(new java.awt.Color(244, 246, 251));
        buttonPanel.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 8, 4));

        addBtnPanel.setBackground(new java.awt.Color(46, 125, 50));
        addBtnPanel.setLayout(new java.awt.BorderLayout());

        addBtn.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        addBtn.setForeground(new java.awt.Color(255, 255, 255));
        addBtn.setText("Add");
        addBtn.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 14, 8, 14));
        addBtn.setContentAreaFilled(false);
        addBtn.setFocusPainted(false);
        addBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                addBtnActionPerformed(evt);
            }
        });
        addBtnPanel.add(addBtn, java.awt.BorderLayout.CENTER);

        buttonPanel.add(addBtnPanel);

        editBtnPanel.setBackground(new java.awt.Color(57, 73, 171));
        editBtnPanel.setLayout(new java.awt.BorderLayout());

        editBtn.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        editBtn.setForeground(new java.awt.Color(255, 255, 255));
        editBtn.setText("Edit");
        editBtn.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 14, 8, 14));
        editBtn.setContentAreaFilled(false);
        editBtn.setFocusPainted(false);
        editBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                editBtnActionPerformed(evt);
            }
        });
        editBtnPanel.add(editBtn, java.awt.BorderLayout.CENTER);

        buttonPanel.add(editBtnPanel);

        deleteBtnPanel.setBackground(new java.awt.Color(198, 40, 40));
        deleteBtnPanel.setLayout(new java.awt.BorderLayout());

        deleteBtn.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        deleteBtn.setForeground(new java.awt.Color(255, 255, 255));
        deleteBtn.setText("Delete");
        deleteBtn.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 14, 8, 14));
        deleteBtn.setContentAreaFilled(false);
        deleteBtn.setFocusPainted(false);
        deleteBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                deleteBtnActionPerformed(evt);
            }
        });
        deleteBtnPanel.add(deleteBtn, java.awt.BorderLayout.CENTER);

        buttonPanel.add(deleteBtnPanel);

        add(buttonPanel, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    private void findBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_findBtnActionPerformed
        refresh();
    }//GEN-LAST:event_findBtnActionPerformed

    private void searchFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_searchFieldActionPerformed
        refresh();
    }//GEN-LAST:event_searchFieldActionPerformed

    private void showAllBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_showAllBtnActionPerformed
        searchField.setText("");
        refresh();
    }//GEN-LAST:event_showAllBtnActionPerformed

    private void addBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_addBtnActionPerformed
        UiHelper.safely(this, frame, this::onAdd);
    }//GEN-LAST:event_addBtnActionPerformed

    private void editBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_editBtnActionPerformed
        UiHelper.safely(this, frame, this::onEdit);
    }//GEN-LAST:event_editBtnActionPerformed

    private void deleteBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_deleteBtnActionPerformed
        UiHelper.safely(this, frame, this::onDelete);
    }//GEN-LAST:event_deleteBtnActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton addBtn;
    private javax.swing.JPanel addBtnPanel;
    private javax.swing.JPanel buttonPanel;
    private javax.swing.JButton deleteBtn;
    private javax.swing.JPanel deleteBtnPanel;
    private javax.swing.JButton editBtn;
    private javax.swing.JPanel editBtnPanel;
    private javax.swing.JButton findBtn;
    private javax.swing.JPanel findBtnPanel;
    private javax.swing.JLabel headingLabel;
    private javax.swing.JTextField searchField;
    private javax.swing.JLabel searchLabel;
    private javax.swing.JPanel searchPanel;
    private javax.swing.JButton showAllBtn;
    private javax.swing.JPanel showAllBtnPanel;
    private javax.swing.JTable table;
    private javax.swing.JScrollPane tableScroll;
    private javax.swing.JPanel topPanel;
    // End of variables declaration//GEN-END:variables
}
