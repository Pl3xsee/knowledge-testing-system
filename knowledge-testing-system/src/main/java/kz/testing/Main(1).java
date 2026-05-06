package kz.testing;
import kz.testing.dao.Database; import kz.testing.ui.*; import javax.swing.*;
public class Main {
    public static void main(String[] args){
        Database.initialize();
        SwingUtilities.invokeLater(()->{UIUtil.setLookAndFeel();new LoginFrame().setVisible(true);});
    }
}
