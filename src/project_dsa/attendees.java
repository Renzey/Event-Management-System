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
        setLocationRelativeTo(this);
        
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
        
        
        loadEventList();//taga kuha ng data sa database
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
           loadAttendees();
       }else if(e.getSource() == regbtn){
           registerAttendee();
       }else if (e.getSource() == cancelregbtn){
           cancelRegistration();
       }else if (e.getSource() == checkinbtn){
           checkIn();
       }else if (e.getSource() == addfbbtn){
           addFeedback();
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
        
        private void loadAttendees(){
           registered = new AttendanceList();
           waitqueue = new PriorityQueue<>();
           
           int eventid = getEventId();
           if(eventid == -1){
               rtmodel.setRowCount(0);
               wlmodel.setRowCount(0);
               return;
           }
           
           String sql = "SELECT id, name, email,  priority, status, checkedin, rating FROM attendee WHERE eventid = ? ORDER BY id";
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
           
           showRegistered();
           showWaiting();
        }
        
        
        private void showRegistered(){
            rtmodel.setRowCount(0);
            AttendeeList current = registered.head;
            while(current != null){
                String rate = "-";
                if(current.rating > 0){
                   rate = String.valueOf(current.rating);
                }
                rtmodel.addRow(new Object[]{
                current.id, current.name, current.email, current.priority, current.checkedIn, rate
                });
                current = current.next;
            }
        }
        
        private void showWaiting(){
        wlmodel.setRowCount(0);
        PriorityQueue<WaitList> copy = new PriorityQueue<>(waitqueue);
        int number = 1;
        while(!copy.isEmpty()){
            WaitList w = copy.poll();
            wlmodel.addRow(new Object[]{number, w.id, w.name, w.email, w.priority});
            number++;
        }
    }
        
        private void registerAttendee(){//for the REGISTER!!
            int eventid = getEventId();
            if (eventid == -1){
                JOptionPane.showMessageDialog(this, "Please select an EVENT first!");
                return;
            }
            
            if (nametf.getText().trim().isEmpty() || emailtf.getText().trim().isEmpty()){
                JOptionPane.showMessageDialog(this, "Please fill ALL the FIELDS!");
                return;
            }
            
            if(!emailtf.getText().contains("@") || !emailtf.getText().contains(".")){//need ng @ at .(dot) since EMAIL nganee
                JOptionPane.showMessageDialog(this, "Please enter a VALID EMAIL!");
                return;
            }
            
            String status;
            if(registered.size < getLimit(eventid)){//pag may room pa sa REGISTERED sa regirstered papasok. Then pag wala, sa WAITINGLIST na.
                status = "Registered";   
            }else{
                status = "Waiting";
            }
            
            String sql = "INSERT INTO attendee (name, email, eventid, priority, status) VALUES (?, ?, ?, ?, ?)";
            try{
                pst = con.prepareStatement(sql);
                pst.setString(1, nametf.getText().trim());
                pst.setString(2, emailtf.getText().trim());
                pst.setInt(3, eventid);
                pst.setString(4, priocbb.getSelectedItem().toString());
                pst.setString(5, status);
                pst.executeUpdate();
                
                if(status.equals("Registered")){
                    JOptionPane.showMessageDialog(this, "Attendee SUCCESSFULLY registered!");
                }else{
                    JOptionPane.showMessageDialog(this, "Event is FULL. Added to WAITING LIST!");
                }
                nametf.setText("");
                emailtf.setText("");
                loadAttendees();
            }catch (SQLException ex) {
            Logger.getLogger(attendees.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
        
        //for the WAITINGOLIST
        private void cancelRegistration(){
            int rrow = registeredtbl.getSelectedRow();
            int wrow = waitingtbl.getSelectedRow();
            if (rrow == -1 && wrow == -1){
                JOptionPane.showMessageDialog(this, "Please select an ATTENDEE first!!");
                return;
            }
            
            int id;
            boolean isRegistered;
            if(rrow != -1){
                id = (int) rtmodel.getValueAt(rrow, 0);
                isRegistered = true;
            }else{
                id = (int) wlmodel.getValueAt(wrow, 1);
                isRegistered = false;
            }
            
            int confirm = JOptionPane.showConfirmDialog(this, "Cancel this registration?", "Confirm", JOptionPane.YES_NO_OPTION);
            if(confirm != JOptionPane.YES_OPTION){
                return;
            }
            
            try{
                pst = con.prepareStatement("DELETE FROM attendee WHERE id = ?");
                pst.setInt(1, id);
                pst.executeUpdate();
                
                if(isRegistered){
                    registered.remove(id);
                    WaitList next = waitqueue.poll();
                    if(next != null){
                        pst =  con.prepareStatement("UPDATE attendee SET status = 'Registered' WHERE id = ?");
                        pst.setInt(1, next.id);
                        pst.executeUpdate();
                        JOptionPane.showMessageDialog(this, next.name + " Has been MOVED to WAITING LIST to REGISTERED!");
                    }
                }
                loadAttendees();
            }catch (SQLException ex) {
                Logger.getLogger(attendees.class.getName()).log(Level.SEVERE, null, ex);
            }
            
        }
        
        private void checkIn(){
            int row = registeredtbl.getSelectedRow();
            if(row == -1){
                JOptionPane.showMessageDialog(this, "Please select a REGISTERED ATTENDEE first?");
                return;
            }
            int id = (int) rtmodel.getValueAt(row, 0);
            
            AttendeeList found = registered.search(id);
            if(found == null){
                JOptionPane.showMessageDialog(this, "Attendee NOT Found!");
                return;
            }
            if("Yes".equals(found.checkedIn)){
                JOptionPane.showMessageDialog(this, "Already CHECKED IN!");
                return;
            }
            
            try{
                pst = con.prepareStatement("UPDATE attendee SET checkedIn = 'Yes' WHERE id = ?");
                pst.setInt(1, id);
                pst.executeUpdate();
                loadAttendees();
            }catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
                Logger.getLogger(attendees.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
        
        private void addFeedback(){
            int row = registeredtbl.getSelectedRow();
            if(row == -1){
                JOptionPane.showMessageDialog(this, "Please select a REGISTERED ATTENDEE first!");
                return;
            }
            int id = (int) rtmodel.getValueAt(row, 0);
            
            AttendeeList found = registered.search(id);
            if(found == null || !"Yes".equals(found.checkedIn)){
                JOptionPane.showMessageDialog(this, "Only CHECKED IN ATTENDEES can give feedback!!");
                return;
            }
            
            String input = JOptionPane.showInputDialog(this, "Rating (1 - 5)");
            if(input == null){
                return;
            }
            int rating;
            try{
                rating = Integer.parseInt(input.trim());
            }catch(NumberFormatException ex){
                JOptionPane.showMessageDialog(this, "the RATING must be a NUMBER!!");
                return;
            }
            if(rating < 1 || rating > 5){
                JOptionPane.showMessageDialog(this, "The RATING must be from 1 to 5!");
                return;
            }
            
            try{
                pst = con.prepareStatement("UPDATE attendee SET rating = ? WHERE id = ?");
                pst.setInt(1, rating);
                pst.setInt(2, id);
                pst.executeUpdate();
                loadAttendees();
            }catch (SQLException ex) {
                Logger.getLogger(attendees.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
}
