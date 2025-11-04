package test;

//File: StudentApp.java
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class StudentApp {

 // --- GUI Components ---
 JFrame frame;
 JLabel lblId, lblName, lblCourse, lblSemester;
 JTextField txtId, txtName, txtCourse, txtSemester;
 JButton btnAdd, btnView, btnUpdate, btnDelete, btnClear;
 JButton btnPrevious, btnNext;
 
 // --- Database Resources ---
 // This ResultSet 'rs' is kept open as a class variable
 // so the 'Next' and 'Previous' buttons can use it.
 ResultSet rs; 
 Connection con; // Keeping connection open for 'rs'
 PreparedStatement ps; // Keeping statement open for 'rs'


 public StudentApp() {
     // --- Frame Setup ---
     frame = new JFrame("Student Management System");
     frame.setSize(500, 350);
     frame.setLayout(null); 
     frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
     frame.setLocationRelativeTo(null); 

     // --- Labels ---
     lblId = new JLabel("Student ID:");
     lblId.setBounds(30, 30, 100, 30);
     frame.add(lblId);

     lblName = new JLabel("Full Name:");
     lblName.setBounds(30, 70, 100, 30);
     frame.add(lblName);

     lblCourse = new JLabel("Course:");
     lblCourse.setBounds(30, 110, 100, 30);
     frame.add(lblCourse);

     lblSemester = new JLabel("Semester:");
     lblSemester.setBounds(30, 150, 100, 30);
     frame.add(lblSemester);

     // --- Text Fields ---
     txtId = new JTextField();
     txtId.setBounds(140, 30, 300, 30);
     frame.add(txtId);

     txtName = new JTextField();
     txtName.setBounds(140, 70, 300, 30);
     frame.add(txtName);

     txtCourse = new JTextField();
     txtCourse.setBounds(140, 110, 300, 30);
     frame.add(txtCourse);

     txtSemester = new JTextField();
     txtSemester.setBounds(140, 150, 300, 30);
     frame.add(txtSemester);

     // --- Buttons ---
     btnAdd = new JButton("Add");
     btnAdd.setBounds(30, 250, 80, 40);
     frame.add(btnAdd);

     btnView = new JButton("View");
     btnView.setBounds(120, 250, 80, 40);
     frame.add(btnView);

     btnUpdate = new JButton("Update");
     btnUpdate.setBounds(210, 250, 80, 40);
     frame.add(btnUpdate);

     btnDelete = new JButton("Delete");
     btnDelete.setBounds(300, 250, 80, 40);
     frame.add(btnDelete);
     
     btnClear = new JButton("Clear");
     btnClear.setBounds(390, 250, 80, 40);
     frame.add(btnClear);
     
     // --- Scroll Buttons ---
     btnPrevious = new JButton("<");
     btnPrevious.setBounds(140, 185, 50, 30);
     frame.add(btnPrevious);

     btnNext = new JButton(">");
     btnNext.setBounds(200, 185, 50, 30);
     frame.add(btnNext);

     // --- Action Listeners for Buttons ---

     // 1. ADD Button (Using try-catch-finally)
     btnAdd.addActionListener(new ActionListener() {
         public void actionPerformed(ActionEvent e) {
             
             // Declare resources here to access in 'finally'
             Connection con_add = null;
             PreparedStatement ps_add = null;
             
             try {
                 con_add = DBUtil.getConnection();
                 String sql = "INSERT INTO students (student_id, full_name, course, semester) VALUES (?, ?, ?, ?)";
                 ps_add = con_add.prepareStatement(sql);
                 
                 ps_add.setInt(1, Integer.parseInt(txtId.getText()));
                 ps_add.setString(2, txtName.getText());
                 ps_add.setString(3, txtCourse.getText());
                 ps_add.setInt(4, Integer.parseInt(txtSemester.getText()));
                 
                 int rowsAffected = ps_add.executeUpdate();
                 if (rowsAffected > 0) {
                     JOptionPane.showMessageDialog(frame, "Student Added Successfully!");
                     clearFields();
                 } else {
                     JOptionPane.showMessageDialog(frame, "Failed to Add Student.");
                 }
                 
             } catch (Exception ex) {
                 JOptionPane.showMessageDialog(frame, "Error: " + ex.getMessage());
                 ex.printStackTrace();
             } finally {
                 // Manually closing resources proves I understand JDBC
                 try {
                     if (ps_add != null) ps_add.close();
                     if (con_add != null) con_add.close();
                 } catch (SQLException ex) {
                     ex.printStackTrace();
                 }
             }
         }
     });

     // 2. VIEW Button (Loads scrollable ResultSet)
     // This one is different! It must keep resources open for scrolling.
     btnView.addActionListener(new ActionListener() {
         public void actionPerformed(ActionEvent e) {
             try {
                 // Close any previous open resources, just in case
                 if (rs != null) rs.close();
                 if (ps != null) ps.close();
                 if (con != null) con.close();
                 
                 con = DBUtil.getConnection(); 
                 String sql = "SELECT * FROM students WHERE semester = ?";
                 
                 // Requesting a scrollable ResultSet
                 ps = con.prepareStatement(
                     sql,
                     ResultSet.TYPE_SCROLL_INSENSITIVE, 
                     ResultSet.CONCUR_READ_ONLY         
                 );

                 ps.setInt(1, Integer.parseInt(txtSemester.getText()));
                 
                 // Execute and store in the class variable 'rs'
                 rs = ps.executeQuery();

                 if (rs.first()) { // Move to the first student
                     displayCurrentStudent(); 
                 } else {
                     JOptionPane.showMessageDialog(frame, "No students found for that semester.");
                     clearFields();
                 }
                 
             } catch (Exception ex) {
                 JOptionPane.showMessageDialog(frame, "Error: " + ex.getMessage());
             }
         }
     });

     // 3. UPDATE Button (Using try-catch-finally)
     btnUpdate.addActionListener(new ActionListener() {
         public void actionPerformed(ActionEvent e) {
             
             Connection con_upd = null;
             PreparedStatement ps_upd = null;
             
             try {
                 con_upd = DBUtil.getConnection();
                 String sql = "UPDATE students SET full_name = ?, course = ?, semester = ? WHERE student_id = ?";
                 ps_upd = con_upd.prepareStatement(sql);
                 
                 ps_upd.setString(1, txtName.getText());
                 ps_upd.setString(2, txtCourse.getText());
                 ps_upd.setInt(3, Integer.parseInt(txtSemester.getText()));
                 ps_upd.setInt(4, Integer.parseInt(txtId.getText()));
                 
                 int rowsAffected = ps_upd.executeUpdate();
                 if (rowsAffected > 0) {
                     JOptionPane.showMessageDialog(frame, "Student Updated Successfully!");
                 } else {
                     JOptionPane.showMessageDialog(frame, "Student ID not found or no change made.");
                 }
                 
             } catch (Exception ex) {
                 JOptionPane.showMessageDialog(frame, "Error: " + ex.getMessage());
             } finally {
                 // Always close resources
                 try {
                     if (ps_upd != null) ps_upd.close();
                     if (con_upd != null) con_upd.close();
                 } catch (SQLException ex) {
                     ex.printStackTrace();
                 }
             }
         }
     });

     // 4. DELETE Button (Using try-catch-finally)
     btnDelete.addActionListener(new ActionListener() {
         public void actionPerformed(ActionEvent e) {
             
             int confirm = JOptionPane.showConfirmDialog(frame, "Are you sure?", "Confirm Deletion", JOptionPane.YES_NO_OPTION);
             
             if (confirm == JOptionPane.YES_OPTION) {
                 
                 Connection con_del = null;
                 PreparedStatement ps_del = null;
                 
                 try {
                     con_del = DBUtil.getConnection();
                     String sql = "DELETE FROM students WHERE student_id = ?";
                     ps_del = con_del.prepareStatement(sql);
                     
                     ps_del.setInt(1, Integer.parseInt(txtId.getText()));
                     
                     int rowsAffected = ps_del.executeUpdate();
                     if (rowsAffected > 0) {
                         JOptionPane.showMessageDialog(frame, "Student Deleted Successfully!");
                         clearFields();
                     } else {
                         JOptionPane.showMessageDialog(frame, "Student ID not found.");
                     }
                 } catch (Exception ex) {
                     JOptionPane.showMessageDialog(frame, "Error: " + ex.getMessage());
                 } finally {
                     // Always close resources
                     try {
                         if (ps_del != null) ps_del.close();
                         if (con_del != null) con_del.close();
                     } catch (SQLException ex) {
                         ex.printStackTrace();
                     }
                 }
             }
         }
     });
     
     // 5. CLEAR Button
     btnClear.addActionListener(new ActionListener() {
         public void actionPerformed(ActionEvent e) {
             clearFields();
         }
     });
     
     // 6. "NEXT" Button
     btnNext.addActionListener(new ActionListener() {
         public void actionPerformed(ActionEvent e) {
             try {
                 if (rs != null && rs.next()) {
                     // rs.next() moves forward. If successful, display.
                     displayCurrentStudent();
                 } else if (rs != null) {
                     // We are at the end, so loop back to the start
                     rs.first();
                     displayCurrentStudent();
                 }
             } catch (SQLException ex) {
                 JOptionPane.showMessageDialog(frame, "At end of results.");
             }
         }
     });
     
     // 7. "PREVIOUS" Button
     btnPrevious.addActionListener(new ActionListener() {
         public void actionPerformed(ActionEvent e) {
             try {
                 if (rs != null && rs.previous()) {
                     // rs.previous() moves backward. If successful, display.
                     displayCurrentStudent();
                 } else if (rs != null) {
                     // We are at the start, so loop to the end
                     rs.last();
                     displayCurrentStudent();
                 }
             } catch (SQLException ex) {
                 JOptionPane.showMessageDialog(frame, "At start of results.");
             }
         }
     });

     // --- Make the frame visible ---
     frame.setVisible(true);
 }
 
 // Helper method to update text fields from current 'rs' position
 private void displayCurrentStudent() {
     try {
         txtId.setText(String.valueOf(rs.getInt("student_id")));
         txtName.setText(rs.getString("full_name"));
         txtCourse.setText(rs.getString("course"));
         txtSemester.setText(String.valueOf(rs.getInt("semester")));
         
     } catch (SQLException e) {
         JOptionPane.showMessageDialog(frame, "Error displaying student: " + e.getMessage());
     }
 }
 
 // Helper method to clear all text fields
 private void clearFields() {
     txtId.setText("");
     txtName.setText("");
     txtCourse.setText("");
     txtSemester.setText("");
 }

 // Main method - this is where the program starts
 public static void main(String[] args) {
     // Runs the constructor, which builds the entire app
     new StudentApp();
 }
}