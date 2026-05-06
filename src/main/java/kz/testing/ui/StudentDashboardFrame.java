package kz.testing.ui;

import kz.testing.model.Result;
import kz.testing.model.Test;
import kz.testing.model.User;
import kz.testing.service.TestService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/** Student Dashboard: тест бастау және өз нәтижелерін көру. */
public class StudentDashboardFrame extends JFrame {
    private final User user;
    private final TestService testService = new TestService();
    private final DefaultListModel<Test> testListModel = new DefaultListModel<>();
    private final JList<Test> testList = new JList<>(testListModel);
    private final DefaultTableModel resultModel = UIUtil.model("ID", "Тест", "Балл", "%", "Күні");

    public StudentDashboardFrame(User user) {
        this.user = user;
        setTitle("Student Dashboard - " + user.getFullName());
        setSize(850, 520);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        build();
        refresh();
        UIUtil.center(this);
    }

    private void build() {
        JLabel hello = new JLabel("Қош келдіңіз, " + user.getFullName(), SwingConstants.CENTER);
        hello.setFont(hello.getFont().deriveFont(Font.BOLD, 18f));

        JButton start = new JButton("Тестті бастау");
        JButton refresh = new JButton("Жаңарту");
        JButton logout = new JButton("Шығу");
        start.addActionListener(e -> startTest());
        refresh.addActionListener(e -> refresh());
        logout.addActionListener(e -> { dispose(); new LoginFrame().setVisible(true); });

        JPanel left = new JPanel(new BorderLayout(8, 8));
        left.setBorder(BorderFactory.createTitledBorder("Қолжетімді тесттер"));
        left.add(new JScrollPane(testList), BorderLayout.CENTER);
        JPanel btns = new JPanel(); btns.add(start); btns.add(refresh); btns.add(logout);
        left.add(btns, BorderLayout.SOUTH);

        JTable results = new JTable(resultModel);
        JPanel right = new JPanel(new BorderLayout());
        right.setBorder(BorderFactory.createTitledBorder("Менің нәтижелерім"));
        right.add(new JScrollPane(results), BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, left, right);
        split.setDividerLocation(330);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Тесттер және нәтижелер", split);
        tabs.addTab("Профиль", new ProfilePanel(user));

        add(hello, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
    }

    private void refresh() {
        try {
            testListModel.clear();
            for (Test t : testService.availableTestsForStudent(user.getId())) testListModel.addElement(t);
            resultModel.setRowCount(0);
            for (Result r : testService.studentResults(user.getId())) {
                resultModel.addRow(new Object[]{r.getId(), r.getTestTitle(), r.getScore()+"/"+r.getTotal(), String.format("%.1f", r.getPercentage()), r.getFinishedAt()});
            }
        } catch (Exception e) { UIUtil.showError(this, e); }
    }

    private void startTest() {
        Test selected = testList.getSelectedValue();
        if (selected == null) { JOptionPane.showMessageDialog(this, "Тест таңдаңыз"); return; }
        new TestFrame(user, selected, this::refresh).setVisible(true);
    }
}
