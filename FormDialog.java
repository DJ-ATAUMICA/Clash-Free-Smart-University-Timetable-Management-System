package clashfree.ui;

import javax.swing.*;
import java.awt.*;

public class FormDialog {
    private JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));
    private String title;

    public FormDialog(String title) { this.title = title; }

    public JTextField addText(String label, String value) {
        JTextField f = new JTextField(value, 18);
        panel.add(new JLabel(label));
        panel.add(f);
        return f;
    }

    public <T> JComboBox<T> addChoice(String label, T[] items, T selected) {
        JComboBox<T> box = new JComboBox<>(items);
        if (selected != null) box.setSelectedItem(selected);
        panel.add(new JLabel(label));
        panel.add(box);
        return box;
    }

    public boolean show(Component parent) {
        int r = JOptionPane.showConfirmDialog(parent, panel, title, JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        return r == JOptionPane.OK_OPTION;
    }

    public static int number(JTextField f, String what) {
        try {
            return Integer.parseInt(f.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(what + " must be a whole number");
        }
    }
}
