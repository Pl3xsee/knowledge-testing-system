package kz.testing.ui;

import kz.testing.model.Role;
import kz.testing.model.User;
import kz.testing.service.TestService;
import kz.testing.service.UserService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/** Admin Dashboard: пайдаланушылар CRUD, рөл тағайындау, жүйе статистикасы. */
public class AdminDashboardFrame extends JFrame {
    private final User admin;
    private final UserService userService = new UserService();
    private final TestService testService = new TestService();
    private final DefaultTableModel usersModel = UIUtil.model("ID", "Логин", "Аты-жөні", "Рөл");
    private final JTable usersTable = new JTable(usersModel);
    private final JLabel stats = new JLabel();

    public AdminDashboardFrame(User admin) {
        this.admin = admin;
        setTitle("Admin Dashboard - " + admin.getFullName());
        setSize(900, 560);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        build();
        refresh();
        UIUtil.center(this);
    }

    private void build() {
        JPanel top = new JPanel(new BorderLayout());
        stats.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        top.add(stats, BorderLayout.CENTER);

        JPanel buttons = new JPanel();
        JButton add = new JButton("Қосу");
        JButton edit = new JButton("Өзгерту");
        JButton pass = new JButton("Пароль өзгерту");
        JButton del = new JButton("Өшіру");
        JButton ref = new JButton("Жаңарту");
        JButton logout = new JButton("Шығу");
        add.addActionListener(e -> addUser()); edit.addActionListener(e -> editUser());
        pass.addActionListener(e -> changePassword()); del.addActionListener(e -> deleteUser());
        ref.addActionListener(e -> refresh()); logout.addActionListener(e -> { dispose(); new LoginFrame().setVisible(true); });
        for (JButton b : new JButton[]{add, edit, pass, del, ref, logout}) buttons.add(b);

        JPanel center = new JPanel(new BorderLayout());
        center.setBorder(BorderFactory.createTitledBorder("Пайдаланушылар"));
        center.add(new JScrollPane(usersTable), BorderLayout.CENTER);
        center.add(buttons, BorderLayout.SOUTH);
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Пайдаланушылар", center);
        tabs.addTab("Профиль", new ProfilePanel(admin));

        add(top, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
    }

    private void refresh() {
        try {
            usersModel.setRowCount(0);
            List<User> users = userService.allUsers();
            for (User u : users) usersModel.addRow(new Object[]{u.getId(), u.getUsername(), u.getFullName(), u.getRole().name()});
            stats.setText("Жүйе: пайдаланушылар=" + users.size() + ", тесттер=" + testService.allTests().size() + ", нәтижелер=" + testService.allResults().size());
        } catch (Exception e) { UIUtil.showError(this, e); }
    }

    private Integer selectedId() {
        int row = usersTable.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Жол таңдаңыз"); return null; }
        return (Integer) usersModel.getValueAt(row, 0);
    }

    private void addUser() {
        UserForm form = new UserForm(true);
        if (form.show(this, "Пайдаланушы қосу")) {
            try { userService.createUser(form.username.getText(), new String(form.password.getPassword()), form.fullName.getText(), (Role) form.role.getSelectedItem()); refresh(); }
            catch (Exception e) { UIUtil.showError(this, e); }
        }
    }

    private void editUser() {
        int row = usersTable.getSelectedRow();
        Integer id = selectedId(); if (id == null) return;
        UserForm form = new UserForm(false);
        form.username.setText((String) usersModel.getValueAt(row, 1));
        form.fullName.setText((String) usersModel.getValueAt(row, 2));
        form.role.setSelectedItem(Role.valueOf((String) usersModel.getValueAt(row, 3)));
        if (form.show(this, "Пайдаланушы өзгерту")) {
            try { userService.updateUser(id, form.username.getText(), form.fullName.getText(), (Role) form.role.getSelectedItem()); refresh(); }
            catch (Exception e) { UIUtil.showError(this, e); }
        }
    }

    private void changePassword() {
        Integer id = selectedId(); if (id == null) return;
        JPasswordField pf = new JPasswordField();
        if (JOptionPane.showConfirmDialog(this, pf, "Жаңа пароль", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try { userService.changePassword(id, new String(pf.getPassword())); JOptionPane.showMessageDialog(this, "Пароль өзгерді"); }
            catch (Exception e) { UIUtil.showError(this, e); }
        }
    }

    private void deleteUser() {
        Integer id = selectedId(); if (id == null) return;
        if (id == admin.getId()) { JOptionPane.showMessageDialog(this, "Өзіңізді өшіруге болмайды"); return; }
        if (JOptionPane.showConfirmDialog(this, "Пайдаланушыны өшіру керек пе?", "Растау", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            try { userService.deleteUser(id); refresh(); } catch (Exception e) { UIUtil.showError(this, e); }
        }
    }

    private static class UserForm {
        JTextField username = new JTextField();
        JTextField fullName = new JTextField();
        JPasswordField password = new JPasswordField();
        JComboBox<Role> role = new JComboBox<>(Role.values());
        JPanel panel = new JPanel(new GridLayout(0,1));
        UserForm(boolean includePassword) {
            panel.add(new JLabel("Логин:")); panel.add(username);
            panel.add(new JLabel("Аты-жөні:")); panel.add(fullName);
            if (includePassword) { panel.add(new JLabel("Құпия сөз:")); panel.add(password); }
            panel.add(new JLabel("Рөл:")); panel.add(role);
        }
        boolean show(Component parent, String title) {
            return JOptionPane.showConfirmDialog(parent, panel, title, JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION;
        }
    }
}
