/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package project_dsa;

import java.awt.Color;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.*;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;

import java.time.*;//para sa DATE format na DD-MM-YYYY :)
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;

public class Event_Management_System extends JFrame implements ActionListener{
    
    private JLabel searchlbl, addeventlbl, namelbl, datelbl, categorylbl, atdlbl;
    private JTextField search, addname, adddate, addcategory, addcapacity;
    private JButton searchbtn, showallbtn, attendeesbtn, reportbtn, addeventbtn, updatebtn, deletebtn, clearbtn;
    private JComboBox categorysearch;
    private JTable table;
    private JPanel panel;
    private JScrollPane sp;
    private DefaultTableModel model;
    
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
    
    
    Event_Management_System(){
        Connect();
        setSize(940, 700);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setTitle("Event Management System");
        setLayout(null);
        setLocationRelativeTo(this);
        
           
        searchlbl = new JLabel("Search By: ");
        searchlbl.setBounds(10, 20, 65, 30);
        add(searchlbl);
        
        categorysearch = new JComboBox<>(new String[]{"Date DD-MM-YY", "Category"});
        categorysearch.setBounds(90, 23, 120, 25);
        add(categorysearch);
        
        search = new JTextField();
        search.setBounds(230, 23, 200, 25);
        add(search);
        
        searchbtn = new JButton("Search");
        searchbtn.setBounds(435, 25, 80, 20);
        searchbtn.addActionListener(this);
        add(searchbtn);
        
        showallbtn = new JButton("Show All");
        showallbtn.setBounds(520, 25, 100, 20);
        showallbtn.addActionListener(this);
        add(showallbtn);

        //go to attendees or reports page/file or what 
        
        attendeesbtn = new JButton("Go to Attendees");
        attendeesbtn.setBounds(630, 20, 130, 30);
        attendeesbtn.addActionListener(this);
        add(attendeesbtn);
        
        reportbtn = new JButton("Go to Reports");
        reportbtn.setBounds(770, 20, 140, 30);
        reportbtn.addActionListener(this);
        add(reportbtn);
        
        ///tables?

        model = new DefaultTableModel(new String[]{"ID", "Name", "Date", "Category", "Attendees"}, 0);
        
        table = new JTable(model);
        table.setBorder(BorderFactory.createLineBorder(Color.black));
        
        sp = new JScrollPane(table);
        sp.setBounds(10, 65, 900, 400);
        sp.setSize(900, 400);
        add(sp);
        
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1){
                int row = table.getSelectedRow();
                addname.setText(model.getValueAt(row, 1).toString());
                adddate.setText(model.getValueAt(row, 2).toString());
                addcategory.setText(model.getValueAt(row, 3).toString());
                addcapacity.setText(model.getValueAt(row, 4).toString());
            }
        });
        
        loadEvents();
        //add event
        
        addeventlbl = new JLabel("Add Event");
        addeventlbl.setBounds(35, 475, 100, 50);
        add(addeventlbl); 
        
        namelbl = new JLabel("Name:");
        namelbl.setBounds(50, 500, 100, 50);
        add(namelbl);
        
        datelbl = new JLabel("Date(DD-MM-YYYY):");
        datelbl.setBounds(320, 500, 130, 50);
        add(datelbl);
        
        categorylbl = new JLabel("Category :");
        categorylbl.setBounds(530, 500, 100, 50);
        add(categorylbl);
        
        atdlbl = new JLabel("Attendees :");
        atdlbl.setBounds(750, 500, 100, 50);
        add(atdlbl);
        
        addname = new JTextField();
        addname.setBounds(50, 545, 250, 25);
        add(addname);
        
        adddate = new JTextField();
        adddate.setBounds(320, 545, 190, 25);
        add(adddate);
        
        addcategory = new JTextField();
        addcategory.setBounds(530, 545, 200, 25);
        add(addcategory);
        
        addcapacity = new JTextField();
        addcapacity.setBounds(750, 545, 120, 25);
        add(addcapacity);
        
        addeventbtn = new JButton("Add");
        addeventbtn.setBounds(50, 585, 100, 30);
        addeventbtn.addActionListener(this);
        add(addeventbtn);
        
        updatebtn = new JButton("Update Selected");
        updatebtn.setBounds(170, 585, 130, 30);
        updatebtn.addActionListener(this);
        add(updatebtn);
        
        deletebtn = new JButton("Delete Selected");
        deletebtn.setBounds(320, 585, 130, 30);
        deletebtn.addActionListener(this);
        add(deletebtn);
        
        clearbtn = new JButton("Clear Form");
        clearbtn.setBounds(470, 585, 130, 30);
        clearbtn.addActionListener(this);
        add(clearbtn);
        
        panel = new JPanel();
        panel.setBounds(25, 485, 870, 140);
        panel.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        add(panel);
        
        
        
    }
    @Override
    public void actionPerformed(ActionEvent e) {
        
        if(e.getSource() == attendeesbtn){
            attendees app = new attendees();
            app.setVisible(true);
            dispose();
        }else if (e.getSource() == reportbtn){
            Reports app = new Reports();
            app.setVisible(true);
            dispose();
        }else if (e.getSource() == showallbtn){
            loadEvents();
        }else if(e.getSource() == addeventbtn){
            if(addname.getText().isEmpty() || adddate.getText().isEmpty() || addcategory.getText().isEmpty() || addcapacity.getText().isEmpty()){
                JOptionPane.showMessageDialog(this, "Please FILL all the fields");
                return;
            }
            if(!isValidDate(adddate.getText().trim())){
                    JOptionPane.showMessageDialog(this, "Please set the date in the RIGHT order (DD-MM-YYYY)/n example: 01-01-2001");
                    return;
                }
            
            int attendees;
            try{
                attendees = Integer.parseInt(addcapacity.getText());
            }catch(NumberFormatException ex){
                JOptionPane.showMessageDialog(this, "The ATTENDEES must be a NUMBER!");
                return;
            }
            
            String sql = "INSERT INTO evt (name, date, category, attendees) VALUES (?, ?, ? ,? )";
            try{
                pst = con.prepareStatement(sql);
                pst.setString(1, addname.getText());
                pst.setString(2, adddate.getText());
                pst.setString(3, addcategory.getText());
                pst.setInt(4, attendees);
                pst.executeUpdate();
                
                JOptionPane.showMessageDialog(this, "Event SUCCESSFULLY added!");
                loadEvents();
                clearbtn.doClick();// to clear the filled fields 
            }catch (SQLException ex) {
            Logger.getLogger(Event_Management_System.class.getName()).log(Level.SEVERE, null, ex);
        }
        }else if(e.getSource() == updatebtn){
            int row = table.getSelectedRow();
            if (row == -1){
                JOptionPane.showMessageDialog(this, "Please SELECT event first!");
                return;
            }
            
                if(!isValidDate(adddate.getText().trim())){
                    JOptionPane.showMessageDialog(this, "Please set the date in the RIGHT order (DD-MM-YYYY)/n example: 01-01-2001");
                    return;
                }
            int id = (int) model.getValueAt(row, 0);
            
            int attendees;
            try{
                attendees = Integer.parseInt(addcapacity.getText());
            }catch(NumberFormatException ex){
                JOptionPane.showMessageDialog(this, "The ATTENDEES must be a NUMBER!");
                return;
            }
            
            String sql = "UPDATE evt SET name = ?, date = ?, category = ?, attendees = ? WHERE eventid = ?";
            try{
                pst = con.prepareStatement(sql);
                pst.setString(1, addname.getText());
                pst.setString(2, adddate.getText());
                pst.setString(3, addcategory.getText());
                pst.setInt(4, Integer.parseInt(addcapacity.getText()));
                pst.setInt(5, id);
                pst.executeUpdate();
                
                JOptionPane.showMessageDialog(this, "Event SUCCESSFULLY updated!!");
                loadEvents();
            }catch (SQLException ex) {
            Logger.getLogger(Event_Management_System.class.getName()).log(Level.SEVERE, null, ex);
            }
        }else if(e.getSource() == deletebtn){
            int row = table.getSelectedRow();
            if(row == -1){
                JOptionPane.showMessageDialog(this, "PLease select event first!!");
                return;
            }
            int id = (int) model.getValueAt(row, 0);
            
            int confirm = JOptionPane.showConfirmDialog(this, "DELETE this event?", "Confirm", JOptionPane.YES_NO_OPTION);
            if(confirm != JOptionPane.YES_OPTION){
                return;
            }
            
            String sql = "DELETE FROM evt WHERE eventid = ?";
            try{
                pst = con.prepareStatement(sql);
                pst.setInt(1, id);
                pst.executeUpdate();
                loadEvents();
                clearbtn.doClick();
            }catch (SQLException ex) {
            Logger.getLogger(Event_Management_System.class.getName()).log(Level.SEVERE, null, ex);
            }
            
        }else if(e.getSource() == clearbtn){
            addname.setText("");
            adddate.setText("");
            addcategory.setText("");
            addcapacity.setText("");
            table.clearSelection();
        }else if(e.getSource() == searchbtn){
            searchEvt();
        }
    }
    
    public static void main(String []args){ 
        Event_Management_System app = new Event_Management_System();
        app.setVisible(true);
    }
    
    private void loadEvents(){
            model.setRowCount(0);
            events = new evtlist();
            
            String sql = "SELECT eventid, name, date, category, attendees FROM evt"; 
            try{
                pst = con.prepareStatement(sql);
                rs = pst.executeQuery();
                
                while(rs.next()){
                    events.add(rs.getInt("eventid"), rs.getString("name"), rs.getString("date"), rs.getString("category"), rs.getInt("attendees"));
                    model.addRow(new Object[]{
                    rs.getInt("eventid"),
                    rs.getString("name"),
                    rs.getString("date"),
                    rs.getString("category"),
                    rs.getInt("attendees")
                    });
                }
            } catch (SQLException ex) {
            Logger.getLogger(Event_Management_System.class.getName()).log(Level.SEVERE, null, ex);
        }
        }
    
    private boolean isValidDate(String date){
        try{
            DateTimeFormatter format = DateTimeFormatter.ofPattern("dd-MM-uuuu").withResolverStyle(ResolverStyle.STRICT);//nag error ang yyyy then uuuu based sa google.
            LocalDate.parse(date, format);
            return true;
        }catch(DateTimeException ex){
            return false;
        }
    }
    
    private evtlist events = new evtlist();
    
    private void searchEvt(){
        String text = search.getText().trim();
        evtlist result;
        
        if(text.isEmpty()){
            JOptionPane.showMessageDialog(this, "Please type something to search");
            return;
        }
        
        if(categorysearch.getSelectedItem().toString().equals("Category")){
            result = events.searchByCategory(text);
        }
        else{
                if(!isValidDate(adddate.getText().trim())){
                    JOptionPane.showMessageDialog(this, "Please set the date in the RIGHT order (DD-MM-YYYY)/n example: 01-01-2001");
                    return;
                }
                result = events.searchByDate(text);
        }
        
        model.setRowCount(0);
        EventNode current =  result.head;
        while(current != null){
            model.addRow(new Object[]{
            current.id, current.name, current.date, current.category, current.attendees
        });
        current = current.next;
        }
        
        if(result.size == 0){
            JOptionPane.showMessageDialog(this, "No EVENTS found.");
        }
    }
    
}
