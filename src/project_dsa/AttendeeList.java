package project_dsa;


public class AttendeeList {

    int id;
    String name;
    String email;
    String priority;
    String checkedIn;
    int rating;
    AttendeeList next;
    
   AttendeeList(int id, String name, String email, String priority, String checkedIn, int rating){
        this.id = id;
        this.name = name;
        this.email = email;
        this.priority = priority;
        this.checkedIn = checkedIn;
        this.rating = rating;
        this.next = null;
    }
}

class WaitList implements Comparable<WaitList>{
    int id;
    String name;
    String email;
    String priority;
    int rank;
    
    WaitList(int id, String name, String email, String priority){
        this.id = id;
        this.name = name;
        this.email = email;
        this.priority = priority;
        if(priority.equals("VIP")){
            rank = 1;
        }else if (priority.equals("Member")){
            rank = 2;
        }else{
            rank = 3;
        }
    }
    
    @Override
        public int compareTo(WaitList other){
        if(this.rank != other.rank){
            return this.rank - other.rank;
        }
        return this.id - other.id;
    }
}        
        
class AttendanceList{
    AttendeeList head;
    int size = 0;
    
    void add(int id, String name,String email, String priority, String checkedin, int rating){
        AttendeeList newNode = new AttendeeList(id, name, email, priority, checkedin, rating);
        if(head == null){
            head = newNode;
        }
        else{
            AttendeeList current = head;
            while(current.next != null){
                current = current.next;
            }
            current.next = newNode;
        }
        size++;
    }
    
    boolean remove(int id){
        //if the list is EMPTY
        if(head == null){ 
            return false;
        }
        //the FISRT one will be removed
        if(head.id == id){ 
            head = head.next;
            size--;
            return true;
        }
        
        //if the list in the middle or the end will be removed
        AttendeeList current = head;
        while(current.next != null){
            if(current.next.id == id){
                current.next = current.next.next;
                size--;
                return true;
            }
            current = current.next;
        }
        return false;
    }
    
    AttendeeList search(int id){
        AttendeeList current = head;
        while(current != null){
            if (current.id ==id){
                return current;
            }
            current = current.next;
        }
        return null;
    }
}
