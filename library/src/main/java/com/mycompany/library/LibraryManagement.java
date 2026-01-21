package com.mycompany.library;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.sql.*;

public class LibraryManagement extends JFrame {

    JTable table;
    JTextField txtBook, txtAuthor, txtCategory, txtStudent, txtPhone;

    JComboBox<String> borDay, borMonth, borYear;
    JComboBox<String> retDay, retMonth, retYear;

    JButton btnAdd, btnUpdate, btnDelete, btnClear, btnRefresh;

    Color primaryColor   = new Color(52, 152, 219);
    Color secondaryColor = new Color(245, 248, 250);
    Color headerColor    = new Color(33, 150, 243);

    public LibraryManagement() {
        initUI();
        loadDateCombos();
        loadTable();
    }

    private Connection getCon() throws Exception {
        return DriverManager.getConnection(
            "jdbc:mysql://localhost:3306/library1?useSSL=false&serverTimezone=UTC",
            "root",
            "jesusjerin25"
        );
    }

    private void initUI() {
        setTitle("Library Management System");
        setSize(1200, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10,10));
        getContentPane().setBackground(secondaryColor);

        // ===== HEADER =====
        JPanel header = new JPanel();
        header.setBackground(headerColor);
        JLabel title = new JLabel("📚 Library Management System");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(Color.WHITE);
        header.add(title);
        add(header, BorderLayout.NORTH);

        // ===== TABLE =====
        table = new JTable(new DefaultTableModel(
            new Object[][]{},
            new String[]{"ID","Book Name","Author","Category","Borrow Date","Return Date","Student Name","Phone"}
        ));

        table.setRowHeight(28);
        table.setSelectionBackground(primaryColor);

        JScrollPane sp = new JScrollPane(table);

        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBorder(new TitledBorder("Books Records"));
        tablePanel.add(sp);

        // ===== FORM =====
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(new TitledBorder("Issue Book"));

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(8,8,8,8);
        g.fill = GridBagConstraints.HORIZONTAL;

        JLabel[] labels = {
            new JLabel("Book Name:"),
            new JLabel("Author:"),
            new JLabel("Category:"),
            new JLabel("Borrow Date:"),
            new JLabel("Return Date:"),
            new JLabel("Student Name:"),
            new JLabel("Phone:")
        };

        txtBook = new JTextField(18);
        txtAuthor = new JTextField(18);
        txtCategory = new JTextField(18);
        txtStudent = new JTextField(18);
        txtPhone = new JTextField(18);

        borDay = new JComboBox<>(); borMonth = new JComboBox<>(); borYear = new JComboBox<>();
        retDay = new JComboBox<>(); retMonth = new JComboBox<>(); retYear = new JComboBox<>();

        Component[] fields = {
            txtBook,
            txtAuthor,
            txtCategory,
            datePanel(borDay,borMonth,borYear),
            datePanel(retDay,retMonth,retYear),
            txtStudent,
            txtPhone
        };

        for(int i=0;i<labels.length;i++){
            g.gridx = 0; g.gridy = i;
            formPanel.add(labels[i], g);
            g.gridx = 1;
            formPanel.add(fields[i], g);
        }

        // ===== BUTTONS =====
        JPanel btnPanel = new JPanel();

        btnAdd = new JButton("➕ Add");
        btnUpdate = new JButton("✏ Update");
        btnDelete = new JButton("🗑 Delete");
        btnClear = new JButton("🧹 Clear");
        btnRefresh = new JButton("🔄 Refresh");

        btnPanel.add(btnAdd);
        btnPanel.add(btnUpdate);
        btnPanel.add(btnDelete);
        btnPanel.add(btnClear);
        btnPanel.add(btnRefresh);

        JPanel center = new JPanel(new BorderLayout(10,10));
        center.add(tablePanel, BorderLayout.CENTER);
        center.add(formPanel, BorderLayout.EAST);

        add(center, BorderLayout.CENTER);
        add(btnPanel, BorderLayout.SOUTH);

        // ===== EVENTS =====
        btnRefresh.addActionListener(e -> loadTable());
        btnClear.addActionListener(e -> clearForm());
        btnAdd.addActionListener(e -> addRecord());
        btnUpdate.addActionListener(e -> updateRecord());
        btnDelete.addActionListener(e -> deleteRecord());
        table.getSelectionModel().addListSelectionListener(e -> fillForm());
    }

    private JPanel datePanel(JComboBox<String> d, JComboBox<String> m, JComboBox<String> y){
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT,5,0));
        p.add(d); p.add(m); p.add(y);
        return p;
    }

    private void loadDateCombos(){
        for(int i=1;i<=31;i++){
            String v = String.format("%02d", i);
            borDay.addItem(v); retDay.addItem(v);
        }
        for(int i=1;i<=12;i++){
            String v = String.format("%02d", i);
            borMonth.addItem(v); retMonth.addItem(v);
        }

        int currentYear = java.time.Year.now().getValue();
        for(int i=currentYear;i>=2000;i--){
            borYear.addItem(String.valueOf(i));
            retYear.addItem(String.valueOf(i));
        }
    }

    private String getBorrowDate(){
        return borYear.getSelectedItem()+"-"+borMonth.getSelectedItem()+"-"+borDay.getSelectedItem();
    }

    private String getReturnDate(){
        return retYear.getSelectedItem()+"-"+retMonth.getSelectedItem()+"-"+retDay.getSelectedItem();
    }

    // ===== LOAD TABLE =====
    private void loadTable(){
        DefaultTableModel m = (DefaultTableModel)table.getModel();
        m.setRowCount(0);
        try(Connection c = getCon()){
            ResultSet rs = c.createStatement().executeQuery("SELECT * FROM books");
            while(rs.next()){
                m.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("book_name"),
                    rs.getString("author"),
                    rs.getString("category"),
                    rs.getString("borrow_date"),
                    rs.getString("return_date"),
                    rs.getString("student_name"),
                    rs.getString("phone")
                });
            }
        }catch(Exception e){
            JOptionPane.showMessageDialog(this,e.getMessage());
        }
    }

    // ===== ADD =====
    private void addRecord(){
        try(Connection c = getCon()){
            PreparedStatement p = c.prepareStatement(
                "INSERT INTO books(book_name,author,category,borrow_date,return_date,student_name,phone) VALUES(?,?,?,?,?,?,?)");
            p.setString(1, txtBook.getText());
            p.setString(2, txtAuthor.getText());
            p.setString(3, txtCategory.getText());
            p.setString(4, getBorrowDate());
            p.setString(5, getReturnDate());
            p.setString(6, txtStudent.getText());
            p.setString(7, txtPhone.getText());
            p.executeUpdate();

            JOptionPane.showMessageDialog(this,"Book record added!");
            loadTable();
            clearForm();
        }catch(Exception e){
            JOptionPane.showMessageDialog(this,e.getMessage());
        }
    }

    private void updateRecord(){
        int r = table.getSelectedRow();
        if(r==-1) return;

        int id = Integer.parseInt(table.getValueAt(r,0).toString());

        try(Connection c = getCon()){
            PreparedStatement p = c.prepareStatement(
                "UPDATE books SET book_name=?,author=?,category=?,borrow_date=?,return_date=?,student_name=?,phone=? WHERE id=?");
            p.setString(1, txtBook.getText());
            p.setString(2, txtAuthor.getText());
            p.setString(3, txtCategory.getText());
            p.setString(4, getBorrowDate());
            p.setString(5, getReturnDate());
            p.setString(6, txtStudent.getText());
            p.setString(7, txtPhone.getText());
            p.setInt(8, id);
            p.executeUpdate();

            JOptionPane.showMessageDialog(this,"Record updated!");
            loadTable();
        }catch(Exception e){
            JOptionPane.showMessageDialog(this,e.getMessage());
        }
    }

    private void deleteRecord(){
        int r = table.getSelectedRow();
        if(r==-1) return;

        int id = Integer.parseInt(table.getValueAt(r,0).toString());

        try(Connection c = getCon()){
            PreparedStatement p = c.prepareStatement("DELETE FROM books WHERE id=?");
            p.setInt(1,id);
            p.executeUpdate();

            JOptionPane.showMessageDialog(this,"Record deleted!");
            loadTable();
            clearForm();
        }catch(Exception e){
            JOptionPane.showMessageDialog(this,e.getMessage());
        }
    }

    private void fillForm(){
        int r = table.getSelectedRow(); if(r==-1) return;

        txtBook.setText(table.getValueAt(r,1).toString());
        txtAuthor.setText(table.getValueAt(r,2).toString());
        txtCategory.setText(table.getValueAt(r,3).toString());
        txtStudent.setText(table.getValueAt(r,6).toString());
        txtPhone.setText(table.getValueAt(r,7).toString());
    }

    private void clearForm(){
        txtBook.setText("");
        txtAuthor.setText("");
        txtCategory.setText("");
        txtStudent.setText("");
        txtPhone.setText("");
        table.clearSelection();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LibraryManagement().setVisible(true));
    }
}
