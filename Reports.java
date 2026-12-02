/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package project_dsa;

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

public class Reports extends JFrame implements ActionListener{
    
    private JLabel evtlbl;
    private JButton attrepbtn, fbrepbtn, evtmainbtn, attdsbtn;
    private JComboBox evtcbb;
    private JTextArea report;
    private JScrollPane reportspane;
    
    
    Connection con;
    PreparedStatement pst;
    ResultSet rs;
    
    private void Connect(){
        
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            con = DriverManager.getConnection("jdbc:mysql://localhost:3306/event_management","root","");
            
        } catch (ClassNotFoundException ex) {
            Logger.getLogger(Event_Management_System.class.getName()).log(Level.SEVERE, null, ex);
        } catch (SQLException ex) {
            Logger.getLogger(Event_Management_System.class.getName()).log(Level.SEVERE, null, ex);
        }
        
    }
    
    Reports(){
        Connect();
        
        setSize(940, 660);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(null);
        setTitle("Reports");
        
        evtlbl = new JLabel("Event: ");
        evtlbl.setBounds(15, 10, 50, 30);
        add(evtlbl);
        
        evtcbb = new JComboBox<>();
        evtcbb.setBounds(65, 15, 160, 25);
        add(evtcbb);
        
        attrepbtn = new JButton("Attendance Report");
        attrepbtn.setBounds(235, 15, 150, 25);
        attrepbtn.addActionListener(this);
        add(attrepbtn);
        
        fbrepbtn = new JButton("Feedback Report");
        fbrepbtn.setBounds(400, 15, 150, 25);
        fbrepbtn.addActionListener(this);
        add(fbrepbtn);
        
        //report
        report = new JTextArea();
        report.setEditable(false);
        report.setText("No report yet.");
        
        
        reportspane = new JScrollPane(report);
        reportspane.setBounds(10, 65, 900, 520);
        reportspane.setSize(900,520);
        add(reportspane);
        
        //button para maka balik sa eventmngmntsys or attendees
        evtmainbtn = new JButton("Back to Event");
        evtmainbtn.setBounds(620, 10, 130, 30);
        evtmainbtn.addActionListener(this);
        add(evtmainbtn);
        
        attdsbtn = new JButton("Back to Attendees");
        attdsbtn.setBounds(760, 10, 140, 30);
        attdsbtn.addActionListener(this);
        add(attdsbtn);
        
            
        loadEventList();
}

    @Override
    public void actionPerformed(ActionEvent e) {
        
        if(e.getSource() == evtmainbtn){
            Event_Management_System app = new Event_Management_System();
            app.setVisible(true);
            dispose();
        }else if(e.getSource() == attdsbtn){
            attendees app = new attendees();
            app.setVisible(true);
            dispose();
        }else if (e.getSource() == attrepbtn){
            attendanceReport();
        }else if (e.getSource() == fbrepbtn){
            feedbackReport();
        }    
                
    }
    
    public void loadEventList(){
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
    
    private int getEventId(){
        if(evtcbb.getSelectedItem() == null){
        return -1;
        }
        String text = evtcbb.getSelectedItem().toString();
        return Integer.parseInt(text.split(" - ")[0]);
    }
    
    private void attendanceReport(){
        int eventid = getEventId();
        if (eventid == -1){
            JOptionPane.showMessageDialog(this, "Please select an EVENT first!");
            return;
        }
        
        String text = "ATTENDANCE REPORT\n";
        String list = "";
        int limit = 0;
        int registered = 0;
        int waiting = 0;
        int checkedin = 0;
        
        try{
            pst = con.prepareStatement("SELECT attendees FROM evt WHERE eventid = ?");
            pst.setInt(1, eventid);
            rs = pst.executeQuery();
            if(rs.next()){
                limit = rs.getInt("attendees");
            }
        }catch (SQLException ex) {
            Logger.getLogger(Reports.class.getName()).log(Level.SEVERE, null, ex);
        }
        
        try{
            pst = con.prepareStatement("SELECT name, email, priority, status, checkedin FROM attendee WHERE eventid = ? ORDER BY id");
            pst.setInt(1, eventid);
            rs = pst.executeQuery();
            
            while(rs.next()){
                if(rs.getString("status").equals("Registered")){
                    registered++;
                    if("Yes".equals(rs.getString("checkedin"))){
                        checkedin++;
                    }
                    list += rs.getString("name") + " (" + rs.getString("priority") + ") - " + rs.getString("email") + " - Checked in: " + rs.getString("checkedin") + "\n";
                }else{
                    waiting++;
                }
            }    
        }catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
                Logger.getLogger(attendees.class.getName()).log(Level.SEVERE, null, ex);
            }
        
        text += "Maximum Attendees: " + limit + "\n";
        text += "Registered: " + registered + "\n";
        text += "Checked In: " + checkedin + "\n";
        text += "Not Yet Checked In: " + (registered - checkedin) + "\n";
        text += "Waiting List: " + waiting + "\n";
        if(registered > 0){
            text += "Attendance rate: " + (checkedin * 100/ registered) + "%\n";
        }
        text += "\nREGISTERED ATTENDEES\n" + list;
        
        report.setText(text);
   }
    
    private void feedbackReport(){
        int eventid = getEventId();
        if(eventid == -1){
            JOptionPane.showMessageDialog(this, "Please Select an EVENT first!!");
            return;
        }
        
        String text = "FEEDBACK REPORT\n";
        text += "Event: " + evtcbb.getSelectedItem().toString() + "\n";
        String list = "";
        int total = 0, count = 0, nofeedback = 0;
        
        try{
            pst = con.prepareStatement("SELECT name, rating, checkedin FROM attendee WHERE eventid = ? AND status = 'Registered' ORDER BY id");
            pst.setInt(1, eventid);
            rs = pst.executeQuery();
            
            while(rs.next()){
                if(rs.getInt("rating") > 0){
                    count++;
                    total += rs.getInt("rating");
                    list += rs.getString("name") + " - " + rs.getInt("rating") + " / 5\n";
                }else if("Yes".equals(rs.getString("checkedin"))){
                    nofeedback++;
                }
            }
            
        }catch (SQLException ex) {
                Logger.getLogger(attendees.class.getName()).log(Level.SEVERE, null, ex);
            }
        
        text += "Feedback Received: " + count + "\n";
        text += "Checked in but no feedback yet: " + nofeedback + "\n";
        if(count > 0){
            double average  = (double) total / count;
            text += "Average Rating: " + String.format("%.1f", average) + " / 5\n";//for format yung %.1f
        }else{
            text += "Average Rating: NO FEEDBACK YET.\n";
        }
        text += "\nRATINGS:\n";
        text += list;
        
        report.setText(text);
    }
    
}

    
