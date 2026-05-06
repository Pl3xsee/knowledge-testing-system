package kz.testing.ui;

import kz.testing.model.User;
import kz.testing.service.UserService;

import javax.swing.*;
import java.awt.*;

/** Профиль терезесі: фото және жеке жазбалар сақталады, аты-жөні өзгертілмейді. */
public class ProfileDialog extends JDialog {
    private final User user;
    private final UserService service = new UserService();

    private final JTextField photoPath = new JTextField(20);
    private final JTextArea notes = new JTextArea(7, 24);
    private final JLabel photo = new JLabel("Фото", SwingConstants.CENTER);

    public ProfileDialog(JFrame owner, User user) {
        super(owner, "Профиль", true);
        this.user = user;
        setSize(560, 420);
        build();
        load();
        UIUtil.center(this);
    }

    private void build() {
        JPanel root = UIUtil.page();
        JPanel card = UIUtil.card();

        JLabel title = new JLabel("Профиль");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        card.add(title, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(12, 12));
        center.setOpaque(false);

        photo.setPreferredSize(new Dimension(140, 140));
        photo.setBorder(BorderFactory.createLineBorder(new Color(203, 213, 225)));
        center.add(photo, BorderLayout.WEST);

        JPanel form = UIUtil.form();
        UIUtil.row(form, 0, "Аты-жөні:", new JLabel(user.getFullName()));
        UIUtil.row(form, 1, "Логин:", new JLabel(user.getUsername()));
        UIUtil.row(form, 2, "Рөл:", new JLabel(user.getRole().getDisplayName()));
        UIUtil.row(form, 3, "Фото path:", photoPath);

        JButton choose = UIUtil.gray("Фото таңдау");
        choose.addActionListener(e -> {
            String path = UIUtil.chooseImage(this);
            if (!path.isBlank()) {
                photoPath.setText(path);
                setPhoto(path);
            }
        });
        UIUtil.row(form, 4, "", choose);
        UIUtil.row(form, 5, "Жазбалар:", new JScrollPane(notes));

        center.add(form, BorderLayout.CENTER);
        card.add(center, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.setOpaque(false);

        JButton close = UIUtil.gray("Жабу");
        JButton save = UIUtil.btn("Сақтау", UIUtil.OK);

        close.addActionListener(e -> dispose());
        save.addActionListener(e -> save());

        buttons.add(close);
        buttons.add(save);
        card.add(buttons, BorderLayout.SOUTH);

        root.add(card);
        setContentPane(root);
    }

    private void load() {
        photoPath.setText(user.getPhotoPath());
        notes.setText(user.getNotes());
        setPhoto(user.getPhotoPath());
    }

    private void setPhoto(String path) {
        ImageIcon icon = UIUtil.icon(path, 130, 130);
        if (icon != null) {
            photo.setText("");
            photo.setIcon(icon);
        } else {
            photo.setIcon(null);
            photo.setText("Фото жоқ");
        }
    }

    private void save() {
        try {
            // Аты-жөні мемлекеттік жүйеде өзгертілмейді.
            user.setPhotoPath(photoPath.getText());
            user.setNotes(notes.getText());
            service.saveProfile(user);
            UIUtil.info(this, "Профиль сақталды");
            dispose();
        } catch (Exception e) {
            UIUtil.error(this, e);
        }
    }
}
