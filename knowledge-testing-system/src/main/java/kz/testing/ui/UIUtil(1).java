package kz.testing.ui;
import javax.swing.*; import javax.swing.table.*; import java.awt.*; import java.io.File;
public final class UIUtil {
    public static final Color BG=new Color(240,240,240), PRIMARY=new Color(70,130,180), CARD=Color.WHITE, TEXT=Color.DARK_GRAY, MUTED=Color.GRAY, DANGER=new Color(180,70,70), OK=new Color(70,150,90);
    private UIUtil(){}
    public static void setLookAndFeel(){try{UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());}catch(Exception ignored){}}
    public static JButton btn(String text, Color bg){JButton b=new JButton(text);b.setBackground(bg);b.setForeground(Color.WHITE);b.setFocusPainted(false);b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));return b;}
    public static JButton gray(String text){JButton b=new JButton(text);b.setBackground(new Color(229,231,235));b.setForeground(TEXT);b.setFocusPainted(false);return b;}
    public static JPanel page(){JPanel p=new JPanel(new BorderLayout(12,12));p.setBackground(BG);p.setBorder(BorderFactory.createEmptyBorder(14,14,14,14));return p;}
    public static JPanel card(){JPanel p=new JPanel(new BorderLayout(8,8));p.setBackground(CARD);p.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(226,232,240)),BorderFactory.createEmptyBorder(12,12,12,12)));return p;}
    public static JPanel form(){JPanel p=new JPanel(new GridBagLayout());p.setOpaque(false);return p;}
    public static void row(JPanel p,int y,String label,JComponent c){GridBagConstraints g=new GridBagConstraints();g.insets=new Insets(6,6,6,6);g.gridx=0;g.gridy=y;g.anchor=GridBagConstraints.WEST;p.add(new JLabel(label),g);g.gridx=1;g.fill=GridBagConstraints.HORIZONTAL;g.weightx=1;p.add(c,g);}
    public static DefaultTableModel model(String... cols){return new DefaultTableModel(cols,0){public boolean isCellEditable(int r,int c){return false;}};}
    public static void table(JTable t){t.setRowHeight(26);t.setAutoCreateRowSorter(true);t.getTableHeader().setFont(new Font("Segoe UI",Font.BOLD,13));}
    public static void error(Component c,Exception e){JOptionPane.showMessageDialog(c,e.getMessage(),"Қате",JOptionPane.ERROR_MESSAGE);}
    public static void info(Component c,String s){JOptionPane.showMessageDialog(c,s);}
    public static boolean confirm(Component c,String s){return JOptionPane.showConfirmDialog(c,s,"Растау",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION;}
    public static void center(Window w){w.setLocationRelativeTo(null);}
    public static String chooseImage(Component parent){JFileChooser fc=new JFileChooser();fc.setFileSelectionMode(JFileChooser.FILES_ONLY);return fc.showOpenDialog(parent)==JFileChooser.APPROVE_OPTION?fc.getSelectedFile().getAbsolutePath():"";}
    public static ImageIcon icon(String path,int w,int h){if(path==null||path.isBlank()||!new File(path).exists())return null;ImageIcon i=new ImageIcon(path);return new ImageIcon(i.getImage().getScaledInstance(w,h,Image.SCALE_SMOOTH));}
}
