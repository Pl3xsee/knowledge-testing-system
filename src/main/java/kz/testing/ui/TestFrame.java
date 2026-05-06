package kz.testing.ui;

import kz.testing.model.Question;
import kz.testing.model.Test;
import kz.testing.model.User;
import kz.testing.service.TestService;

import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Test UI: сұрақтар, 4 вариант, таймер және автосақтау. */
public class TestFrame extends JFrame {
    private final User user;
    private final Test test;
    private final Runnable onFinish;
    private final TestService testService = new TestService();
    private List<Question> questions;
    private int index = 0;
    private int secondsLeft;
    private final Map<Integer, Integer> answers = new HashMap<>();

    private final JLabel timerLabel = new JLabel();
    private final JLabel questionLabel = new JLabel();
    private final ButtonGroup group = new ButtonGroup();
    private final JRadioButton[] options = new JRadioButton[4];
    private Timer timer;

    public TestFrame(User user, Test test, Runnable onFinish) {
        this.user = user;
        this.test = test;
        this.onFinish = onFinish;
        setTitle("Тест: " + test.getTitle());
        setSize(760, 460);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        loadQuestions();
        build();
        showQuestion();
        startTimer();
        UIUtil.center(this);
    }

    private void loadQuestions() {
        try {
            questions = testService.questions(test.getId());
            if (questions.isEmpty()) throw new IllegalArgumentException("Бұл тестте сұрақ жоқ");
            secondsLeft = test.getTimeLimitMinutes() * 60;
        } catch (Exception e) {
            UIUtil.showError(this, e);
            dispose();
        }
    }

    private void build() {
        JPanel main = new JPanel(new BorderLayout(10, 10));
        main.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        timerLabel.setFont(timerLabel.getFont().deriveFont(Font.BOLD, 16f));
        questionLabel.setFont(questionLabel.getFont().deriveFont(Font.BOLD, 15f));
        main.add(timerLabel, BorderLayout.NORTH);
        main.add(questionLabel, BorderLayout.CENTER);

        JPanel optionPanel = new JPanel(new GridLayout(4, 1, 6, 6));
        for (int i = 0; i < 4; i++) {
            options[i] = new JRadioButton();
            group.add(options[i]);
            optionPanel.add(options[i]);
        }
        main.add(optionPanel, BorderLayout.SOUTH);

        JButton prev = new JButton("Алдыңғы");
        JButton next = new JButton("Келесі");
        JButton finish = new JButton("Аяқтау және сақтау");
        prev.addActionListener(e -> { saveAnswer(); if (index > 0) { index--; showQuestion(); } });
        next.addActionListener(e -> { saveAnswer(); if (index < questions.size()-1) { index++; showQuestion(); } });
        finish.addActionListener(e -> finishTest());
        JPanel bottom = new JPanel(); bottom.add(prev); bottom.add(next); bottom.add(finish);

        add(main, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
    }

    private void startTimer() {
        timer = new Timer(1000, e -> {
            secondsLeft--;
            updateTimerLabel();
            if (secondsLeft <= 0) finishTest();
        });
        updateTimerLabel();
        timer.start();
    }

    private void updateTimerLabel() {
        int m = Math.max(0, secondsLeft) / 60;
        int s = Math.max(0, secondsLeft) % 60;
        timerLabel.setText("Қалған уақыт: " + String.format("%02d:%02d", m, s) + " | Сұрақ " + (index + 1) + "/" + questions.size());
    }

    private void showQuestion() {
        if (questions == null || questions.isEmpty()) return;
        Question q = questions.get(index);
        questionLabel.setText("<html><body style='width:650px'>" + (index+1) + ". " + q.getText() + "</body></html>");
        group.clearSelection();
        String[] opts = q.getOptions();
        for (int i = 0; i < 4; i++) {
            options[i].setText((char)('A' + i) + ") " + opts[i]);
            if (answers.getOrDefault(q.getId(), -1) == i) options[i].setSelected(true);
        }
        updateTimerLabel();
    }

    private void saveAnswer() {
        if (questions == null || questions.isEmpty()) return;
        Question q = questions.get(index);
        for (int i = 0; i < 4; i++) if (options[i].isSelected()) answers.put(q.getId(), i);
    }

    private void finishTest() {
        try {
            saveAnswer();
            if (timer != null) timer.stop();
            int score = 0;
            for (Question q : questions) {
                if (answers.getOrDefault(q.getId(), -1) == q.getCorrectOption()) score++;
            }
            var result = testService.saveResult(user.getId(), test.getId(), score, questions.size());
            onFinish.run();
            dispose();
            new ResultFrame(score, questions.size(), result.getPercentage()).setVisible(true);
        } catch (Exception e) { UIUtil.showError(this, e); }
    }
}
