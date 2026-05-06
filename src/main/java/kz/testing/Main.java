package kz.testing;

import kz.testing.dao.Database;
import kz.testing.ui.LoginFrame;
import kz.testing.ui.UIUtil;

import javax.swing.*;

/** Қосымшаның кіру нүктесі. */
public class Main {
    public static void main(String[] args) {
        Database.initialize();
        SwingUtilities.invokeLater(() -> {
            UIUtil.setLookAndFeel();
            new LoginFrame().setVisible(true);
        });
    }
}
