package clashfree;

import clashfree.ui.LoginFrame;
import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
        }
        AppData data = new AppData();
        data.load();
        Runtime.getRuntime().addShutdownHook(new Thread(data::close));
        SwingUtilities.invokeLater(() -> new LoginFrame(data).setVisible(true));
    }
}
