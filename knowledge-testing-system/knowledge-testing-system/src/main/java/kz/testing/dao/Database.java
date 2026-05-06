package kz.testing.dao;
import kz.testing.model.Role; import kz.testing.util.PasswordUtil; import java.io.*; import java.nio.charset.StandardCharsets; import java.sql.*; import java.util.*; import java.util.stream.Collectors;
public final class Database {
    private Database(){}
    private static String dbPath(){
        Properties p = new Properties();
        try(FileInputStream in = new FileInputStream("app.properties")){ p.load(in); } catch(Exception ignored){}
        String path = p.getProperty("db.path", "knowledge_testing.db").trim();
        if(path.isEmpty()) path = "knowledge_testing.db";
        return path;
    }
    public static Connection getConnection() throws SQLException {
        Connection c = DriverManager.getConnection("jdbc:sqlite:" + dbPath());
        try(Statement st=c.createStatement()){ st.execute("PRAGMA foreign_keys = ON"); st.execute("PRAGMA busy_timeout = 5000"); }
        return c;
    }
    public static void initialize(){
        try(Connection c=getConnection(); Statement st=c.createStatement()){
            String sql = new BufferedReader(new InputStreamReader(Objects.requireNonNull(Database.class.getResourceAsStream("/schema.sql")), StandardCharsets.UTF_8)).lines().collect(Collectors.joining("\n"));
            for(String part: sql.split(";")) if(!part.trim().isEmpty()) st.execute(part);
            migrate(c); seed(c);
        }catch(Exception e){ throw new RuntimeException("Дерекқор қатесі: "+e.getMessage(), e); }
    }
    private static void migrate(Connection c) throws SQLException {
        addColumn(c, "users", "photo_path", "TEXT DEFAULT ''");
        addColumn(c, "users", "notes", "TEXT DEFAULT ''");
    }
    private static void addColumn(Connection c, String table, String column, String def) throws SQLException {
        try(Statement st=c.createStatement()){ st.execute("ALTER TABLE "+table+" ADD COLUMN "+column+" "+def); } catch(SQLException ignored){}
    }
    private static void seed(Connection c) throws SQLException {
        insertUser(c,"admin","admin123","Бас әкімші",Role.ADMIN);
        insertUser(c,"teacher","teacher123","Айдана Сәрсенқызы",Role.TEACHER);
        insertUser(c,"student","student123","Нұрбол Әли",Role.STUDENT);
        int teacher=id(c,"teacher"), student=id(c,"student");
        int groupId = insertGroup(c, "ИС-22-1", "Демо топ");
        addStudentToGroup(c, groupId, student);
        int testId = insertTest(c, "Java негіздері", "Java бойынша базалық тест", 15, teacher);
        insertQ(c,testId,"JVM нені білдіреді?","Java Virtual Machine","Java Variable Method","Joint Visual Module","Java Verified Memory",0);
        insertQ(c,testId,"Класс құру үшін қай кілтсөз қолданылады?","public","class","void","new",1);
        insertQ(c,testId,"SQLite қандай дерекқор?","Файлдық ендірілген ДҚ","Бұлттық ДҚ","Blockchain ДҚ","Тек NoSQL",0);
        assignGroup(c,testId,groupId,teacher);
    }
    private static void insertUser(Connection c,String u,String p,String f,Role r)throws SQLException{
        try(PreparedStatement ps=c.prepareStatement("INSERT OR IGNORE INTO users(username,password_hash,full_name,role) VALUES(?,?,?,?)")){
            ps.setString(1,u); ps.setString(2,PasswordUtil.hash(p)); ps.setString(3,f); ps.setString(4,r.name()); ps.executeUpdate();
        }
    }
    private static int id(Connection c,String username)throws SQLException{try(PreparedStatement ps=c.prepareStatement("SELECT id FROM users WHERE username=?")){ps.setString(1,username); ResultSet rs=ps.executeQuery(); return rs.next()?rs.getInt(1):0;}}
    private static int insertGroup(Connection c,String n,String d)throws SQLException{try(PreparedStatement ps=c.prepareStatement("INSERT OR IGNORE INTO groups(name,description) VALUES(?,?)")){ps.setString(1,n);ps.setString(2,d);ps.executeUpdate();} try(PreparedStatement ps=c.prepareStatement("SELECT id FROM groups WHERE name=?")){ps.setString(1,n);ResultSet rs=ps.executeQuery();return rs.next()?rs.getInt(1):0;}}
    private static void addStudentToGroup(Connection c,int g,int s)throws SQLException{try(PreparedStatement ps=c.prepareStatement("INSERT OR IGNORE INTO group_students(group_id,student_id) VALUES(?,?)")){ps.setInt(1,g);ps.setInt(2,s);ps.executeUpdate();}}
    private static int insertTest(Connection c,String t,String d,int m,int teacher)throws SQLException{try(PreparedStatement q=c.prepareStatement("SELECT id FROM tests WHERE title=?")){q.setString(1,t);ResultSet rs=q.executeQuery(); if(rs.next()) return rs.getInt(1);} try(PreparedStatement ps=c.prepareStatement("INSERT INTO tests(title,description,time_limit_minutes,teacher_id) VALUES(?,?,?,?)",Statement.RETURN_GENERATED_KEYS)){ps.setString(1,t);ps.setString(2,d);ps.setInt(3,m);ps.setInt(4,teacher);ps.executeUpdate();ResultSet rs=ps.getGeneratedKeys();return rs.next()?rs.getInt(1):0;}}
    private static void insertQ(Connection c,int tid,String q,String a,String b,String opC,String d,int corr)throws SQLException{try(PreparedStatement ps=c.prepareStatement("INSERT OR IGNORE INTO questions(test_id,question_text,option_a,option_b,option_c,option_d,correct_option) VALUES(?,?,?,?,?,?,?)")){ps.setInt(1,tid);ps.setString(2,q);ps.setString(3,a);ps.setString(4,b);ps.setString(5,opC);ps.setString(6,d);ps.setInt(7,corr);ps.executeUpdate();}}
    private static void assignGroup(Connection c,int test,int group,int by)throws SQLException{try(PreparedStatement ps=c.prepareStatement("INSERT OR IGNORE INTO test_assignments(test_id,group_id,assigned_by) VALUES(?,?,?)")){ps.setInt(1,test);ps.setInt(2,group);ps.setInt(3,by);ps.executeUpdate();}}
}
