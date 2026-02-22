import java.awt.*;
import java.awt.event.*;
import java.sql.*;

class LoginFrame extends Frame implements ActionListener {
    TextField t1,t2;
    Button b1;
    static String url="jdbc:oracle:thin:@localhost:1521:XE";
    static String user="system";
    static String pass="412007";
    LoginFrame() {
        setTitle("Admin Login");
        setSize(400,300);
        setLayout(null);
        setVisible(true);

        Label l1=new Label("Username");
        Label l2=new Label("Password");

        t1=new TextField();
        t2=new TextField();
        t2.setEchoChar('*');

        b1=new Button("Login");

        l1.setBounds(50,80,80,20);
        l2.setBounds(50,130,80,20);
        t1.setBounds(150,80,120,20);
        t2.setBounds(150,130,120,20);
        b1.setBounds(150,180,80,30);

        add(l1); add(l2); add(t1); add(t2); add(b1);

        setBackground(Color.cyan);
        b1.setBackground(Color.blue.darker());
        b1.setForeground(Color.white);
        b1.addActionListener(this);
    }

    public void actionPerformed(ActionEvent ae) {

        try {
            Class.forName("oracle.jdbc.driver.OracleDriver");
            Connection con=DriverManager.getConnection(url,user,pass);
            PreparedStatement ps=
            con.prepareStatement("select * from admin where username=? and password=?");
            ps.setString(1,t1.getText());
            ps.setString(2,t2.getText());
            ResultSet rs=ps.executeQuery();
            if(rs.next()) {
                dispose();
                new Dashboard();
            } else {
                System.out.println("Login Failed");
            }

        } catch(Exception e){e.printStackTrace();}
    }
}

class Dashboard extends Frame implements ActionListener {

    Button bStudent,bExam,bHall,bSeat,bView;
    Panel tablePanel;
    Dashboard() {
        setTitle("Admin Dashboard");
        setSize(900,600);
        setLayout(null);
        setVisible(true);
        setBackground(Color.cyan);

        bStudent=new Button("Insert Student");
        bExam=new Button("Insert Exam");
        bHall=new Button("Insert Hall");
        bSeat=new Button("Generate Seating");
        bView=new Button("View Seating");

        Button[] arr={bStudent,bExam,bHall,bSeat,bView};

        int x=40;
        for(Button b:arr){
            b.setBounds(x,50,130,30);
            b.setBackground(Color.blue.darker());
            b.setForeground(Color.white);
            add(b);
            b.addActionListener(this);
            x+=160;
        }
    }

    public void actionPerformed(ActionEvent ae) {
        String c=ae.getActionCommand();
        if(c.equals("Insert Student")) new StudentForm();
        if(c.equals("Insert Exam")) new ExamForm();
        if(c.equals("Insert Hall")) new HallForm();
        if(c.equals("Generate Seating")) generate();
        if(c.equals("View Seating")) display();
    }
    void generate() {
        try {
            Connection con=DriverManager.getConnection(
            "jdbc:oracle:thin:@localhost:1521:XE","system","412007");
            PreparedStatement psClr =
            con.prepareStatement("delete from seating");
            psClr.executeUpdate();
            PreparedStatement psHall =
            con.prepareStatement("select hall_id from halls");
            ResultSet h = psHall.executeQuery();
            if(!h.next()) return;
            int hallid = h.getInt(1);
            PreparedStatement psExam =
            con.prepareStatement("select distinct exam_id from students order by exam_id");

            int seat = 1;

            while(true){

                boolean inserted = false;
                ResultSet exams = psExam.executeQuery();

                while(exams.next()){

                    int examId = exams.getInt(1);

                   PreparedStatement psStu =
			con.prepareStatement(
			"select student_id from students "+
			"where exam_id=? and student_id not in "+
	      	    "(select student_id from seating) and rownum=1");

                    psStu.setInt(1,examId);
                    ResultSet rs = psStu.executeQuery();

                    if(rs.next()){

                        PreparedStatement ins =
                        con.prepareStatement(
                        "insert into seating(seating_id,student_id,exam_id,hall_id,seat_number) "+
                        "values(seating_seq.nextval,?,?,?,?)");

                        ins.setInt(1,rs.getInt(1));
                        ins.setInt(2,examId);
                        ins.setInt(3,hallid);
                        ins.setInt(4,seat++);
                        ins.executeUpdate();

                        inserted=true;
                    }
                }

                if(!inserted) break;
            }

            System.out.println("Seating Generated");

        } catch(Exception e){e.printStackTrace();}
    }
    void display() {

        try {

            if(tablePanel!=null) remove(tablePanel);

            Connection con=DriverManager.getConnection(
            "jdbc:oracle:thin:@localhost:1521:XE","system","412007");

            String query =
            "select s.student_id,s.student_name,s.branch,s.year,"+
            "se.seat_number,h.hall_name,se.exam_id "+
            "from seating se, students s, halls h "+
            "where se.student_id=s.student_id "+
            "and se.hall_id=h.hall_id "+
            "order by se.seat_number";

            PreparedStatement ps=con.prepareStatement(query);
            ResultSet rs=ps.executeQuery();

            tablePanel=new Panel(new GridLayout(0,7));
            tablePanel.setBounds(40,120,820,400);
            tablePanel.setBackground(Color.white);

            String[] head={"ID","Name","Branch","Year","Seat","Hall","Exam"};

            for(String h1:head){
                Label l=new Label(h1,Label.CENTER);
                l.setBackground(Color.lightGray);
                tablePanel.add(l);
            }

            while(rs.next()){
                for(int i=1;i<=7;i++)
                    tablePanel.add(new Label(rs.getString(i),Label.CENTER));
            }

            add(tablePanel);
            validate();

        } catch(Exception e){e.printStackTrace();}
    }
}
class StudentForm extends Frame implements ActionListener {

    TextField id,nm,br,yr,ex;
    Button b;

    StudentForm(){
        setTitle("Insert Student");
        setSize(300,300);
        setLayout(new GridLayout(6,2));
        setVisible(true);

        add(new Label("ID")); id=new TextField(); add(id);
        add(new Label("Name")); nm=new TextField(); add(nm);
        add(new Label("Branch")); br=new TextField(); add(br);
        add(new Label("Year")); yr=new TextField(); add(yr);
        add(new Label("Exam ID")); ex=new TextField(); add(ex);

        b=new Button("Save");
        add(b);
        b.addActionListener(this);
    }

    public void actionPerformed(ActionEvent e){
        try{
            Connection con=DriverManager.getConnection(
            "jdbc:oracle:thin:@localhost:1521:XE","system","412007");

            PreparedStatement ps=con.prepareStatement(
            "insert into students(student_id,student_name,branch,year,exam_id) values(?,?,?,?,?)");

            ps.setInt(1,Integer.parseInt(id.getText()));
            ps.setString(2,nm.getText());
            ps.setString(3,br.getText());
            ps.setInt(4,Integer.parseInt(yr.getText()));
            ps.setInt(5,Integer.parseInt(ex.getText()));

            ps.executeUpdate();
            dispose();

        }catch(Exception x){x.printStackTrace();}
    }
}
class ExamForm extends Frame implements ActionListener {

    TextField id,name;
    Button b;

    ExamForm(){
        setTitle("Insert Exam");
        setSize(250,200);
        setLayout(new GridLayout(3,2));
        setVisible(true);

        add(new Label("Exam ID")); id=new TextField(); add(id);
        add(new Label("Subject")); name=new TextField(); add(name);

        b=new Button("Save");
        add(b);
        b.addActionListener(this);
    }

    public void actionPerformed(ActionEvent e){
        try{
            Connection con=DriverManager.getConnection(
            "jdbc:oracle:thin:@localhost:1521:XE","system","412007");

            PreparedStatement ps=con.prepareStatement(
            "insert into exams(exam_id,subject_name) values(?,?)");

            ps.setInt(1,Integer.parseInt(id.getText()));
            ps.setString(2,name.getText());
            ps.executeUpdate();
            dispose();

        }catch(Exception x){x.printStackTrace();}
    }
}

class HallForm extends Frame implements ActionListener {

    TextField id,name,cap;
    Button b;

    HallForm(){
        setTitle("Insert Hall");
        setSize(250,220);
        setLayout(new GridLayout(4,2));
        setVisible(true);

        add(new Label("Hall ID")); id=new TextField(); add(id);
        add(new Label("Hall Name")); name=new TextField(); add(name);
        add(new Label("Capacity")); cap=new TextField(); add(cap);

        b=new Button("Save");
        add(b);
        b.addActionListener(this);
    }

    public void actionPerformed(ActionEvent e){
        try{
            Connection con=DriverManager.getConnection(
            "jdbc:oracle:thin:@localhost:1521:XE","system","412007");

            PreparedStatement ps=con.prepareStatement(
            "insert into halls(hall_id,hall_name,capacity) values(?,?,?)");

            ps.setInt(1,Integer.parseInt(id.getText()));
            ps.setString(2,name.getText());
            ps.setInt(3,Integer.parseInt(cap.getText()));

            ps.executeUpdate();
            dispose();

        }catch(Exception x){x.printStackTrace();}
    }
}
public class ProjectGUI {
    public static void main(String[] args) {
        new LoginFrame();
    }
}