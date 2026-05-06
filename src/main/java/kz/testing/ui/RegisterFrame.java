package kz.testing.ui;

import kz.testing.model.Role;
import kz.testing.service.AuthService;

import javax.swing.*;
import java.awt.*;

/** Register UI: студент немесе оқытушы ретінде тіркелу. */
public class RegisterFrame extends JFrame {
    private final AuthService authService = new AuthService();
    private final JFrame parent;
    private final JTextField username = new JTextField(20);
    private final JTextField fullName = new JTextField(20);
    private final JPasswordField password = new JPasswordField(20);
    private final JPasswordField confirmPassword = new JPasswordField(20);
    private final JComboBox<Role> roleCombo = new JComboBox<>(new Role[]{Role.STUDENT, Role.TEACHER});

    public RegisterFrame(JFrame parent) {
        this.parent = parent;
        setTitle("Тіркелу");
        setSize(620, 420);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        getContentPane().setBackground(UIUtil.BG);
        build();
        UIUtil.center(this);
    }

    private void build() {
        setLayout(new BorderLayout());

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UIUtil.PRIMARY);
        header.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));
        JLabel title = new JLabel("Жаңа аккаунт құру");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        JLabel sub = new JLabel("Студент немесе оқытушы ретінде тіркеле аласыз");
        sub.setForeground(new Color(219, 234, 254));
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JPanel txt = new JPanel();
        txt.setOpaque(false);
        txt.setLayout(new BoxLayout(txt, BoxLayout.Y_AXIS));
        txt.add(title);
        txt.add(Box.createVerticalStrut(4));
        txt.add(sub);
        header.add(txt, BorderLayout.WEST);
        add(header, BorderLayout.NORTH);

        JPanel wrap = new JPanel(new GridLayout(1, 2, 16, 16));
        wrap.setBackground(UIUtil.BG);
        wrap.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        JPanel left = UIUtil.cardPanel();
        JTextArea help = new JTextArea(
                "Тіркеу ережелері:\n\n" +
                "• Логин бірегей болуы керек\n" +
                "• Құпия сөз кемінде 4 таңба\n" +
                "• Рөл ретінде Студент немесе Оқытушы таңдалады\n" +
                "• Әкімші аккаунтын тек админ құрады\n\n" +
                "Тіркелгеннен кейін сол аккаунтпен бірден жүйеге кіре аласыз."
        );
        help.setEditable(false);
        help.setLineWrap(true);
        help.setWrapStyleWord(true);
        help.setOpaque(false);
        help.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        left.add(help, BorderLayout.CENTER);

        JPanel right = UIUtil.cardPanel();
        JPanel form = UIUtil.formPanel();
        UIUtil.addRow(form, 0, "Рөл:", roleCombo);
        UIUtil.addRow(form, 1, "Логин:", username);
        UIUtil.addRow(form, 2, "Аты-жөні:", fullName);
        UIUtil.addRow(form, 3, "Құпия сөз:", password);
        UIUtil.addRow(form, 4, "Қайта енгізу:", confirmPassword);
        right.add(form, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.setOpaque(false);
        JButton back = new JButton("Артқа");
        JButton save = new JButton("Тіркелу");
        UIUtil.styleSecondaryButton(back);
        UIUtil.stylePrimaryButton(save);
        back.addActionListener(e -> {
            dispose();
            parent.setVisible(true);
        });
        save.addActionListener(e -> register());
        buttons.add(back);
        buttons.add(save);
        right.add(buttons, BorderLayout.SOUTH);

        wrap.add(left);
        wrap.add(right);
        add(wrap, BorderLayout.CENTER);
    }

    private void register() {
        try {
            String pass = new String(password.getPassword());
            String confirm = new String(confirmPassword.getPassword());
            if (!pass.equals(confirm)) {
                throw new IllegalArgumentException("Құпия сөздер сәйкес емес");
            }
            Role role = (Role) roleCombo.getSelectedItem();
            authService.registerUser(username.getText(), pass, fullName.getText(), role);
            JOptionPane.showMessageDialog(this, "Тіркеу сәтті өтті. Енді жүйеге кіріңіз.");
            dispose();
            parent.setVisible(true);
        } catch (Exception ex) {
            UIUtil.showError(this, ex);
        }
    }
}
