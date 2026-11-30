/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package project_dsa;

import java.awt.Color;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.util.PriorityQueue;

public class attendees extends JFrame implements ActionListener{

    private JLabel  evt, regAttlbl, waitlistlbl, attdlbl, namelbl, emaillbl, priolbl, evtlbl, regislbl;
    private JTextField nametf, emailtf;
    private JComboBox priocbb, eventcbb;
    private JButton regbtn, checkinbtn, addfbbtn, cancelregbtn, evtmainbtn, rpbtn;
    private JPanel attdpnl;
    private JTable registeredtbl, waitingtbl;
    private DefaultTableModel wlmodel, rtmodel;
    private JComboBox evtcbb;
    private JScrollPane regscpane, waitscpane;
    
    private AttendanceList registered = new AttendanceList();
    private PriorityQueue<WaitList> waitqueue = new PriorityQueue<>();
    //add table
    
    Connection con;
    PreparedStatement pst;
    ResultSet rs;
    
    private void Connect(){
        try{
            Class.forName("com.mysql.cj.jdbc.Driver");
            con = DriverManager.getConnection("jdbc:mysql://localhost:3306/event_management", "root", "");
            
        } catch (ClassNotFoundException ex) {
            Logger.getLogger(attendees.class.getName()).log(Level.SEVERE, null, ex);
        } catch (SQLException ex) {
            Logger.getLogger(attendees.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    
    attendees(){
        Connect();
        setSize(940, 660);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(null);
        setTitle("Attendance Details");
        
        evt = new JLabel("Event: ");
        evt.setBounds(15, 15, 45, 30);
        add(evt);
        
        evtcbb = new JComboBox<>(); //connect this to the database to change wahat event after checking of GUI
        evtcbb.setBounds(60, 15, 150, 30);
        add(evtcbb);
        
        regAttlbl = new JLabel("Registered Attendees");
        regAttlbl.setBounds(20, 50, 150, 30);
        add(regAttlbl);
        
        //registed table
        rtmodel = new DefaultTableModel(new String[]{"ID", "Name", "Email", "Priority", "Checked In", "Rating"},0);
        
        registeredtbl = new JTable(rtmodel);
        add(registeredtbl);
        
        regscpane = new JScrollPane(registeredtbl);
        regscpane.setBounds(10, 75, 900, 180);
        regscpane.setSize(900, 180);
        add(regscpane);
        
        //waitng list table
        
        waitlistlbl = new JLabel("Waiting list (Priority queue: VIP > Member > Regular)");
        waitlistlbl.setBounds(20, 250, 400, 30);
        add(waitlistlbl);
        
        wlmodel = new DefaultTableModel(new String[] {"Queue #", "Id", "Name", "Email", "Priority"},0);
        
        waitingtbl = new JTable(wlmodel);
        add(waitingtbl);
        
        waitscpane = new JScrollPane(waitingtbl);
        waitscpane.setBounds(10, 275, 900, 180);
        waitscpane.setSize(900, 180);
        add(waitscpane);
        
        
        
        attdlbl = new JLabel("Attendee Details: ");
        attdlbl.setBounds(25, 465, 130, 30);
        add(attdlbl);
        
        namelbl = new JLabel("Name: ");
        namelbl.setBounds(35, 490, 80, 30);
        add(namelbl);
        
        nametf = new JTextField();
        nametf.setBounds(35, 520, 350, 30);
        add(nametf);
        
        emaillbl = new JLabel("Email: ");   
        emaillbl.setBounds(405, 490, 80, 30);
        add(emaillbl);
        
        emailtf = new JTextField();
        emailtf.setBounds(405, 520, 300, 30);
        add(emailtf);
        
        priolbl = new JLabel("Priority: ");
        priolbl.setBounds(725, 490, 80, 30);
        add(priolbl);
        
        priocbb = new JComboBox<>(new String [] {"VIP","Member","Regular"});
        priocbb.setBounds(725, 520, 150, 30);
        add(priocbb);
        
        regbtn = new JButton("Register");
        regbtn.setBounds(35, 555, 90, 30);
        regbtn.addActionListener(this);
        add(regbtn);
        
        checkinbtn = new JButton("Check in Selected ");
        checkinbtn.setBounds(135, 555, 140, 30);
        checkinbtn.addActionListener(this);
        add(checkinbtn);
        
        addfbbtn = new JButton("Add Feedback");
        addfbbtn.setBounds(295, 555, 130, 30);
        addfbbtn.addActionListener(this);
        add(addfbbtn);
        
        cancelregbtn = new JButton("Cancel Register");
        cancelregbtn.setBounds(445, 555, 130, 30);
        cancelregbtn.addActionListener(this);
        add(cancelregbtn);
        
        attdpnl = new JPanel();
        attdpnl.setBounds(15, 465, 890, 130);
        attdpnl.setBorder(BorderFactory.createLineBorder(Color.gray));
        add(attdpnl);
        
        //button to back in eventmngmtsys
        evtmainbtn = new JButton("Back to Event");
        evtmainbtn.setBounds(630, 15, 130, 30);
        evtmainbtn.addActionListener(this);
        add(evtmainbtn);
       
        rpbtn = new JButton("Go to Reports");
        rpbtn.setBounds(770, 15, 130, 30);
        rpbtn.addActionListener(this);
        add(rpbtn);
        
        
        loadEventlist();//taga kuha ng data sa database
        evtcbb.addActionListener(this);
        loadAttendees();//Para sa Register and waitlits
    }
    
    
    
    @Override
    public void actionPerformed(ActionEvent e) {
       if (e.getSource() == evtmainbtn){
           Event_Management_System app = new Event_Management_System();
           app.setVisible(true);
           dispose();
       }else if (e.getSource() == rpbtn){
           Reports app = new Reports();
           app.setVisible(true);
           dispose();
       }else if (e.getSource() == evtcbb){
           registered = new AttendanceList();
           waitqueue = new PriorityQueue<>();
           
           int eventid = getEventId();
           if(eventid == -1){
               rtmodel.setRowCount(0);
               wlmodel.setRowCount(0);
               return;
           }
           
           String sql = "SELECT id, name, email,  priority, status, checkedin, rating, FROM attendee WHERE eventid = ? ORDER BY id";
           try{
               pst = con.prepareStatement(sql);
               pst.setInt(1, eventid);
               rs = pst.executeQuery();
               
               while(rs.next()){
                   if(rs.getString("status").equals("Registered")){
                       registered.add(rs.getInt("id"), rs.getString("name"), rs.getString("email"), rs.getString("priority"), rs.getString("checkedin"), rs.getInt("rating"));
                   }else{
                       waitqueue.add(new WaitList(rs.getInt("id"), rs.getString("name"), rs.getString("email"), rs.getString("priority")));
                   }
               }
           }catch (SQLException ex) {
            Logger.getLogger(attendees.class.getName()).log(Level.SEVERE, null, ex);
       }
           

       }else if(e.getSource() == regbtn){
           rtmodel.setRowCount(0);
           AttendeeList current = registered.head;
           while(current != null){
               String rate = "-";
               if(current.rating > 0){
                   rate = String.valueOf(current.rating);
               }
           }
       }
    }
    
    private int getEventId(){
        if(evtcbb.getSelectedItem() == null){
            return -1;
        }
        String text = evtcbb.getSelectedItem().toString();
        return Integer.parseInt(text.split(" - ")[0]); //takes the number then hihiwalayin sa naem ng evnt like: 1 - bday 
    }
    
    private int getLimit(int eventid){
        int limit = 0;
        String sql = "SELECT attendees FROM evt WHERE eventid = ?";
        try{
            pst = con.prepareStatement(sql);
            pst.setInt(1, eventid);
            rs = pst.executeQuery();
            if (rs.next()){
                limit = rs.getInt("attendees");
            }
            
        }catch (SQLException ex) {
            Logger.getLogger(attendees.class.getName()).log(Level.SEVERE, null, ex);
        }
        return limit;
    }
    
    private void loadEventList(){
        evtcbb.removeAllItems();
        String sql = "SELECT eventid, name FROM evt";
        try{
            pst = con.prepareStatement(sql);
            rs = pst.executeQuery();
            while(rs.next()){
                evtcbb.addItem(rs.getInt("eventid") + " - " + rs.getString("name"));
            }
        }catch (SQLException ex) {
            Logger.getLogger(attendees.class.getName()).log(Level.SEVERE, null, ex);
    }
}
