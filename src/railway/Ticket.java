package railway;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
public class Ticket implements Serializable {
 private static final long serialVersionUID=1L;
 public final String pnr,passengerName,bookedAt; public final int passengerId,trainIndex,priority;
 public int seat; public String status;
 public Ticket(String p,Passenger x,int ti,int s,int pr,String st){pnr=p;passengerId=x.id;passengerName=x.name;trainIndex=ti;seat=s;priority=pr;status=st;bookedAt=LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm"));}
}