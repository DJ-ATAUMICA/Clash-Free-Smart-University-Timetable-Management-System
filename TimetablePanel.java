package clashfree.ui;

import clashfree.AppData;
import clashfree.logic.QualityScore;
import clashfree.logic.Scheduler;
import clashfree.model.*;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class TimetablePanel extends javax.swing.JPanel implements Refreshable {
    private AppData data;
    private MainFrame frame;
    private DefaultTableModel model;
    private TimetableEntry[][] shownGrid;

    public TimetablePanel(MainFrame frame, AppData data, boolean canEdit) {
        this.frame = frame;
        this.data = data;
        initComponents();

        String[] cols = new String[TimeSlots.slotCount() + 1];
        cols[0] = "Day";
        for (int s = 0; s < TimeSlots.slotCount(); s++) cols[s + 1] = TimeSlots.SLOTS[s];
        model = UiHelper.readOnlyModel(cols);
        grid.setModel(model);
        UiHelper.styleHeader(grid);
        grid.setDefaultRenderer(Object.class, new ClassCellRenderer());
        grid.getColumnModel().getColumn(0).setPreferredWidth(90);
        grid.getSelectionModel().addListSelectionListener(e -> showSelected());
        grid.getColumnModel().getSelectionModel().addListSelectionListener(e -> showSelected());

        actionPanel.setVisible(canEdit);
        refresh();
    }

    @Override
    public void refresh() {
        Section current = (Section) sectionBox.getSelectedItem();
        sectionBox.removeAllItems();
        for (Section s : data.getDepartment().getSections()) sectionBox.addItem(s);
        if (current != null) sectionBox.setSelectedItem(current);
        showGrid();
        scoreLabel.setText(new QualityScore(data.getDepartment()).report());
    }

    private void showGrid() {
        if (model == null) return;
        model.setRowCount(0);
        Section s = (Section) sectionBox.getSelectedItem();
        if (s == null) return;
        shownGrid = data.getDepartment().getTimetable().gridFor(s);
        for (int d = 0; d < TimeSlots.dayCount(); d++) {
            Object[] row = new Object[TimeSlots.slotCount() + 1];
            row[0] = TimeSlots.DAYS[d];
            for (int sl = 0; sl < TimeSlots.slotCount(); sl++) {
                TimetableEntry e = shownGrid[d][sl];
                row[sl + 1] = e == null ? "" : "<html><center><b>" + e.getCourse().getCode() + "</b><br>" + e.getRoom().getName() + "<br>" + e.getTeacher().getName() + "</center></html>";
            }
            model.addRow(row);
        }
    }

    private TimetableEntry selectedEntry() {
        Section s = (Section) sectionBox.getSelectedItem();
        int r = grid.getSelectedRow(), c = grid.getSelectedColumn();
        if (s == null || r < 0 || c < 1) return null;
        return data.getDepartment().getTimetable().entryAt(s, r, c - 1);
    }

    private void showSelected() {
        TimetableEntry e = selectedEntry();
        if (e != null) details.setText(e.toString());
    }

    private void generate() {
        Scheduler sch = new Scheduler(data.getDepartment());
        boolean ok = sch.generate();
        frame.refreshAll();
        if (ok) {
            details.setText("Timetable generated in " + sch.getSteps() + " steps with no clashes.\n" + new QualityScore(data.getDepartment()).report());
        } else {
            StringBuilder sb = new StringBuilder("Could not place every class. Unscheduled courses:\n");
            for (Course c : sch.unscheduledCourses()) sb.append("  ").append(c).append(" (").append(c.getSection()).append(")\n");
            sb.append("Try adding rooms, freeing teacher slots or reducing courses.");
            details.setText(sb.toString());
        }
    }

    private void placeManually() {
        Department d = data.getDepartment();
        if (d.getCourses().isEmpty() || d.getRooms().isEmpty()) throw new IllegalStateException("Add courses and rooms first");
        FormDialog f = new FormDialog("Place a class");
        JComboBox<Course> course = f.addChoice("Course", d.getCourses().toArray(new Course[0]), null);
        JComboBox<Room> room = f.addChoice("Room", d.getRooms().toArray(new Room[0]), null);
        JComboBox<String> day = f.addChoice("Day", TimeSlots.DAYS, null);
        JComboBox<String> slot = f.addChoice("Start slot", TimeSlots.SLOTS, null);
        if (!f.show(this)) return;
        Course c = (Course) course.getSelectedItem();
        String reason = d.getTimetable().conflictReason(c, (Room) room.getSelectedItem(), day.getSelectedIndex(), slot.getSelectedIndex());
        if (reason != null) {
            JOptionPane.showMessageDialog(this, reason, "Clash detected", JOptionPane.WARNING_MESSAGE);
            return;
        }
        TimetableEntry e = d.getTimetable().place(c, (Room) room.getSelectedItem(), day.getSelectedIndex(), slot.getSelectedIndex());
        sectionBox.setSelectedItem(c.getSection());
        frame.refreshAll();
        details.setText("Placed: " + e);
    }

    private void removeSelected() {
        TimetableEntry e = selectedEntry();
        if (e == null) throw new IllegalStateException("Click a class in the grid first");
        data.getDepartment().getTimetable().remove(e);
        frame.refreshAll();
        details.setText("Removed: " + e);
    }

    public static String textFor(Department d, Section s) {
        StringBuilder sb = new StringBuilder();
        TimetableEntry[][] g = d.getTimetable().gridFor(s);
        for (int day = 0; day < TimeSlots.dayCount(); day++) {
            sb.append(String.format("%-10s", TimeSlots.DAYS[day]));
            for (int sl = 0; sl < TimeSlots.slotCount(); sl++) sb.append(String.format("%-12s", g[day][sl] == null ? "-" : g[day][sl].getCourse().getCode()));
            sb.append('\n');
        }
        return sb.toString();
    }

    private class ClassCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected, boolean focus, int row, int column) {
            JLabel cell = (JLabel) super.getTableCellRendererComponent(table, value, false, false, row, column);
            cell.setHorizontalAlignment(SwingConstants.CENTER);
            cell.setForeground(UiHelper.TEXT);
            cell.setFont(table.getFont());
            TimetableEntry e = column > 0 && shownGrid != null ? shownGrid[row][column - 1] : null;
            if (column == 0) {
                cell.setBackground(UiHelper.SELECTED);
                cell.setFont(table.getFont().deriveFont(Font.BOLD));
            } else if (e == null) {
                cell.setBackground(Color.WHITE);
            } else if (e.getCourse().getKind().equals("Lab")) {
                cell.setBackground(UiHelper.LAB);
            } else {
                cell.setBackground(UiHelper.THEORY);
            }
            if (selected && table.getSelectedColumn() == column && column > 0) cell.setBackground(cell.getBackground().darker());
            return cell;
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        topPanel = new javax.swing.JPanel();
        sectionPanel = new javax.swing.JPanel();
        sectionLabel = new javax.swing.JLabel();
        sectionBox = new javax.swing.JComboBox<>();
        actionPanel = new javax.swing.JPanel();
        generateBtnPanel = new javax.swing.JPanel();
        generateBtn = new javax.swing.JButton();
        placeBtnPanel = new javax.swing.JPanel();
        placeBtn = new javax.swing.JButton();
        removeBtnPanel = new javax.swing.JPanel();
        removeBtn = new javax.swing.JButton();
        clearBtnPanel = new javax.swing.JPanel();
        clearBtn = new javax.swing.JButton();
        gridScroll = new javax.swing.JScrollPane();
        grid = new javax.swing.JTable();
        bottomPanel = new javax.swing.JPanel();
        scoreLabel = new javax.swing.JLabel();
        detailsScroll = new javax.swing.JScrollPane();
        details = new javax.swing.JTextArea();

        setBackground(new java.awt.Color(244, 246, 251));
        setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 12, 12, 12));
        setLayout(new java.awt.BorderLayout(8, 8));

        topPanel.setBackground(new java.awt.Color(244, 246, 251));
        topPanel.setLayout(new java.awt.BorderLayout());

        sectionPanel.setBackground(new java.awt.Color(244, 246, 251));
        sectionPanel.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 4));

        sectionLabel.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        sectionLabel.setForeground(new java.awt.Color(26, 35, 126));
        sectionLabel.setText("Section");
        sectionPanel.add(sectionLabel);

        sectionBox.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        sectionBox.setPreferredSize(new java.awt.Dimension(150, 30));
        sectionBox.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                sectionBoxActionPerformed(evt);
            }
        });
        sectionPanel.add(sectionBox);

        topPanel.add(sectionPanel, java.awt.BorderLayout.WEST);

        actionPanel.setBackground(new java.awt.Color(244, 246, 251));
        actionPanel.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 8, 4));

        generateBtnPanel.setBackground(new java.awt.Color(57, 73, 171));
        generateBtnPanel.setLayout(new java.awt.BorderLayout());

        generateBtn.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        generateBtn.setForeground(new java.awt.Color(255, 255, 255));
        generateBtn.setText("Generate timetable");
        generateBtn.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 14, 8, 14));
        generateBtn.setContentAreaFilled(false);
        generateBtn.setFocusPainted(false);
        generateBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                generateBtnActionPerformed(evt);
            }
        });
        generateBtnPanel.add(generateBtn, java.awt.BorderLayout.CENTER);

        actionPanel.add(generateBtnPanel);

        placeBtnPanel.setBackground(new java.awt.Color(0, 137, 123));
        placeBtnPanel.setLayout(new java.awt.BorderLayout());

        placeBtn.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        placeBtn.setForeground(new java.awt.Color(255, 255, 255));
        placeBtn.setText("Place class manually");
        placeBtn.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 14, 8, 14));
        placeBtn.setContentAreaFilled(false);
        placeBtn.setFocusPainted(false);
        placeBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                placeBtnActionPerformed(evt);
            }
        });
        placeBtnPanel.add(placeBtn, java.awt.BorderLayout.CENTER);

        actionPanel.add(placeBtnPanel);

        removeBtnPanel.setBackground(new java.awt.Color(239, 108, 0));
        removeBtnPanel.setLayout(new java.awt.BorderLayout());

        removeBtn.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        removeBtn.setForeground(new java.awt.Color(255, 255, 255));
        removeBtn.setText("Remove selected class");
        removeBtn.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 14, 8, 14));
        removeBtn.setContentAreaFilled(false);
        removeBtn.setFocusPainted(false);
        removeBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                removeBtnActionPerformed(evt);
            }
        });
        removeBtnPanel.add(removeBtn, java.awt.BorderLayout.CENTER);

        actionPanel.add(removeBtnPanel);

        clearBtnPanel.setBackground(new java.awt.Color(198, 40, 40));
        clearBtnPanel.setLayout(new java.awt.BorderLayout());

        clearBtn.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        clearBtn.setForeground(new java.awt.Color(255, 255, 255));
        clearBtn.setText("Clear timetable");
        clearBtn.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 14, 8, 14));
        clearBtn.setContentAreaFilled(false);
        clearBtn.setFocusPainted(false);
        clearBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                clearBtnActionPerformed(evt);
            }
        });
        clearBtnPanel.add(clearBtn, java.awt.BorderLayout.CENTER);

        actionPanel.add(clearBtnPanel);

        topPanel.add(actionPanel, java.awt.BorderLayout.EAST);

        add(topPanel, java.awt.BorderLayout.NORTH);


        grid.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        grid.setCellSelectionEnabled(true);
        grid.setRowHeight(60);
        gridScroll.setViewportView(grid);

        add(gridScroll, java.awt.BorderLayout.CENTER);

        bottomPanel.setBackground(new java.awt.Color(244, 246, 251));
        bottomPanel.setLayout(new java.awt.BorderLayout(0, 6));

        scoreLabel.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        scoreLabel.setForeground(new java.awt.Color(26, 35, 126));
        scoreLabel.setText("Quality score");
        bottomPanel.add(scoreLabel, java.awt.BorderLayout.NORTH);


        details.setEditable(false);
        details.setColumns(40);
        details.setFont(new java.awt.Font("Monospaced", 0, 12)); // NOI18N
        details.setRows(4);
        detailsScroll.setViewportView(details);

        bottomPanel.add(detailsScroll, java.awt.BorderLayout.CENTER);

        add(bottomPanel, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    private void sectionBoxActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_sectionBoxActionPerformed
        showGrid();
    }//GEN-LAST:event_sectionBoxActionPerformed

    private void generateBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_generateBtnActionPerformed
        generate();
    }//GEN-LAST:event_generateBtnActionPerformed

    private void placeBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_placeBtnActionPerformed
        try {
            placeManually();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Not allowed", JOptionPane.WARNING_MESSAGE);
        }
    }//GEN-LAST:event_placeBtnActionPerformed

    private void removeBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_removeBtnActionPerformed
        try {
            removeSelected();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Not allowed", JOptionPane.WARNING_MESSAGE);
        }
    }//GEN-LAST:event_removeBtnActionPerformed

    private void clearBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_clearBtnActionPerformed
        data.getDepartment().getTimetable().clear();
        frame.refreshAll();
    }//GEN-LAST:event_clearBtnActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel actionPanel;
    private javax.swing.JPanel bottomPanel;
    private javax.swing.JButton clearBtn;
    private javax.swing.JPanel clearBtnPanel;
    private javax.swing.JTextArea details;
    private javax.swing.JScrollPane detailsScroll;
    private javax.swing.JButton generateBtn;
    private javax.swing.JPanel generateBtnPanel;
    private javax.swing.JTable grid;
    private javax.swing.JScrollPane gridScroll;
    private javax.swing.JButton placeBtn;
    private javax.swing.JPanel placeBtnPanel;
    private javax.swing.JButton removeBtn;
    private javax.swing.JPanel removeBtnPanel;
    private javax.swing.JLabel scoreLabel;
    private javax.swing.JComboBox<clashfree.model.Section> sectionBox;
    private javax.swing.JLabel sectionLabel;
    private javax.swing.JPanel sectionPanel;
    private javax.swing.JPanel topPanel;
    // End of variables declaration//GEN-END:variables
}
