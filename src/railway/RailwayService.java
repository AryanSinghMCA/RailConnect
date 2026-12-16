package railway;
import java.io.*;import java.nio.file.*;import java.util.*;
public class RailwayService {
 private final Path file=Paths.get("data","railconnect.bin");
 public final List<Train> trains=new ArrayList<>();public final List<Passenger> passengers=new ArrayList<>();public final List<Ticket> tickets=new ArrayList<>();
 private final Map<String,Ticket> pnrMap=new HashMap<>();private final PassengerLinkedList passengerList=new PassengerLinkedList();
 private final List<CircularQueue> fifo=new ArrayList<>();private final PriorityWaitHeap priority=new PriorityWaitHeap();private final LinkedStack cancellationHistory=new LinkedStack();private int nextId=1;
 public RailwayService(){load();if(trains.isEmpty())seed();for(int i=0;i<trains.size();i++)fifo.add(new CircularQueue(5000));for(Passenger p:passengers){passengerList.add(p);nextId=Math.max(nextId,p.id+1);}for(Ticket t:tickets){pnrMap.put(t.pnr,t);if(t.status.equals("WAITING")&&t.priority==0)fifo.get(t.trainIndex).offer(t.passengerId);}priority.rebuild(tickets);}
 private void seed(){trains.add(new Train("12951","Mumbai Rajdhani Express","Mumbai Central","New Delhi","16:35","08:32","Rajdhani",6));trains.add(new Train("12953","August Kranti Rajdhani","Mumbai Central","New Delhi","17:40","10:55","Rajdhani",6));trains.add(new Train("12137","Punjab Mail","CSMT Mumbai","Firozpur Cantt","19:35","05:10","Mail Express",6));trains.add(new Train("11010","Sinhagad Express","Pune Jn","CSMT Mumbai","06:05","09:55","Express",6));trains.add(new Train("12009","Shatabdi Express","Mumbai Central","Ahmedabad","06:25","12:45","Shatabdi",6));trains.add(new Train("12263","Duronto Express","Pune Jn","Hazrat Nizamuddin","11:10","06:50","Duronto",6));save();}
 public synchronized String book(int ti,String name,int age,String gender,String phone,int pr){
  if(ti<0||ti>=trains.size())throw new IllegalArgumentException("Select a valid train.");
  if(name==null||name.trim().length()<2||age<1||age>120||pr<0||pr>10)throw new IllegalArgumentException("Enter valid passenger details. Priority must be 0–10.");
  Passenger p=new Passenger(nextId++,name.trim(),age,gender,phone);passengers.add(p);passengerList.add(p);
  Train tr=trains.get(ti);int seat=tr.allocate();String pnr="RC"+UUID.randomUUID().toString().replace("-","").substring(0,10).toUpperCase();
  Ticket t=new Ticket(pnr,p,ti,seat,pr,seat>0?"CONFIRMED":"WAITING");tickets.add(t);pnrMap.put(pnr,t);
  if(seat<0){if(pr>0)priority.offer(p.id,ti,pr);else fifo.get(ti).offer(p.id);}
  save();return seat>0?"CONFIRMED | PNR "+pnr+" | Seat "+seat:"WAITING LIST | PNR "+pnr+" | Position "+waitingFor(ti);
 }
 public synchronized String cancel(String pnr){Ticket t=pnrMap.get(pnr);if(t==null)throw new IllegalArgumentException("PNR not found.");if(!t.status.equals("CONFIRMED"))throw new IllegalArgumentException("Only confirmed tickets can be cancelled.");
  trains.get(t.trainIndex).release(t.seat);t.status="CANCELLED";cancellationHistory.push(pnr);promote(t.trainIndex);save();return "Cancelled "+pnr+". Waiting list checked and promoted if a seat was available.";
 }
 private void promote(int ti){Train tr=trains.get(ti);while(tr.available()>0){Ticket next=null;
  // Select the highest-priority waiting passenger for this train; preserve other trains' heap entries.
  ArrayList<PriorityWaitHeap.Request> deferred=new ArrayList<>();PriorityWaitHeap.Request r;
  while((r=priority.poll())!=null){if(r.trainIndex==ti){Ticket candidate=findWaiting(r.passengerId,ti);if(candidate!=null){next=candidate;break;}}else deferred.add(r);}
  for(PriorityWaitHeap.Request x:deferred)priority.offer(x.passengerId,x.trainIndex,x.priority);
  if(next==null){while(!fifo.get(ti).isEmpty()){int id=fifo.get(ti).poll();next=findWaiting(id,ti);if(next!=null)break;}}
  if(next==null)return;next.seat=tr.allocate();next.status="CONFIRMED";
 }}
 private Ticket findWaiting(int id,int ti){for(Ticket t:tickets)if(t.passengerId==id&&t.trainIndex==ti&&t.status.equals("WAITING"))return t;return null;}
 private int waitingFor(int ti){int n=0;for(Ticket t:tickets)if(t.trainIndex==ti&&t.status.equals("WAITING"))n++;return n;}
 public Ticket find(String pnr){return pnrMap.get(pnr);}
 public String pnrDetails(String pnr){Ticket t=find(pnr);if(t==null)return "PNR NOT FOUND";Train tr=trains.get(t.trainIndex);return "PNR: "+t.pnr+"\nPassenger: "+t.passengerName+"\nTrain: "+tr.number+" — "+tr.name+"\nRoute: "+tr.from+" → "+tr.to+"\nStatus: "+t.status+"\nSeat: "+(t.seat>0?t.seat:"Not allotted")+"\nBooked: "+t.bookedAt;}
 public List<Ticket> activeTickets(){List<Ticket>a=new ArrayList<>();for(Ticket t:tickets)if(!t.status.equals("CANCELLED"))a.add(t);Collections.reverse(a);return a;}
 public int confirmed(){int n=0;for(Ticket t:tickets)if(t.status.equals("CONFIRMED"))n++;return n;}public int waiting(){int n=0;for(Ticket t:tickets)if(t.status.equals("WAITING"))n++;return n;}public int cancelled(){int n=0;for(Ticket t:tickets)if(t.status.equals("CANCELLED"))n++;return n;}
 private void save(){try{Files.createDirectories(file.getParent());try(ObjectOutputStream o=new ObjectOutputStream(Files.newOutputStream(file))){o.writeObject(new Snapshot(trains,passengers,tickets));}}catch(IOException e){throw new IllegalStateException("Could not save local data: "+e.getMessage(),e);}}
 private void load(){if(!Files.exists(file))return;try(ObjectInputStream in=new ObjectInputStream(Files.newInputStream(file))){Snapshot s=(Snapshot)in.readObject();trains.addAll(s.trains);passengers.addAll(s.passengers);tickets.addAll(s.tickets);}catch(Exception e){try{Files.move(file,file.resolveSibling("railconnect-corrupt-backup.bin"),StandardCopyOption.REPLACE_EXISTING);}catch(IOException ignored){}trains.clear();passengers.clear();tickets.clear();}}
 private static class Snapshot implements Serializable {private static final long serialVersionUID=1L;final List<Train> trains;final List<Passenger> passengers;final List<Ticket> tickets;Snapshot(List<Train>a,List<Passenger>b,List<Ticket>c){trains=new ArrayList<>(a);passengers=new ArrayList<>(b);tickets=new ArrayList<>(c);}}
}