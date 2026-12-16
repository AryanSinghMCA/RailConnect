package railway;
import java.util.*;
/** Actual hand-written DSA structures used by the booking service. */
class PassengerLinkedList {
 private static class Node {Passenger value;Node next;Node(Passenger p){value=p;}}
 private Node head;
 void add(Passenger p){Node n=new Node(p);if(head==null)head=n;else{Node c=head;while(c.next!=null)c=c.next;c.next=n;}}
 Passenger find(int id){for(Node c=head;c!=null;c=c.next)if(c.value.id==id)return c.value;return null;}
}
class CircularQueue {
 private final int[] a;private int front,rear=-1,size;
 CircularQueue(int cap){a=new int[Math.max(1,cap)];}
 boolean isEmpty(){return size==0;}
 boolean offer(int x){if(size==a.length)return false;rear=(rear+1)%a.length;a[rear]=x;size++;return true;}
 int poll(){if(size==0)return -1;int x=a[front];front=(front+1)%a.length;size--;return x;}
}
class PriorityWaitHeap {
 static class Request {final int passengerId,trainIndex,priority;final long order;Request(int id,int ti,int p,long o){passengerId=id;trainIndex=ti;priority=p;order=o;}}
 private final ArrayList<Request> h=new ArrayList<>();private long seq=0;
 private boolean higher(Request a,Request b){return a.priority!=b.priority?a.priority>b.priority:a.order<b.order;}
 void offer(int id,int ti,int p){h.add(new Request(id,ti,p,seq++));int i=h.size()-1;while(i>0){int pidx=(i-1)/2;if(higher(h.get(pidx),h.get(i)))break;swap(i,pidx);i=pidx;}}
 Request poll(){if(h.isEmpty())return null;Request r=h.get(0),last=h.remove(h.size()-1);if(!h.isEmpty()){h.set(0,last);int i=0;while(true){int l=i*2+1,rr=l+1,b=i;if(l<h.size()&&higher(h.get(l),h.get(b)))b=l;if(rr<h.size()&&higher(h.get(rr),h.get(b)))b=rr;if(b==i)break;swap(i,b);i=b;}}return r;}
 private void swap(int a,int b){Request t=h.get(a);h.set(a,h.get(b));h.set(b,t);}
 boolean isEmpty(){return h.isEmpty();}
 void rebuild(List<Ticket> ts){for(Ticket t:ts)if(t.status.equals("WAITING")&&t.priority>0)offer(t.passengerId,t.trainIndex,t.priority);}
}
class LinkedStack {
 private static class Node {String value;Node next;Node(String v,Node n){value=v;next=n;}}
 private Node top;void push(String s){top=new Node(s,top);}String pop(){if(top==null)return null;String s=top.value;top=top.next;return s;}
}