import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class CrimeRecordsApp extends Frame implements ActionListener {
    TextField tfId, tfName, tfType, tfDate, tfLocation;
    TextArea taDescription;
    Button btnAdd, btnUpdate, btnDelete, btnView, btnClear;
    TextArea taOutput;

    Connection conn;
    PreparedStatement pst;
    ResultSet rs;

    public CrimeRecordsApp() {
        setTitle("Crime Records Management System");
        setSize(600, 600);
        setLayout(new FlowLayout());
        setBackground(new Color(245, 245, 245));

        Label l1 = new Label("Criminal ID :");
        tfId = new TextField(5);

        Label l2 = new Label("Name:");
        tfName = new TextField(20);

        Label l3 = new Label("Crime Type:");
        tfType = new TextField(15);

        Label l4 = new Label("Crime Date (YYYY-MM-DD):");
        tfDate = new TextField(10);

        Label l5 = new Label("Location:");
        tfLocation = new TextField(20);

        Label l6 = new Label("Description:");
        taDescription = new TextArea(3, 40);

        btnAdd = new Button("Add Record");
        btnUpdate = new Button("Update Record");
        btnDelete = new Button("Delete Record");
        btnView = new Button("View Records");
        btnClear = new Button("Clear Fields");

        taOutput = new TextArea(15, 65);
        taOutput.setEditable(false);

        add(l1); add(tfId);
        add(l2); add(tfName);
        add(l3); add(tfType);
        add(l4); add(tfDate);
        add(l5); add(tfLocation);
        add(l6); add(taDescription);
        add(btnAdd); add(btnUpdate); add(btnDelete); add(btnView); add(btnClear);
        add(taOutput);

        btnAdd.addActionListener(this);
        btnUpdate.addActionListener(this);
        btnDelete.addActionListener(this);
        btnView.addActionListener(this);
        btnClear.addActionListener(this);

        connect();

        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                try { if (conn != null) conn.close(); } catch (Exception ex) {}
                System.exit(0);
            }
        });

        setVisible(true);
    }

    public void connect() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            conn = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/crimerecords",
                "root",
                "root"
            );
        } catch (Exception e) {
            taOutput.setText("Database connection failed: " + e.getMessage());
        }
    }

    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnAdd) addRecord();
        else if (e.getSource() == btnUpdate) updateRecord();
        else if (e.getSource() == btnDelete) deleteRecord();
        else if (e.getSource() == btnView) viewRecords();
        else if (e.getSource() == btnClear) clearFields();
    }

    void addRecord() {
        try {
            pst = conn.prepareStatement("INSERT INTO crimes (criminal_name, crime_type, crime_date, location, description) VALUES (?, ?, ?, ?, ?)");
            pst.setString(1, tfName.getText());
            pst.setString(2, tfType.getText());
            pst.setString(3, tfDate.getText());
            pst.setString(4, tfLocation.getText());
            pst.setString(5, taDescription.getText());
            pst.executeUpdate();
            taOutput.setText("✅ Record Added Successfully!");
        } catch (Exception ex) {
            taOutput.setText("Error: " + ex.getMessage());
        }
    }

    void updateRecord() {
        try {
            pst = conn.prepareStatement("UPDATE crimes SET criminal_name=?, crime_type=?, crime_date=?, location=?, description=? WHERE id=?");
            pst.setString(1, tfName.getText());
            pst.setString(2, tfType.getText());
            pst.setString(3, tfDate.getText());
            pst.setString(4, tfLocation.getText());
            pst.setString(5, taDescription.getText());
            pst.setInt(6, Integer.parseInt(tfId.getText()));
            int rows = pst.executeUpdate();
            taOutput.setText(rows > 0 ? "✅ Record Updated Successfully!" : "⚠️ Record Not Found!");
        } catch (Exception ex) {
            taOutput.setText("Error: " + ex.getMessage());
        }
    }

    void deleteRecord() {
        try {
            pst = conn.prepareStatement("DELETE FROM crimes WHERE id=?");
            pst.setInt(1, Integer.parseInt(tfId.getText()));
            int rows = pst.executeUpdate();
            taOutput.setText(rows > 0 ? "🗑️ Record Deleted Successfully!" : "⚠️ Record Not Found!");
        } catch (Exception ex) {
            taOutput.setText("Error: " + ex.getMessage());
        }
    }

    void viewRecords() {
        try {
            pst = conn.prepareStatement("SELECT * FROM crimes");
            rs = pst.executeQuery();
            StringBuilder sb = new StringBuilder();

            sb.append(String.format("%-5s %-20s %-15s %-12s %-20s %-30s\n",
                    "ID", "Name", "Type", "Date", "Location", "Description"));
            sb.append("--------------------------------------------------------------------------------------------\n");

            while (rs.next()) {
                sb.append(String.format("%-5d %-20s %-15s %-12s %-20s %-30s\n",
                        rs.getInt("id"),
                        rs.getString("criminal_name"),
                        rs.getString("crime_type"),
                        rs.getDate("crime_date"),
                        rs.getString("location"),
                        rs.getString("description")));
            }

            taOutput.setText(sb.toString());
        } catch (Exception ex) {
            taOutput.setText("Error: " + ex.getMessage());
        }
    }


    void clearFields() {
        tfId.setText("");
        tfName.setText("");
        tfType.setText("");
        tfDate.setText("");
        tfLocation.setText("");
        taDescription.setText("");
        taOutput.setText("");
    }

    public static void main(String[] args) {
        new CrimeRecordsApp();
    }
}