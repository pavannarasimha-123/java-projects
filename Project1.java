import java.sql.*;
import java.util.*;

public class Project1 {

static String url="jdbc:oracle:thin:@localhost:1521:XE";
static String user="system";
static String pass="412007";

public static boolean login() {

	Scanner sc=new Scanner(System.in);

	System.out.print("Username: ");
	String u=sc.next();

	System.out.print("Password: ");
	String p=sc.next();

	try{

	Class.forName("oracle.jdbc.driver.OracleDriver");
	Connection con=DriverManager.getConnection(url,user,pass);

	PreparedStatement ps=
	con.prepareStatement("select * from admin where username=? and password=?");

	ps.setString(1,u);
	ps.setString(2,p);

	ResultSet rs=ps.executeQuery();

	if(rs.next()) return true;

	}catch(Exception e){e.printStackTrace();}

	return false;
}

public static class Seating {

public static void assign() {

try{

Class.forName("oracle.jdbc.driver.OracleDriver");
Connection con=DriverManager.getConnection(url,user,pass);
PreparedStatement psClr=
con.prepareStatement("delete from seating");
psClr.executeUpdate();

PreparedStatement psHall=
con.prepareStatement("select hall_id from halls");
ResultSet h=psHall.executeQuery();
h.next();
int hallid=h.getInt(1);

PreparedStatement psExam=
con.prepareStatement("select distinct exam_id from students order by exam_id");
ResultSet exams;
int seat=1;

while(true){

boolean inserted=false;
exams=psExam.executeQuery();

while(exams.next()){

int examId=exams.getInt(1);

PreparedStatement psStu=
con.prepareStatement(
"select student_id from students "+
"where exam_id=? and student_id not in "+
"(select student_id from seating) and rownum=1");
psStu.setInt(1,examId);
ResultSet rs=psStu.executeQuery();

if(rs.next()){

PreparedStatement ins=
con.prepareStatement("insert into seating values(seating_seq.nextval,?,?,?,?)");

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

System.out.println("\nSeating Generated Successfully\n");

}catch(Exception e){e.printStackTrace();}
}
}

public static class Display {

public static void show() {

try{

Class.forName("oracle.jdbc.driver.OracleDriver");
Connection con=DriverManager.getConnection(url,user,pass);

String query =
"select s.student_id,s.student_name,s.branch,s.year,"+
"se.seat_number,h.hall_name,se.exam_id "+
"from seating se, students s, halls h "+
"where se.student_id=s.student_id "+
"and se.hall_id=h.hall_id "+
"order by se.seat_number";

PreparedStatement ps=con.prepareStatement(query);
ResultSet rs=ps.executeQuery();

System.out.println("ID Name Branch Year Seat Hall Exam");

while(rs.next()){

System.out.println(
rs.getInt(1)+" "+
rs.getString(2)+" "+
rs.getString(3)+" "+
rs.getInt(4)+" "+
rs.getInt(5)+" "+
rs.getString(6)+" "+
rs.getInt(7));
}

}catch(Exception e){e.printStackTrace();}
}
}

public static class Menu {

public static void start(){

Scanner sc=new Scanner(System.in);

System.out.println("\n1.Generate Seating");
System.out.println("2.View Seating");
System.out.println("3.Exit");

int n=sc.nextInt();

switch(n){
case 1: Seating.assign(); break;
case 2: Display.show(); break;
case 3: System.exit(0);
default:System.out.println("Invalid");
}
}
}


public static void main(String[] args){

if(login()){

System.out.println("\nLogin Successful\n");

while(true) Menu.start();

}else{

System.out.println("Login Failed");
}
}
}