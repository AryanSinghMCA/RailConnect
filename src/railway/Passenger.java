package railway;
import java.io.Serializable;
public class Passenger implements Serializable {
 private static final long serialVersionUID=1L;
 public final int id,age; public final String name,gender,phone;
 public Passenger(int i,String n,int a,String g,String p){id=i;name=n;age=a;gender=g;phone=p;}
}