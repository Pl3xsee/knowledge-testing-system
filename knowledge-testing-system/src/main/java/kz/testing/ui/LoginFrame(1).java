package kz.testing.ui;
import kz.testing.model.*; import kz.testing.service.AuthService; import javax.swing.*; import java.awt.*;
public class LoginFrame extends JFrame {
    private final AuthService auth=new AuthService(); private final JTextField username=new JTextField(18); private final JPasswordField password=new JPasswordField(18);
    public LoginFrame(){setTitle("Білімді тестілеу жүйесі");setSize(820,460);setDefaultCloseOperation(EXIT_ON_CLOSE);build();UIUtil.center(this);}
    private void build(){
        JPanel root=new JPanel(new GridLayout(1,2,16,16));root.setBackground(UIUtil.BG);root.setBorder(BorderFactory.createEmptyBorder(18,18,18,18));
        JPanel left=new JPanel(new BorderLayout());left.setBackground(UIUtil.PRIMARY);left.setBorder(BorderFactory.createEmptyBorder(28,28,28,28));
        JLabel title=new JLabel("Білімді тестілеу жүйесі");title.setForeground(Color.WHITE);title.setFont(new Font("Segoe UI",Font.BOLD,28));
        JTextArea info=new JTextArea("Student / Teacher / Admin\n\n• Тест тапсыру\n• Тест құру\n• Топтарға тағайындау\n• Radmin VPN арқылы ортақ база\n\nDemo:\nadmin/admin123\nteacher/teacher123\nstudent/student123");info.setOpaque(false);info.setEditable(false);info.setForeground(new Color(219,234,254));info.setFont(new Font("Segoe UI",Font.PLAIN,16));
        left.add(title,BorderLayout.NORTH);left.add(info,BorderLayout.CENTER);
        JPanel card=UIUtil.card();card.add(new JLabel("Жүйеге кіру"),BorderLayout.NORTH);JPanel f=UIUtil.form();UIUtil.row(f,0,"Логин:",username);UIUtil.row(f,1,"Құпия сөз:",password);card.add(f,BorderLayout.CENTER);
        JPanel b=new JPanel(new FlowLayout(FlowLayout.RIGHT));b.setOpaque(false);JButton reg=UIUtil.gray("Тіркелу"), login=UIUtil.btn("Кіру",UIUtil.PRIMARY);reg.addActionListener(e->{setVisible(false);new RegisterFrame(this).setVisible(true);});login.addActionListener(e->login());b.add(reg);b.add(login);card.add(b,BorderLayout.SOUTH);
        root.add(left);root.add(card);setContentPane(root);
    }
    private void login(){try{User u=auth.login(username.getText(),new String(password.getPassword()));dispose(); if(u.getRole()==Role.STUDENT)new StudentDashboardFrame(u).setVisible(true); else if(u.getRole()==Role.TEACHER)new TeacherDashboardFrame(u).setVisible(true); else new AdminDashboardFrame(u).setVisible(true);}catch(Exception e){UIUtil.error(this,e);}}
}
