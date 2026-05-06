package kz.testing.ui;

import kz.testing.model.Role;
import kz.testing.model.User;
import kz.testing.service.AuthService;

import javax.swing.*;
import java.awt.*;

/** Login UI: барлық рөлдер үшін ортақ кіру терезесі. */
public class LoginFrame extends JFrame {
    private final AuthService authService = new AuthService();
    private final JTextField usernameField = new JTextField(20);
    private final JPasswordField passwordField = new JPasswordField(20);

    public LoginFrame() {
        setTitle("Білімді тестілеу жүйесі - Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(820, 460);
        getContentPane().setBackground(UIUtil.BG);
        build();
        UIUtil.center(this);
    }

    private void build() {
        setLayout(new BorderLayout());

        JPanel content = new JPanel(new GridLayout(1, 2, 18, 18));
        content.setBackground(UIUtil.BG);
        content.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        JPanel infoPanel = new JPanel(new BorderLayout());
        infoPanel.setBackground(UIUtil.PRIMARY);
        infoPanel.setBorder(BorderFactory.createEmptyBorder(26, 26, 26, 26));
        JLabel title = new JLabel("Білімді тестілеу жүйесі");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        JTextArea desc = new JTextArea(
                "Мүмкіндіктер:\n\n" +
                "• Студент — тест тапсырады, нәтижесін көреді\n" +
                "• Оқытушы — тест құрады, сұрақ енгізеді\n" +
                "• Әкімші — барлық жүйені басқарады\n\n" +
                "Сетевой режим:\n" +
                "екі компьютер бір ортақ SQLite файлына қосыла алады"
        );
        desc.setEditable(false);
        desc.setLineWrap(true);
        desc.setWrapStyleWord(true);
        desc.setOpaque(false);
        desc.setForeground(new Color(219, 234, 254));
        desc.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        infoPanel.add(title, BorderLayout.NORTH);
        infoPanel.add(desc, BorderLayout.CENTER);

        JPanel loginCard = UIUtil.cardPanel();
        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.add(UIUtil.createTitle("Жүйеге кіру"));
        top.add(Box.createVerticalStrut(6));
        top.add(UIUtil.createMutedLabel("Логин мен құпия сөзді енгізіңіз немесе жаңа аккаунт тіркеңіз."));
        loginCard.add(top, BorderLayout.NORTH);

        JPanel panel = UIUtil.formPanel();
        UIUtil.addRow(panel, 0, "Логин:", usernameField);
        UIUtil.addRow(panel, 1, "Құпия сөз:", passwordField);
        loginCard.add(panel, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.setOpaque(false);
        JButton loginBtn = new JButton("Кіру");
        JButton registerBtn = new JButton("Тіркелу (Student/Teacher)");
        UIUtil.styleSecondaryButton(registerBtn);
        UIUtil.stylePrimaryButton(loginBtn);
        loginBtn.addActionListener(e -> login());
        registerBtn.addActionListener(e -> {
            setVisible(false);
            new RegisterFrame(this).setVisible(true);
        });
        buttons.add(registerBtn);
        buttons.add(loginBtn);
        loginCard.add(buttons, BorderLayout.SOUTH);

        content.add(infoPanel);
        content.add(loginCard);
        add(content, BorderLayout.CENTER);
    }

    private void login() {
        try {
            User user = authService.login(usernameField.getText(), new String(passwordField.getPassword()));
            dispose();
            if (user.getRole() == Role.STUDENT) new StudentDashboardFrame(user).setVisible(true);
            else if (user.getRole() == Role.TEACHER) new TeacherDashboardFrame(user).setVisible(true);
            else new AdminDashboardFrame(user).setVisible(true);
        } catch (Exception ex) {
            UIUtil.showError(this, ex);
        }
    }
}
