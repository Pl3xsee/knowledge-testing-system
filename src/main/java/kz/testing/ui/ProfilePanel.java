package kz.testing.ui;

import kz.testing.model.User;
import kz.testing.service.UserService;

import javax.swing.*;
import java.awt.*;
import java.io.File;

/** Әр қолданушыға арналған профиль: фото, аты-жөні, рөлі, жеке жазбалар. */
public class ProfilePanel extends JPanel {
    private final UserService userService = new UserService();
    private User user;
    private final JTextField fullNameField = new JTextField();
    private final JTextField usernameField = new JTextField();
    private final JTextField roleField = new JTextField();
    private final JTextField photoPathField = new JTextField();
    private final JTextArea notesArea = new JTextArea(8, 28);
    private final JLabel photoLabel = new JLabel("Фото жоқ", SwingConstants.CENTER);

    public ProfilePanel(User user) {
        this.user = user;
        setLayout(new BorderLayout(14, 14));
        setBackground(UIUtil.BG);
        setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        build();
        loadUser();
    }

    private void build() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = UIUtil.createTitle("Профиль");
        JLabel subtitle = UIUtil.createMutedLabel("Фото, жеке жазба және негізгі ақпарат SQLite базасында сақталады.");
        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        titles.add(title);
        titles.add(Box.createVerticalStrut(4));
        titles.add(subtitle);
        header.add(titles, BorderLayout.WEST);
        JButton reload = new JButton("Жаңарту");
        UIUtil.styleSecondaryButton(reload);
        reload.addActionListener(e -> loadUser());
        header.add(reload, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        JPanel card = UIUtil.cardPanel();
        card.setLayout(new BorderLayout(18, 18));

        JPanel photoBox = new JPanel(new BorderLayout(8, 8));
        photoBox.setOpaque(false);
        photoBox.setPreferredSize(new Dimension(250, 300));
        photoLabel.setPreferredSize(new Dimension(210, 210));
        photoLabel.setOpaque(true);
        photoLabel.setBackground(new Color(241, 245, 249));
        photoLabel.setBorder(BorderFactory.createLineBorder(new Color(203, 213, 225)));
        photoBox.add(photoLabel, BorderLayout.CENTER);
        JButton choosePhoto = new JButton("Фото таңдау");
        UIUtil.stylePrimaryButton(choosePhoto);
        choosePhoto.addActionListener(e -> choosePhoto());
        photoBox.add(choosePhoto, BorderLayout.SOUTH);

        JPanel form = UIUtil.formPanel();
        usernameField.setEditable(false);
        roleField.setEditable(false);
        photoPathField.setEditable(false);
        UIUtil.addRow(form, 0, "Аты-жөні:", fullNameField);
        UIUtil.addRow(form, 1, "Логин:", usernameField);
        UIUtil.addRow(form, 2, "Рөл:", roleField);
        UIUtil.addRow(form, 3, "Фото жолы:", photoPathField);
        notesArea.setLineWrap(true);
        notesArea.setWrapStyleWord(true);
        UIUtil.addRow(form, 4, "Жазбалар:", new JScrollPane(notesArea));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.setOpaque(false);
        JButton save = new JButton("Профильді сақтау");
        UIUtil.stylePrimaryButton(save);
        save.addActionListener(e -> saveProfile());
        buttons.add(save);

        JPanel right = new JPanel(new BorderLayout());
        right.setOpaque(false);
        right.add(form, BorderLayout.CENTER);
        right.add(buttons, BorderLayout.SOUTH);

        card.add(photoBox, BorderLayout.WEST);
        card.add(right, BorderLayout.CENTER);
        add(card, BorderLayout.CENTER);
    }

    private void loadUser() {
        try {
            user = userService.findById(user.getId());
            fullNameField.setText(user.getFullName());
            usernameField.setText(user.getUsername());
            roleField.setText(user.getRole().getDisplayName());
            photoPathField.setText(user.getPhotoPath());
            notesArea.setText(user.getNotes());
            updatePhotoPreview(user.getPhotoPath());
        } catch (Exception e) {
            UIUtil.showError(this, e);
        }
    }

    private void choosePhoto() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Профиль фотосын таңдаңыз");
        int result = chooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            photoPathField.setText(file.getAbsolutePath());
            updatePhotoPreview(file.getAbsolutePath());
        }
    }

    private void updatePhotoPreview(String path) {
        if (path == null || path.isBlank() || !new File(path).exists()) {
            photoLabel.setIcon(null);
            photoLabel.setText("Фото жоқ");
            return;
        }
        ImageIcon icon = new ImageIcon(path);
        Image scaled = icon.getImage().getScaledInstance(210, 210, Image.SCALE_SMOOTH);
        photoLabel.setText("");
        photoLabel.setIcon(new ImageIcon(scaled));
    }

    private void saveProfile() {
        try {
            userService.updateProfile(user.getId(), fullNameField.getText(), photoPathField.getText(), notesArea.getText());
            JOptionPane.showMessageDialog(this, "Профиль сақталды");
            loadUser();
        } catch (Exception e) {
            UIUtil.showError(this, e);
        }
    }
}
