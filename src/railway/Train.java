package railway;
import java.io.Serializable;
public class Train implements Serializable {
 private static final long serialVersionUID=1L;
 public final String number,name,from,to,departure,arrival,type;
 public final boolean[] seats;
 public Train(String n,String nm,String f,String t,String d,String a,String ty,int capacity){number=n;name=nm;from=f;to=t;departure=d;arrival=a;type=ty;seats=new boolean[capacity];}
 public int allocate(){for(int i=0;i<seats.length;i++)if(!seats[i]){seats[i]=true;return i+1;}return -1;}
 public void release(int seat){if(seat>0&&seat<=seats.length)seats[seat-1]=false;}
 public int available(){int n=0;for(boolean s:seats)if(!s)n++;return n;}
}