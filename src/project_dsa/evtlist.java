/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package project_dsa;

class EventNode{
    int id, attendees;
    String name, date, category;
    EventNode next;

    EventNode(int id, String name, String date, String category, int attendees){
        this.id = id;
        this.name = name;
        this.date = date;
        this.category = category;
        this.attendees = attendees;
        this.next = null;
    }
    
}

public class evtlist {
    EventNode head;
    int size = 0;
    
    void add(int id, String name, String date, String category, int attendees){
        EventNode newNode = new EventNode(id, name, date, category, attendees);
        if(head == null){
            head = newNode;
        }else{
            EventNode current = head;
            while(current.next != null){
                current = current.next;
            }
            current.next = newNode;
        }
        size++;
    }
    
    evtlist searchByDate(String date){
        evtlist result = new evtlist();
        EventNode current = head;
        while(current != null){
            if(current.date.equals(date)){
                result.add(current.id, current.name, current.date, current.category, current.attendees);
            }
            current = current.next;
        }
        return result;
    }
    
    evtlist searchByCategory(String category){
        evtlist result = new evtlist();
        EventNode current = head;
        while(current != null){
            if(current.category.toLowerCase().contains(category.toLowerCase())){
                result.add(current.id, current.name, current.date, current.category, current.attendees);
            }
            current = current.next;
        }
        return result;
    }
}
