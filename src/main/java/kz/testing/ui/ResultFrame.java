package kz.testing.ui;

import javax.swing.*;
import java.awt.*;

/** Result UI: тест біткеннен кейін нәтиже көрсету. */
public class ResultFrame extends JFrame {
    public ResultFrame(int score, int total, double percentage) {
        setTitle("Нәтиже");
        setSize(360, 220);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        JLabel label = new JLabel("Нәтиже: " + score + " / " + total + " (" + String.format("%.1f", percentage) + "%)", SwingConstants.CENTER);
        label.setFont(label.getFont().deriveFont(Font.BOLD, 20f));
        JButton ok = new JButton("Жабу");
        ok.addActionListener(e -> dispose());
        add(label, BorderLayout.CENTER);
        add(ok, BorderLayout.SOUTH);
        UIUtil.center(this);
    }
}
