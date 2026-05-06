package kz.testing.ui;

import kz.testing.model.Group;
import kz.testing.model.Question;
import kz.testing.model.Result;
import kz.testing.model.Test;
import kz.testing.model.User;
import kz.testing.service.GroupService;
import kz.testing.service.TestService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;

/**
 * Teacher Dashboard:
 * - тест құру/өзгерту/өшіру;
 * - сұрақ қосу/өзгерту/өшіру;
 * - топтар мен студенттерді басқару;
 * - тестті топқа немесе жеке студентке тағайындау;
 * - нәтижелерді қарау.
 */
public class TeacherDashboardFrame extends JFrame {
    private final User teacher;
    private final TestService testService = new TestService();
    private final GroupService groupService = new GroupService();

    private final DefaultListModel<Test> testsModel = new DefaultListModel<>();
    private final JList<Test> tests = new JList<>(testsModel);

    private final DefaultTableModel questionsModel = UIUtil.model("ID", "Сұрақ", "A", "B", "C", "D", "Дұрыс");
    private final JTable questionsTable = new JTable(questionsModel);

    private final DefaultListModel<Group> groupsModel = new DefaultListModel<>();
    private final JList<Group> groupsList = new JList<>(groupsModel);

    private final DefaultTableModel groupStudentsModel = UIUtil.model("ID", "Аты-жөні", "Логин");
    private final JTable groupStudentsTable = new JTable(groupStudentsModel);

    private final DefaultTableModel resultsModel = UIUtil.model("ID", "Студент", "Логин", "Группа", "Тест", "Балл", "%", "Күні");
    private final JTextField resultsSearch = new JTextField(24);
    private final JComboBox<Group> assignGroupCombo = new JComboBox<>();
    private final JComboBox<Group> assignStudentGroupCombo = new JComboBox<>();
    private final JTextField groupStudentSearch = new JTextField(20);
    private final JTextField assignStudentSearch = new JTextField(20);
    private final DefaultTableModel assignStudentsModel = UIUtil.model("ID", "Аты-жөні", "Логин");
    private final JTable assignStudentsTable = new JTable(assignStudentsModel);

    private List<Question> currentQuestions = new ArrayList<>();
    private List<User> currentGroupStudents = new ArrayList<>();
    private List<User> currentAssignStudents = new ArrayList<>();
    private List<Result> currentResults = new ArrayList<>();

    public TeacherDashboardFrame(User teacher) {
        this.teacher = teacher;
        setTitle("Teacher Dashboard - " + teacher.getFullName());
        setSize(1160, 680);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        getContentPane().setBackground(UIUtil.BG);
        build();
        refresh();
        UIUtil.center(this);
    }

    private void build() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UIUtil.PRIMARY);
        header.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
        JLabel title = new JLabel("Оқытушы панелі: " + teacher.getFullName());
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        JLabel subtitle = new JLabel("Тесттер, сұрақтар, топтар және тағайындаулар");
        subtitle.setForeground(new Color(219, 234, 254));
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        JPanel titleBox = new JPanel();
        titleBox.setOpaque(false);
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        titleBox.add(title);
        titleBox.add(subtitle);
        JButton logout = new JButton("Шығу");
        UIUtil.styleSecondaryButton(logout);
        logout.addActionListener(e -> { dispose(); new LoginFrame().setVisible(true); });
        header.add(titleBox, BorderLayout.WEST);
        header.add(logout, BorderLayout.EAST);

        JPanel left = new JPanel(new BorderLayout(8, 8));
        left.setBorder(BorderFactory.createTitledBorder("Менің тесттерім"));
        left.setBackground(UIUtil.BG);
        tests.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) refreshQuestions();
        });
        left.add(new JScrollPane(tests), BorderLayout.CENTER);

        JPanel buttons = new JPanel(new GridLayout(0,1,5,5));
        buttons.setOpaque(false);
        JButton create = new JButton("Тест құру");
        JButton edit = new JButton("Тестті өзгерту");
        JButton delete = new JButton("Тест өшіру");
        JButton refresh = new JButton("Жаңарту");
        for (JButton b : new JButton[]{create, edit, delete, refresh}) UIUtil.styleSecondaryButton(b);
        UIUtil.stylePrimaryButton(create);
        create.addActionListener(e -> createTest());
        edit.addActionListener(e -> editTest());
        delete.addActionListener(e -> deleteTest());
        refresh.addActionListener(e -> refresh());
        buttons.add(create); buttons.add(edit); buttons.add(delete); buttons.add(refresh);
        left.add(buttons, BorderLayout.SOUTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Сұрақтар", buildQuestionsTab());
        tabs.addTab("Топтар және оқушылар", buildGroupsTab());
        tabs.addTab("Тест тағайындау", buildAssignmentsTab());
        tabs.addTab("Нәтижелер", buildResultsTab());
        tabs.addTab("Профиль", new ProfilePanel(teacher));

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, left, tabs);
        split.setDividerLocation(330);

        add(header, BorderLayout.NORTH);
        add(split, BorderLayout.CENTER);
    }

    private JPanel buildQuestionsTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(UIUtil.BG);
        panel.setBorder(BorderFactory.createEmptyBorder(8,8,8,8));
        questionsTable.setRowHeight(28);
        panel.add(new JScrollPane(questionsTable), BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.setOpaque(false);
        JButton add = new JButton("Сұрақ қосу");
        JButton edit = new JButton("Сұрақты өзгерту");
        JButton del = new JButton("Сұрақты өшіру");
        UIUtil.stylePrimaryButton(add);
        UIUtil.styleSecondaryButton(edit);
        UIUtil.styleSecondaryButton(del);
        add.addActionListener(e -> addQuestion());
        edit.addActionListener(e -> editQuestion());
        del.addActionListener(e -> deleteQuestion());
        buttons.add(add); buttons.add(edit); buttons.add(del);
        panel.add(buttons, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildGroupsTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(UIUtil.BG);
        panel.setBorder(BorderFactory.createEmptyBorder(8,8,8,8));

        groupsList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) refreshGroupStudents();
        });

        JPanel left = new JPanel(new BorderLayout());
        left.setBackground(UIUtil.BG);
        left.setBorder(BorderFactory.createTitledBorder("Топтар"));
        left.add(new JScrollPane(groupsList), BorderLayout.CENTER);

        JPanel groupBtns = new JPanel(new GridLayout(0, 1, 5, 5));
        groupBtns.setOpaque(false);
        JButton createGroup = new JButton("Топ құру");
        JButton editGroup = new JButton("Топты өзгерту");
        JButton delGroup = new JButton("Топты өшіру");
        UIUtil.stylePrimaryButton(createGroup);
        UIUtil.styleSecondaryButton(editGroup);
        UIUtil.styleSecondaryButton(delGroup);
        createGroup.addActionListener(e -> createGroup());
        editGroup.addActionListener(e -> editGroup());
        delGroup.addActionListener(e -> deleteGroup());
        groupBtns.add(createGroup); groupBtns.add(editGroup); groupBtns.add(delGroup);
        left.add(groupBtns, BorderLayout.SOUTH);

        JPanel right = new JPanel(new BorderLayout());
        right.setBackground(UIUtil.BG);
        right.setBorder(BorderFactory.createTitledBorder("Топтағы оқушылар"));
        groupStudentsTable.setRowHeight(28);
        JPanel searchPanel = new JPanel(new BorderLayout(6, 6));
        searchPanel.setOpaque(false);
        searchPanel.add(new JLabel("Іздеу (аты-жөні немесе логин):"), BorderLayout.WEST);
        searchPanel.add(groupStudentSearch, BorderLayout.CENTER);
        groupStudentSearch.getDocument().addDocumentListener(new SimpleDocumentListener(this::applyGroupStudentSearch));
        right.add(searchPanel, BorderLayout.NORTH);
        right.add(new JScrollPane(groupStudentsTable), BorderLayout.CENTER);

        JPanel studentBtns = new JPanel(new FlowLayout(FlowLayout.LEFT));
        studentBtns.setOpaque(false);
        JButton addStudent = new JButton("Оқушы қосу");
        JButton removeStudent = new JButton("Оқушыны топтан шығару");
        UIUtil.stylePrimaryButton(addStudent);
        UIUtil.styleSecondaryButton(removeStudent);
        addStudent.addActionListener(e -> addStudentToGroup());
        removeStudent.addActionListener(e -> removeStudentFromGroup());
        studentBtns.add(addStudent); studentBtns.add(removeStudent);
        right.add(studentBtns, BorderLayout.SOUTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, left, right);
        split.setDividerLocation(310);
        panel.add(split, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildAssignmentsTab() {
        JPanel panel = UIUtil.cardPanel();
        panel.setLayout(new BorderLayout(8, 8));

        JTextArea info = new JTextArea(
                "Мұнда оқытушы тестті барлық студенттерге емес, нақты топқа немесе нақты студентке тағайындай алады.\n" +
                "Егер тестке ешқандай тағайындау қойылмаса, ол барлық студенттерге қолжетімді болады.\n" +
                "Егер студент тестке кешігіп қалса, осы жерден оған жеке тағайындау жасауға болады."
        );
        info.setEditable(false);
        info.setOpaque(false);
        info.setLineWrap(true);
        info.setWrapStyleWord(true);
        info.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        panel.add(info, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(8, 8));
        center.setOpaque(false);
        JPanel form = UIUtil.formPanel();
        UIUtil.addRow(form, 0, "Топқа тағайындау:", assignGroupCombo);
        UIUtil.addRow(form, 1, "Студент үшін алдымен топ таңдаңыз:", assignStudentGroupCombo);
        UIUtil.addRow(form, 2, "Студентті іздеу:", assignStudentSearch);
        center.add(form, BorderLayout.NORTH);
        assignStudentsTable.setRowHeight(28);
        assignStudentsTable.removeColumn(assignStudentsTable.getColumnModel().getColumn(0));
        center.add(new JScrollPane(assignStudentsTable), BorderLayout.CENTER);
        assignStudentGroupCombo.addActionListener(e -> refreshAssignStudentsByGroup());
        assignStudentSearch.getDocument().addDocumentListener(new SimpleDocumentListener(this::applyAssignStudentSearch));
        panel.add(center, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.setOpaque(false);
        JButton assignGroup = new JButton("Тестті топқа беру");
        JButton assignStudent = new JButton("Тестті студентке беру");
        JButton clear = new JButton("Осы тесттің тағайындауларын тазалау");
        UIUtil.stylePrimaryButton(assignGroup);
        UIUtil.stylePrimaryButton(assignStudent);
        UIUtil.styleSecondaryButton(clear);
        assignGroup.addActionListener(e -> assignSelectedTestToGroup());
        assignStudent.addActionListener(e -> assignSelectedTestToStudent());
        clear.addActionListener(e -> clearAssignments());
        buttons.add(clear);
        buttons.add(assignGroup);
        buttons.add(assignStudent);
        panel.add(buttons, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildResultsTab() {
        JTable resultTable = new JTable(resultsModel);
        resultTable.setRowHeight(28);
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(UIUtil.BG);
        panel.setBorder(BorderFactory.createEmptyBorder(8,8,8,8));

        JPanel searchPanel = new JPanel(new BorderLayout(6, 6));
        searchPanel.setOpaque(false);
        searchPanel.add(new JLabel("Іздеу (аты-жөні, логин, топ, тест):"), BorderLayout.WEST);
        searchPanel.add(resultsSearch, BorderLayout.CENTER);
        resultsSearch.getDocument().addDocumentListener(new SimpleDocumentListener(this::applyResultsSearch));
        panel.add(searchPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(resultTable), BorderLayout.CENTER);
        return panel;
    }

    private void refresh() {
        try {
            testsModel.clear();
            for (Test t : testService.testsByTeacher(teacher.getId())) testsModel.addElement(t);

            groupsModel.clear();
            assignGroupCombo.removeAllItems();
            assignStudentGroupCombo.removeAllItems();
            for (Group g : groupService.groupsByTeacher(teacher.getId())) {
                groupsModel.addElement(g);
                assignGroupCombo.addItem(g);
                assignStudentGroupCombo.addItem(g);
            }

            currentResults = testService.allResults();
            applyResultsSearch();
            refreshQuestions();
            refreshGroupStudents();
            refreshAssignStudentsByGroup();
        } catch (Exception e) { UIUtil.showError(this, e); }
    }

    private void applyResultsSearch() {
        resultsModel.setRowCount(0);
        String q = resultsSearch.getText() == null ? "" : resultsSearch.getText().trim().toLowerCase();
        for (Result r : currentResults) {
            String haystack = (r.getStudentName() + " " + r.getStudentUsername() + " " + r.getGroupName() + " " + r.getTestTitle()).toLowerCase();
            if (q.isEmpty() || haystack.contains(q)) {
                resultsModel.addRow(new Object[]{r.getId(), r.getStudentName(), r.getStudentUsername(), r.getGroupName(), r.getTestTitle(), r.getScore()+"/"+r.getTotal(), String.format("%.1f", r.getPercentage()), r.getFinishedAt()});
            }
        }
    }

    private Test selectedTest() {
        Test t = tests.getSelectedValue();
        if (t == null) JOptionPane.showMessageDialog(this, "Алдымен тест таңдаңыз");
        return t;
    }

    private void refreshQuestions() {
        try {
            questionsModel.setRowCount(0);
            currentQuestions.clear();
            Test t = tests.getSelectedValue();
            if (t == null) return;
            currentQuestions = testService.questions(t.getId());
            for (Question q : currentQuestions) {
                questionsModel.addRow(new Object[]{q.getId(), q.getText(), q.getOptions()[0], q.getOptions()[1], q.getOptions()[2], q.getOptions()[3], "ABCD".charAt(q.getCorrectOption())});
            }
        } catch (Exception e) { UIUtil.showError(this, e); }
    }

    private void refreshGroupStudents() {
        try {
            currentGroupStudents.clear();
            Group g = groupsList.getSelectedValue();
            if (g != null) currentGroupStudents = groupService.studentsInGroup(g.getId());
            applyGroupStudentSearch();
        } catch (Exception e) { UIUtil.showError(this, e); }
    }

    private void applyGroupStudentSearch() {
        groupStudentsModel.setRowCount(0);
        String q = groupStudentSearch.getText() == null ? "" : groupStudentSearch.getText().trim().toLowerCase();
        for (User u : currentGroupStudents) {
            if (q.isEmpty() || u.getFullName().toLowerCase().contains(q) || u.getUsername().toLowerCase().contains(q)) {
                groupStudentsModel.addRow(new Object[]{u.getId(), u.getFullName(), u.getUsername()});
            }
        }
    }

    private void refreshAssignStudentsByGroup() {
        try {
            currentAssignStudents.clear();
            Group g = (Group) assignStudentGroupCombo.getSelectedItem();
            if (g != null) currentAssignStudents = groupService.studentsInGroup(g.getId());
            applyAssignStudentSearch();
        } catch (Exception e) { UIUtil.showError(this, e); }
    }

    private void applyAssignStudentSearch() {
        assignStudentsModel.setRowCount(0);
        String q = assignStudentSearch.getText() == null ? "" : assignStudentSearch.getText().trim().toLowerCase();
        for (User u : currentAssignStudents) {
            if (q.isEmpty() || u.getFullName().toLowerCase().contains(q) || u.getUsername().toLowerCase().contains(q)) {
                assignStudentsModel.addRow(new Object[]{u.getId(), u.getFullName(), u.getUsername()});
            }
        }
    }

    private JSpinner createMinutesSpinner(int value) {
        JSpinner minutes = new JSpinner(new SpinnerNumberModel(value, 1, 300, 1));
        JSpinner.NumberEditor editor = new JSpinner.NumberEditor(minutes, "#");
        minutes.setEditor(editor);
        ((JSpinner.DefaultEditor) minutes.getEditor()).getTextField().setEditable(true);
        return minutes;
    }

    private int readSpinnerInt(JSpinner spinner) throws java.text.ParseException {
        spinner.commitEdit();
        Object value = spinner.getValue();
        return ((Number) value).intValue();
    }

    private void createTest() {
        JTextField title = new JTextField();
        JTextArea desc = new JTextArea(3, 20);
        JSpinner minutes = createMinutesSpinner(10);
        JPanel p = new JPanel(new GridLayout(0,1));
        p.add(new JLabel("Тест атауы:")); p.add(title);
        p.add(new JLabel("Сипаттама:")); p.add(new JScrollPane(desc));
        p.add(new JLabel("Уақыт лимиті, минут (тек сан):")); p.add(minutes);
        int ok = JOptionPane.showConfirmDialog(this, p, "Жаңа тест", JOptionPane.OK_CANCEL_OPTION);
        if (ok == JOptionPane.OK_OPTION) {
            try {
                int id = testService.createTest(title.getText(), desc.getText(), readSpinnerInt(minutes), teacher.getId());
                JOptionPane.showMessageDialog(this, "Тест құрылды. Енді сұрақ қосыңыз. ID=" + id);
                refresh();
            } catch (Exception e) { UIUtil.showError(this, e); }
        }
    }

    private void editTest() {
        Test t = selectedTest();
        if (t == null) return;
        JTextField title = new JTextField(t.getTitle());
        JTextArea desc = new JTextArea(t.getDescription(), 3, 20);
        JSpinner minutes = createMinutesSpinner(t.getTimeLimitMinutes());
        JPanel p = new JPanel(new GridLayout(0,1));
        p.add(new JLabel("Тест атауы:")); p.add(title);
        p.add(new JLabel("Сипаттама:")); p.add(new JScrollPane(desc));
        p.add(new JLabel("Уақыт лимиті, минут (тек сан):")); p.add(minutes);
        int ok = JOptionPane.showConfirmDialog(this, p, "Тестті өзгерту", JOptionPane.OK_CANCEL_OPTION);
        if (ok == JOptionPane.OK_OPTION) {
            try {
                testService.updateTest(t.getId(), title.getText(), desc.getText(), readSpinnerInt(minutes));
                refresh();
            } catch (Exception e) { UIUtil.showError(this, e); }
        }
    }

    private void addQuestion() {
        Test t = selectedTest();
        if (t == null) return;
        showQuestionDialog(t, null);
    }

    private void editQuestion() {
        int row = questionsTable.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Сұрақ таңдаңыз"); return; }
        int modelRow = questionsTable.convertRowIndexToModel(row);
        int id = (Integer) questionsModel.getValueAt(modelRow, 0);
        Question q = currentQuestions.stream().filter(x -> x.getId() == id).findFirst().orElse(null);
        if (q == null) return;
        showQuestionDialog(tests.getSelectedValue(), q);
    }

    private void showQuestionDialog(Test test, Question q) {
        JTextArea text = new JTextArea(q == null ? "" : q.getText(), 3, 25);
        JTextField a = new JTextField(q == null ? "" : q.getOptions()[0]);
        JTextField b = new JTextField(q == null ? "" : q.getOptions()[1]);
        JTextField c = new JTextField(q == null ? "" : q.getOptions()[2]);
        JTextField d = new JTextField(q == null ? "" : q.getOptions()[3]);
        JComboBox<String> correct = new JComboBox<>(new String[]{"A", "B", "C", "D"});
        if (q != null) correct.setSelectedIndex(q.getCorrectOption());
        JPanel p = new JPanel(new GridLayout(0,1));
        p.add(new JLabel("Сұрақ мәтіні:")); p.add(new JScrollPane(text));
        p.add(new JLabel("A:")); p.add(a); p.add(new JLabel("B:")); p.add(b);
        p.add(new JLabel("C:")); p.add(c); p.add(new JLabel("D:")); p.add(d);
        p.add(new JLabel("Дұрыс жауап:")); p.add(correct);
        int ok = JOptionPane.showConfirmDialog(this, p, q == null ? "Сұрақ қосу" : "Сұрақты өзгерту", JOptionPane.OK_CANCEL_OPTION);
        if (ok == JOptionPane.OK_OPTION) {
            try {
                String[] opts = {a.getText(), b.getText(), c.getText(), d.getText()};
                if (q == null) testService.addQuestion(test.getId(), text.getText(), opts, correct.getSelectedIndex());
                else testService.updateQuestion(q.getId(), text.getText(), opts, correct.getSelectedIndex());
                refreshQuestions();
            } catch (Exception e) { UIUtil.showError(this, e); }
        }
    }

    private void deleteQuestion() {
        int row = questionsTable.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Сұрақ таңдаңыз"); return; }
        int modelRow = questionsTable.convertRowIndexToModel(row);
        int id = (Integer) questionsModel.getValueAt(modelRow, 0);
        if (JOptionPane.showConfirmDialog(this, "Сұрақты өшіру керек пе?", "Растау", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            try { testService.deleteQuestion(id); refreshQuestions(); } catch (Exception e) { UIUtil.showError(this, e); }
        }
    }

    private void createGroup() {
        JTextField name = new JTextField();
        JTextArea desc = new JTextArea(2, 20);
        JPanel p = new JPanel(new GridLayout(0,1));
        p.add(new JLabel("Топ атауы:")); p.add(name);
        p.add(new JLabel("Сипаттама:")); p.add(new JScrollPane(desc));
        int ok = JOptionPane.showConfirmDialog(this, p, "Топ құру", JOptionPane.OK_CANCEL_OPTION);
        if (ok == JOptionPane.OK_OPTION) {
            try { groupService.createGroup(name.getText(), desc.getText(), teacher.getId()); refresh(); } catch (Exception e) { UIUtil.showError(this, e); }
        }
    }

    private void editGroup() {
        Group g = groupsList.getSelectedValue();
        if (g == null) { JOptionPane.showMessageDialog(this, "Топ таңдаңыз"); return; }
        JTextField name = new JTextField(g.getName());
        JTextArea desc = new JTextArea(g.getDescription(), 2, 20);
        JPanel p = new JPanel(new GridLayout(0,1));
        p.add(new JLabel("Топ атауы:")); p.add(name);
        p.add(new JLabel("Сипаттама:")); p.add(new JScrollPane(desc));
        int ok = JOptionPane.showConfirmDialog(this, p, "Топты өзгерту", JOptionPane.OK_CANCEL_OPTION);
        if (ok == JOptionPane.OK_OPTION) {
            try { groupService.updateGroup(g.getId(), name.getText(), desc.getText(), teacher.getId()); refresh(); } catch (Exception e) { UIUtil.showError(this, e); }
        }
    }

    private void deleteGroup() {
        Group g = groupsList.getSelectedValue();
        if (g == null) { JOptionPane.showMessageDialog(this, "Топ таңдаңыз"); return; }
        if (JOptionPane.showConfirmDialog(this, "Топты өшіру керек пе?", "Растау", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            try { groupService.deleteGroup(g.getId()); refresh(); } catch (Exception e) { UIUtil.showError(this, e); }
        }
    }

    private void addStudentToGroup() {
        Group g = groupsList.getSelectedValue();
        if (g == null) { JOptionPane.showMessageDialog(this, "Топ таңдаңыз"); return; }
        try {
            JComboBox<User> combo = new JComboBox<>();
            for (User u : groupService.allStudents()) combo.addItem(u);
            int ok = JOptionPane.showConfirmDialog(this, combo, "Оқушыны топқа қосу", JOptionPane.OK_CANCEL_OPTION);
            if (ok == JOptionPane.OK_OPTION && combo.getSelectedItem() != null) {
                groupService.addStudentToGroup(g.getId(), ((User) combo.getSelectedItem()).getId());
                refreshGroupStudents();
            }
        } catch (Exception e) { UIUtil.showError(this, e); }
    }

    private void removeStudentFromGroup() {
        Group g = groupsList.getSelectedValue();
        int row = groupStudentsTable.getSelectedRow();
        if (g == null || row < 0) { JOptionPane.showMessageDialog(this, "Топ пен оқушыны таңдаңыз"); return; }
        int modelRow = groupStudentsTable.convertRowIndexToModel(row);
        int studentId = (Integer) groupStudentsModel.getValueAt(modelRow, 0);
        try { groupService.removeStudentFromGroup(g.getId(), studentId); refreshGroupStudents(); } catch (Exception e) { UIUtil.showError(this, e); }
    }

    private void assignSelectedTestToGroup() {
        Test t = selectedTest();
        Group g = (Group) assignGroupCombo.getSelectedItem();
        if (t == null || g == null) return;
        try {
            testService.assignTestToGroup(t.getId(), g.getId(), teacher.getId());
            JOptionPane.showMessageDialog(this, "Тест топқа тағайындалды: " + g.getName());
        } catch (Exception e) { UIUtil.showError(this, e); }
    }

    private void assignSelectedTestToStudent() {
        Test t = selectedTest();
        Group g = (Group) assignStudentGroupCombo.getSelectedItem();
        int row = assignStudentsTable.getSelectedRow();
        if (t == null) return;
        if (g == null) { JOptionPane.showMessageDialog(this, "Алдымен топ таңдаңыз"); return; }
        if (row < 0) { JOptionPane.showMessageDialog(this, "Таңдалған топтан студент таңдаңыз"); return; }
        int modelRow = assignStudentsTable.convertRowIndexToModel(row);
        int studentId = (Integer) assignStudentsModel.getValueAt(modelRow, 0);
        User s = currentAssignStudents.stream().filter(u -> u.getId() == studentId).findFirst().orElse(null);
        if (s == null) { JOptionPane.showMessageDialog(this, "Студент табылмады"); return; }
        try {
            testService.assignTestToStudent(t.getId(), s.getId(), teacher.getId());
            JOptionPane.showMessageDialog(this, "Тест студентке тағайындалды: " + s.getFullName() + " (" + g.getName() + ")");
        } catch (Exception e) { UIUtil.showError(this, e); }
    }

    private void clearAssignments() {
        Test t = selectedTest();
        if (t == null) return;
        if (JOptionPane.showConfirmDialog(this, "Осы тесттің барлық тағайындауларын өшіру керек пе? Тест қайтадан жалпы қолжетімді болады.", "Растау", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            try {
                testService.clearAssignments(t.getId());
                JOptionPane.showMessageDialog(this, "Тағайындаулар тазаланды");
            } catch (Exception e) { UIUtil.showError(this, e); }
        }
    }

    private void deleteTest() {
        Test t = selectedTest();
        if (t == null) return;
        if (JOptionPane.showConfirmDialog(this, "Тестті өшіру керек пе?", "Растау", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            try { testService.deleteTest(t.getId()); refresh(); } catch (Exception e) { UIUtil.showError(this, e); }
        }
    }
    private static class SimpleDocumentListener implements DocumentListener {
        private final Runnable action;
        SimpleDocumentListener(Runnable action) { this.action = action; }
        @Override public void insertUpdate(DocumentEvent e) { action.run(); }
        @Override public void removeUpdate(DocumentEvent e) { action.run(); }
        @Override public void changedUpdate(DocumentEvent e) { action.run(); }
    }

}
