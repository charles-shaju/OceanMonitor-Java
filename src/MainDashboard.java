/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
import java.sql.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.JOptionPane;
/**
 *
 * @author mr-cs
 */

class RegionItem {
    private int id;
    private String name;

    public RegionItem(int id, String name) {
        this.id = id;
        this.name = name;
    }

    public int getId() {
        return id;
    }

    @Override
    public String toString() {
        return name; // This is what the JComboBox will display on screen
    }
}
class BuoyItem {
    private int id;
    private String model;

    public BuoyItem(int id, String model) {
        this.id = id;
        this.model = model;
    }

    public int getId() { return id; }

    @Override
    public String toString() { return model; } // What shows in the dropdown
}

public class MainDashboard extends javax.swing.JFrame {
    private String currentUserRole;
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(MainDashboard.class.getName());
    

    /**
     * Creates new form MainDashboard
     */

public MainDashboard(String role) {
    initComponents();
    txtBuoyId.setVisible(false);
    txtSensorId.setVisible(false);
    this.currentUserRole = role;
    
    // Existing data loads
    loadRegions();
    loadBuoyData();
    
    // NEW data loads for the Sensor tab
    loadBuoyDropdown();
    loadAllSensors();
    loadAllUsers();
    applyRolePermissions(); 
}
    private void loadBuoyData() {
        // 1. Get the table model and clear existing rows
        DefaultTableModel model = (DefaultTableModel) tblBuoys.getModel();
        model.setRowCount(0); 

        // 2. Query the database
        String sql = "SELECT * FROM Buoys";

        try (Connection conn = DBConnection.connect();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            // 3. Loop through the results and add them to the table
            while (rs.next()) {
                Object[] row = {
                    rs.getInt("buoy_id"),
                    rs.getString("model_name"),
                    rs.getDouble("latitude"),
                    rs.getDouble("longitude"),
                    rs.getInt("region_id")
                };
                model.addRow(row);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading data: " + e.getMessage());
        }
        
    }
   private void applyRolePermissions() {
       
if (currentUserRole == null) {
        return; 
    }

    // --- NEW SECURITY CHECK: Hide the Admin Tab ---
    if (!currentUserRole.equals("Administrator")) {
        // If they are NOT an Admin, completely remove the 3rd tab (Index 2)
        // Change 'jTabbedPane1' if your tabbed pane has a different variable name!
        jTabbedPane1.remove(2); 
    }
    // ----------------------------------------------

    if (currentUserRole.equals("Researcher")) {
        // Read-Only mode: Disable Add/Update/Delete buttons
        btnAdd.setEnabled(false);
        btnUpdate.setEnabled(false);
        btnDelete.setEnabled(false);
        
        // Disable Sensor Tab Buttons
        btnAddSensor.setEnabled(false);
        btnUpdateSensor.setEnabled(false);
        btnDeleteSensor.setEnabled(false);
    } else if (currentUserRole.equals("Technician")) {
        // Can add/update, but cannot delete
        // btnDelete.setEnabled(false);
        // btnDeleteSensor.setEnabled(false);
    }
    // Administrator does nothing here, keeps all buttons enabled!
}
    // 1. Load Buoys into the Dropdown
private void loadBuoyDropdown() {
    cmbBuoy.removeAllItems();
    String sql = "SELECT buoy_id, model_name FROM Buoys";

    try (java.sql.Connection conn = DBConnection.connect();
         java.sql.Statement st = conn.createStatement();
         java.sql.ResultSet rs = st.executeQuery(sql)) {

        while (rs.next()) {
            cmbBuoy.addItem(new BuoyItem(rs.getInt("buoy_id"), rs.getString("model_name")));
        }
    } catch (Exception e) {
        e.printStackTrace();
    }
}

// 2. Load all Sensors into the Table
private void loadAllSensors() {
    javax.swing.table.DefaultTableModel model = (javax.swing.table.DefaultTableModel) tblSensors.getModel();
    model.setRowCount(0); 

    String sql = "SELECT sensor_id, sensor_type, serial_number, buoy_id FROM Sensors";

    try (java.sql.Connection conn = DBConnection.connect();
         java.sql.Statement st = conn.createStatement();
         java.sql.ResultSet rs = st.executeQuery(sql)) {

        while (rs.next()) {
            Object[] row = {
                String.valueOf(rs.getInt("sensor_id")),
                rs.getString("sensor_type"),
                rs.getString("serial_number"),
                String.valueOf(rs.getInt("buoy_id"))
            };
            model.addRow(row);
        }
    } catch (Exception e) {
        e.printStackTrace();
    }
}
    private void loadReadingsData(int selectedBuoyId) {
        System.out.println("DEBUG: Fetching readings for Buoy ID: " + selectedBuoyId);
    // 1. Get the table model and clear old data
    javax.swing.table.DefaultTableModel model = (javax.swing.table.DefaultTableModel) tblReadings.getModel();
    model.setRowCount(0); 

    // 2. Query to get child data based on the parent's ID
    String sql = "SELECT reading_id, water_temp, wave_height, timestamp FROM Readings WHERE buoy_id = ?";

    try (java.sql.Connection conn = DBConnection.connect();
         java.sql.PreparedStatement pst = conn.prepareStatement(sql)) {

        // 3. Bind the parent Buoy ID to the query
        pst.setInt(1, selectedBuoyId);
        java.sql.ResultSet rs = pst.executeQuery();

        // 4. Populate the second table
        while (rs.next()) {
            Object[] row = {
                rs.getInt("reading_id"),
                rs.getDouble("water_temp"),
                rs.getDouble("wave_height"),
                rs.getTimestamp("timestamp")
            };
            model.addRow(row);
        }
    } catch (Exception e) {
        javax.swing.JOptionPane.showMessageDialog(this, "Error loading readings: " + e.getMessage());
    }
}
    private void loadRegions() {
    cmbRegion.removeAllItems(); // Clear any existing items
    String sql = "SELECT region_id, region_name FROM Regions";

    try (java.sql.Connection conn = DBConnection.connect();
         java.sql.Statement st = conn.createStatement();
         java.sql.ResultSet rs = st.executeQuery(sql)) {

        while (rs.next()) {
            int id = rs.getInt("region_id");
            String name = rs.getString("region_name");
            
            // Add the custom object to the dropdown
            cmbRegion.addItem(new RegionItem(id, name));
        }
    } catch (Exception e) {
        javax.swing.JOptionPane.showMessageDialog(this, "Error loading regions: " + e.getMessage());
    }
}
    
    private void loadAllUsers() {
    javax.swing.table.DefaultTableModel model = (javax.swing.table.DefaultTableModel) tblUsers.getModel();
    model.setRowCount(0); 

    // We purposely exclude the password column for security
    String sql = "SELECT username, role FROM Users";

    try (java.sql.Connection conn = DBConnection.connect();
         java.sql.Statement st = conn.createStatement();
         java.sql.ResultSet rs = st.executeQuery(sql)) {

        while (rs.next()) {
            Object[] row = {
                rs.getString("username"),
                rs.getString("role")
            };
            model.addRow(row);
        }
    } catch (Exception e) {
        e.printStackTrace();
    }
}
    
    // ... rest of the generated code ...


    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jScrollPane2 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jTabbedPane1 = new javax.swing.JTabbedPane();
        jPanel1 = new javax.swing.JPanel();
        jPanel4 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblBuoys = new javax.swing.JTable();
        txtLat = new javax.swing.JTextField();
        btnDelete = new javax.swing.JButton();
        cmbRegion = new javax.swing.JComboBox<>();
        jLabel2 = new javax.swing.JLabel();
        btnUpdate = new javax.swing.JButton();
        txtLon = new javax.swing.JTextField();
        txtModel = new javax.swing.JTextField();
        jScrollPane3 = new javax.swing.JScrollPane();
        tblReadings = new javax.swing.JTable();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        txtBuoyId = new javax.swing.JTextField();
        btnAdd = new javax.swing.JButton();
        jPanel2 = new javax.swing.JPanel();
        txtSensorId = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        txtSensorType = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        txtSerialNumber = new javax.swing.JTextField();
        jLabel7 = new javax.swing.JLabel();
        cmbBuoy = new javax.swing.JComboBox<>();
        btnAddSensor = new javax.swing.JButton();
        btnDeleteSensor = new javax.swing.JButton();
        btnUpdateSensor = new javax.swing.JButton();
        jScrollPane4 = new javax.swing.JScrollPane();
        tblSensors = new javax.swing.JTable();
        btnClearSensor = new javax.swing.JButton();
        jPanel3 = new javax.swing.JPanel();
        txtManageUsername = new javax.swing.JTextField();
        cmbManageRole = new javax.swing.JComboBox<>();
        btnUpdateUser = new javax.swing.JButton();
        btnDeleteUser = new javax.swing.JButton();
        btnClearUser = new javax.swing.JButton();
        jScrollPane5 = new javax.swing.JScrollPane();
        tblUsers = new javax.swing.JTable();

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane2.setViewportView(jTable1);

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jLabel1.setText("Model Name:");

        tblBuoys.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "ID", "Model", "Latitude", "Longitude", "Region ID"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Integer.class, java.lang.Object.class, java.lang.Float.class, java.lang.Float.class, java.lang.Integer.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblBuoys.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblBuoysMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tblBuoys);

        btnDelete.setText("Delete Buoy");
        btnDelete.addActionListener(this::btnDeleteActionPerformed);

        jLabel2.setText("Latitude:");

        btnUpdate.setText("Update Buoy");
        btnUpdate.addActionListener(this::btnUpdateActionPerformed);

        tblReadings.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Readingt ID", "Water Temp", "Wave Heigth", "Timestamp"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane3.setViewportView(tblReadings);

        jLabel3.setText("Longitude:");

        jLabel4.setText("Region ID:");

        txtBuoyId.setEditable(false);
        txtBuoyId.addActionListener(this::txtBuoyIdActionPerformed);

        btnAdd.setText("Add Buoy");
        btnAdd.addActionListener(this::btnAddActionPerformed);

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addGap(88, 88, 88)
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel1)
                            .addComponent(jLabel2))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(txtLat)
                            .addComponent(txtModel, javax.swing.GroupLayout.PREFERRED_SIZE, 105, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(52, 52, 52)
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel4Layout.createSequentialGroup()
                                .addComponent(jLabel4)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(cmbRegion, 0, 163, Short.MAX_VALUE))
                            .addGroup(jPanel4Layout.createSequentialGroup()
                                .addComponent(jLabel3)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(txtLon)))
                        .addGap(38, 38, 38))
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addGap(17, 17, 17)
                        .addComponent(txtBuoyId, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnUpdate)
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addGap(8, 8, 8)
                        .addComponent(btnAdd))
                    .addComponent(btnDelete, javax.swing.GroupLayout.Alignment.TRAILING))
                .addGap(60, 60, 60))
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(37, 37, 37)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jScrollPane1)
                    .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 684, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap())
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel1)
                            .addComponent(txtModel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnAdd))
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel4Layout.createSequentialGroup()
                                .addGap(18, 18, 18)
                                .addComponent(btnUpdate))
                            .addGroup(jPanel4Layout.createSequentialGroup()
                                .addGap(10, 10, 10)
                                .addComponent(txtBuoyId, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel4Layout.createSequentialGroup()
                                .addGap(1, 1, 1)
                                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(jLabel2)
                                    .addComponent(txtLat, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                            .addGroup(jPanel4Layout.createSequentialGroup()
                                .addGap(18, 18, 18)
                                .addComponent(btnDelete))))
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel4)
                            .addComponent(cmbRegion, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(43, 43, 43)
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel3)
                            .addComponent(txtLon, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addGap(29, 29, 29)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 177, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 187, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(34, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 796, Short.MAX_VALUE)
            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(jPanel1Layout.createSequentialGroup()
                    .addContainerGap()
                    .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addContainerGap()))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 567, Short.MAX_VALUE)
            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(jPanel1Layout.createSequentialGroup()
                    .addContainerGap()
                    .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
        );

        jTabbedPane1.addTab("Buoy Management", jPanel1);

        txtSensorId.setEditable(false);

        jLabel5.setText("Sensor Type:");

        txtSensorType.setColumns(10);
        txtSensorType.addActionListener(this::txtSensorTypeActionPerformed);

        jLabel6.setText("Serial No:");

        txtSerialNumber.setColumns(10);
        txtSerialNumber.addActionListener(this::txtSerialNumberActionPerformed);

        jLabel7.setText("Attached to Buoy:");

        cmbBuoy.addActionListener(this::cmbBuoyActionPerformed);

        btnAddSensor.setText("Add");
        btnAddSensor.addActionListener(this::btnAddSensorActionPerformed);

        btnDeleteSensor.setText("Delete");
        btnDeleteSensor.addActionListener(this::btnDeleteSensorActionPerformed);

        btnUpdateSensor.setText("Update");
        btnUpdateSensor.addActionListener(this::btnUpdateSensorActionPerformed);

        tblSensors.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Sensor ID", "Type", "Serial Number", "Buoy ID"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, true, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblSensors.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblSensorsMouseClicked(evt);
            }
        });
        jScrollPane4.setViewportView(tblSensors);

        btnClearSensor.setText("Clear");
        btnClearSensor.addActionListener(this::btnClearSensorActionPerformed);

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(28, 28, 28)
                        .addComponent(txtSensorId, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(76, 76, 76)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addGap(140, 140, 140)
                                .addComponent(jLabel7)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(cmbBuoy, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addGroup(jPanel2Layout.createSequentialGroup()
                                        .addComponent(jLabel5)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                        .addComponent(txtSensorType, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(94, 94, 94))
                                    .addGroup(jPanel2Layout.createSequentialGroup()
                                        .addComponent(btnAddSensor)
                                        .addGap(91, 91, 91)
                                        .addComponent(btnUpdateSensor)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addComponent(btnDeleteSensor)
                                    .addComponent(jLabel6))
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(jPanel2Layout.createSequentialGroup()
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(txtSerialNumber, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGroup(jPanel2Layout.createSequentialGroup()
                                        .addGap(74, 74, 74)
                                        .addComponent(btnClearSensor)))
                                .addGap(78, 78, 78))))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(59, 59, 59)
                        .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, 659, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(33, 33, 33)
                .addComponent(txtSensorId, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5)
                    .addComponent(txtSensorType, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel6)
                    .addComponent(txtSerialNumber, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(47, 47, 47)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel7)
                    .addComponent(cmbBuoy, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(48, 48, 48)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnAddSensor)
                    .addComponent(btnDeleteSensor)
                    .addComponent(btnUpdateSensor)
                    .addComponent(btnClearSensor))
                .addGap(29, 29, 29)
                .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(53, Short.MAX_VALUE))
        );

        jTabbedPane1.addTab("Sensor Data", jPanel2);

        txtManageUsername.setEditable(false);
        txtManageUsername.setColumns(10);

        cmbManageRole.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Administrator", "Technician", "Researcher" }));
        cmbManageRole.addActionListener(this::cmbManageRoleActionPerformed);

        btnUpdateUser.setText("Update");
        btnUpdateUser.addActionListener(this::btnUpdateUserActionPerformed);

        btnDeleteUser.setText("Delete");
        btnDeleteUser.addActionListener(this::btnDeleteUserActionPerformed);

        btnClearUser.setText("Clear");
        btnClearUser.addActionListener(this::btnClearUserActionPerformed);

        tblUsers.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null},
                {null, null},
                {null, null},
                {null, null}
            },
            new String [] {
                "Username", "Role"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, true
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblUsers.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblUsersMouseClicked(evt);
            }
        });
        jScrollPane5.setViewportView(tblUsers);

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGap(199, 199, 199)
                        .addComponent(txtManageUsername, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(39, 39, 39)
                        .addComponent(cmbManageRole, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGap(185, 185, 185)
                        .addComponent(btnUpdateUser)
                        .addGap(47, 47, 47)
                        .addComponent(btnDeleteUser)
                        .addGap(62, 62, 62)
                        .addComponent(btnClearUser))
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGap(139, 139, 139)
                        .addComponent(jScrollPane5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(205, Short.MAX_VALUE))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(59, 59, 59)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(cmbManageRole, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtManageUsername, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(47, 47, 47)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnUpdateUser)
                    .addComponent(btnDeleteUser)
                    .addComponent(btnClearUser))
                .addGap(32, 32, 32)
                .addComponent(jScrollPane5, javax.swing.GroupLayout.PREFERRED_SIZE, 196, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(106, Short.MAX_VALUE))
        );

        jTabbedPane1.addTab("User Management", jPanel3);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jTabbedPane1)
                .addGap(49, 49, 49))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jTabbedPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 523, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(801, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnUpdateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUpdateActionPerformed
        if (txtBuoyId.getText().isEmpty()) {
        javax.swing.JOptionPane.showMessageDialog(this, "Please select a buoy from the table to update.");
        return;
    }

    // 2. Prepare the SQL UPDATE statement
    String sql = "UPDATE Buoys SET model_name = ?, latitude = ?, longitude = ?, region_id = ? WHERE buoy_id = ?";

    try (java.sql.Connection conn = DBConnection.connect();
         java.sql.PreparedStatement pst = conn.prepareStatement(sql)) {

        // 3. Bind the new values from the text fields
        pst.setString(1, txtModel.getText().trim());
        pst.setDouble(2, Double.parseDouble(txtLat.getText().trim()));
        pst.setDouble(3, Double.parseDouble(txtLon.getText().trim()));
        RegionItem selectedRegion = (RegionItem) cmbRegion.getSelectedItem();
        pst.setInt(4, selectedRegion.getId());
        // Bind the ID for the WHERE clause
        pst.setInt(5, Integer.parseInt(txtBuoyId.getText().trim()));

        // 4. Execute the update
        pst.executeUpdate();
        javax.swing.JOptionPane.showMessageDialog(this, "Buoy updated successfully!");

        // 5. Refresh the table and clear fields
        loadBuoyData();
        clearFields(); // Optional: Create a small helper method to clear text fields

    } catch (Exception e) {
        javax.swing.JOptionPane.showMessageDialog(this, "Update Error: " + e.getMessage());
    }        // TODO add your handling code here:
    }//GEN-LAST:event_btnUpdateActionPerformed

    private void txtBuoyIdActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtBuoyIdActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtBuoyIdActionPerformed

    private void btnAddActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddActionPerformed
if (!txtBuoyId.getText().isEmpty()) {
        javax.swing.JOptionPane.showMessageDialog(this, "You currently have an existing buoy selected.\n\nPlease click 'Clear' to empty the form before adding a new buoy, or click 'Update' to save changes.", "Action Blocked", javax.swing.JOptionPane.WARNING_MESSAGE);
        return; // Stops the code from duplicating the row
    }
        String model = txtModel.getText().trim();
    String latStr = txtLat.getText().trim();
    String lonStr = txtLon.getText().trim();
   

    // Basic validation to ensure fields aren't empty
    if (model.isEmpty() || latStr.isEmpty() || lonStr.isEmpty()) {
        javax.swing.JOptionPane.showMessageDialog(this, "Please fill in all fields.");
        return;
    }

    // 2. Prepare the SQL INSERT statement
    String sql = "INSERT INTO Buoys (model_name, latitude, longitude, region_id) VALUES (?, ?, ?, ?)";

    try (java.sql.Connection conn = DBConnection.connect();
         java.sql.PreparedStatement pst = conn.prepareStatement(sql)) {

        // 3. Bind the variables (convert strings to numbers for Lat/Lon and Region ID)
        pst.setString(1, model);
        pst.setDouble(2, Double.parseDouble(latStr));
        pst.setDouble(3, Double.parseDouble(lonStr));
        RegionItem selectedRegion = (RegionItem) cmbRegion.getSelectedItem();
pst.setInt(4, selectedRegion.getId());

        // 4. Execute the insert command
        pst.executeUpdate();
        
        javax.swing.JOptionPane.showMessageDialog(this, "Buoy added successfully!");

        // 5. Refresh the table to show the new row
        loadBuoyData();

        // 6. Clear the text fields for the next entry
        txtModel.setText("");
        txtLat.setText("");
        txtLon.setText("");
    
    } catch (NumberFormatException e) {
        javax.swing.JOptionPane.showMessageDialog(this, "Error: Latitude, Longitude, and Region ID must be valid numbers!", "Input Error", javax.swing.JOptionPane.ERROR_MESSAGE);
    } catch (Exception e) {
        javax.swing.JOptionPane.showMessageDialog(this, "Database Error: " + e.getMessage());
    }        // TODO add your handling code here:
    }//GEN-LAST:event_btnAddActionPerformed

    private void tblBuoysMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblBuoysMouseClicked
    System.out.println("DEBUG: Table row clicked!"); // Test if the click registers
    
    try {
        // 1. Get the table model and the clicked row
        javax.swing.table.DefaultTableModel model = (javax.swing.table.DefaultTableModel) tblBuoys.getModel();
        int rowIndex = tblBuoys.getSelectedRow();

        // 2. Extract the Buoy ID directly from the first column (Column 0)
        int clickedBuoyId = Integer.parseInt(model.getValueAt(rowIndex, 0).toString());
        System.out.println("DEBUG: Extracted Buoy ID: " + clickedBuoyId);

        // 3. Populate the text fields for the Update/Delete operations
        txtBuoyId.setText(String.valueOf(clickedBuoyId));
        txtModel.setText(model.getValueAt(rowIndex, 1).toString());
        txtLat.setText(model.getValueAt(rowIndex, 2).toString());
        txtLon.setText(model.getValueAt(rowIndex, 3).toString());
        
        // Update the dropdown menu
        int tableRegionId = Integer.parseInt(model.getValueAt(rowIndex, 4).toString());
        for (int i = 0; i < cmbRegion.getItemCount(); i++) {
            RegionItem item = cmbRegion.getItemAt(i);
            if (item.getId() == tableRegionId) {
                cmbRegion.setSelectedIndex(i);
                break;
            }
        }

        // 4. FINALLY, trigger the second table to load the readings!
        loadReadingsData(clickedBuoyId);

    } catch (Exception e) {
        System.out.println("DEBUG ERROR in Mouse Click: " + e.getMessage());
        e.printStackTrace();
    }   // TODO add your handling code here:
    }//GEN-LAST:event_tblBuoysMouseClicked

    private void btnDeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeleteActionPerformed
        if (txtBuoyId.getText().isEmpty()) {
        javax.swing.JOptionPane.showMessageDialog(this, "Please select a buoy from the table to delete.");
        return;
    }

    // 2. Ask for confirmation
    int confirm = javax.swing.JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this buoy?", "Confirm Delete", javax.swing.JOptionPane.YES_NO_OPTION);
    
    if (confirm == javax.swing.JOptionPane.YES_OPTION) {
        String sql = "DELETE FROM Buoys WHERE buoy_id = ?";

        try (java.sql.Connection conn = DBConnection.connect();
             java.sql.PreparedStatement pst = conn.prepareStatement(sql)) {

            // 3. Bind the ID and execute
            pst.setInt(1, Integer.parseInt(txtBuoyId.getText().trim()));
            pst.executeUpdate();

            javax.swing.JOptionPane.showMessageDialog(this, "Buoy deleted successfully!");
            
            // 4. Refresh the table and clear fields
            loadBuoyData();
            txtBuoyId.setText("");
            txtModel.setText("");
            txtLat.setText("");
            txtLon.setText("");
            cmbRegion.setSelectedIndex(-1);

        } catch (Exception e) {
            javax.swing.JOptionPane.showMessageDialog(this, "Delete Error: " + e.getMessage());
        }
    }        // TODO add your handling code here:
    }//GEN-LAST:event_btnDeleteActionPerformed

    private void txtSensorTypeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtSensorTypeActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtSensorTypeActionPerformed

    private void txtSerialNumberActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtSerialNumberActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtSerialNumberActionPerformed

    private void cmbBuoyActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbBuoyActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbBuoyActionPerformed

    private void btnUpdateSensorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUpdateSensorActionPerformed
        if (txtSensorId.getText().isEmpty()) {
        javax.swing.JOptionPane.showMessageDialog(this, "Please select a sensor from the table to update.");
        return;
        
    }

    String sql = "UPDATE Sensors SET sensor_type = ?, serial_number = ?, buoy_id = ? WHERE sensor_id = ?";

    try (java.sql.Connection conn = DBConnection.connect();
         java.sql.PreparedStatement pst = conn.prepareStatement(sql)) {

        pst.setString(1, txtSensorType.getText().trim());
        pst.setString(2, txtSerialNumber.getText().trim());
        
        BuoyItem selectedBuoy = (BuoyItem) cmbBuoy.getSelectedItem();
        pst.setInt(3, selectedBuoy.getId());
        pst.setInt(4, Integer.parseInt(txtSensorId.getText().trim()));

        pst.executeUpdate();
        javax.swing.JOptionPane.showMessageDialog(this, "Sensor updated successfully!");

        pst.executeUpdate();
        javax.swing.JOptionPane.showMessageDialog(this, "Sensor updated successfully!");

        loadAllSensors();
        clearSensorFields();

    } catch (Exception e) {
        javax.swing.JOptionPane.showMessageDialog(this, "Update Error: " + e.getMessage());
    }        // TODO add your handling code here:
    }//GEN-LAST:event_btnUpdateSensorActionPerformed

    private void tblSensorsMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblSensorsMouseClicked
        try {
        javax.swing.table.DefaultTableModel model = (javax.swing.table.DefaultTableModel) tblSensors.getModel();
        int rowIndex = tblSensors.getSelectedRow();

        // Populate the text fields
        txtSensorId.setText(model.getValueAt(rowIndex, 0).toString());
        txtSensorType.setText(model.getValueAt(rowIndex, 1).toString());
        txtSerialNumber.setText(model.getValueAt(rowIndex, 2).toString());

        // Update the dropdown menu to match the buoy
        int tableBuoyId = Integer.parseInt(model.getValueAt(rowIndex, 3).toString());
        for (int i = 0; i < cmbBuoy.getItemCount(); i++) {
            BuoyItem item = cmbBuoy.getItemAt(i);
            if (item.getId() == tableBuoyId) {
                cmbBuoy.setSelectedIndex(i);
                break;
            }
        }
    } catch (Exception e) {
        e.printStackTrace();
    }        // TODO add your handling code here:
    }//GEN-LAST:event_tblSensorsMouseClicked

    private void btnAddSensorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddSensorActionPerformed
       // --- NEW SAFETY CHECK ---
    if (!txtSensorId.getText().isEmpty()) {
        javax.swing.JOptionPane.showMessageDialog(this, "You currently have an existing sensor selected.\n\nPlease click 'Clear' to empty the form before adding a new sensor, or click 'Update' to save changes.", "Action Blocked", javax.swing.JOptionPane.WARNING_MESSAGE);
        return; // Stops the code so it doesn't add a duplicate!
    }
    // ------------------------
        String type = txtSensorType.getText().trim();
    String serial = txtSerialNumber.getText().trim();
    BuoyItem selectedBuoy = (BuoyItem) cmbBuoy.getSelectedItem();

    if (type.isEmpty() || serial.isEmpty() || selectedBuoy == null) {
        javax.swing.JOptionPane.showMessageDialog(this, "Please fill in all fields.");
        return;
    }

    String sql = "INSERT INTO Sensors (sensor_type, serial_number, buoy_id) VALUES (?, ?, ?)";

    try (java.sql.Connection conn = DBConnection.connect();
         java.sql.PreparedStatement pst = conn.prepareStatement(sql)) {

        pst.setString(1, type);
        pst.setString(2, serial);
        pst.setInt(3, selectedBuoy.getId());
        pst.executeUpdate();

        javax.swing.JOptionPane.showMessageDialog(this, "Sensor added successfully!");
        
        loadAllSensors(); // Refresh the table
        
        // Clear fields
        txtSensorType.setText("");
        txtSerialNumber.setText("");
        clearSensorFields();

    } catch (Exception e) {
        javax.swing.JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
    }        // TODO add your handling code here:
    }//GEN-LAST:event_btnAddSensorActionPerformed

    private void btnDeleteSensorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeleteSensorActionPerformed
            if (txtSensorId.getText().isEmpty()) {
        javax.swing.JOptionPane.showMessageDialog(this, "Please select a sensor to delete.");
        return;
    }

    int confirm = javax.swing.JOptionPane.showConfirmDialog(this, "Delete this sensor?", "Confirm", javax.swing.JOptionPane.YES_NO_OPTION);
    
    if (confirm == javax.swing.JOptionPane.YES_OPTION) {
        String sql = "DELETE FROM Sensors WHERE sensor_id = ?";

        try (java.sql.Connection conn = DBConnection.connect();
             java.sql.PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setInt(1, Integer.parseInt(txtSensorId.getText().trim()));
            pst.executeUpdate();

            javax.swing.JOptionPane.showMessageDialog(this, "Sensor deleted!");
            
            loadAllSensors();
            txtSensorId.setText("");
            txtSensorType.setText("");
            txtSerialNumber.setText("");
            clearSensorFields();

        } catch (Exception e) {
            javax.swing.JOptionPane.showMessageDialog(this, "Delete Error: " + e.getMessage());
        }
    }        // TODO add your handling code here:
    }//GEN-LAST:event_btnDeleteSensorActionPerformed

    private void btnClearSensorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnClearSensorActionPerformed
clearSensorFields();        // TODO add your handling code here:
    }//GEN-LAST:event_btnClearSensorActionPerformed

    private void cmbManageRoleActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbManageRoleActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbManageRoleActionPerformed

    private void btnUpdateUserActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUpdateUserActionPerformed
if (txtManageUsername.getText().isEmpty()) {
    javax.swing.JOptionPane.showMessageDialog(this, "Please select a user to update.");
    return;
}

String sql = "UPDATE Users SET role = ? WHERE username = ?";
try (java.sql.Connection conn = DBConnection.connect();
     java.sql.PreparedStatement pst = conn.prepareStatement(sql)) {

    pst.setString(1, cmbManageRole.getSelectedItem().toString());
    pst.setString(2, txtManageUsername.getText().trim());
    pst.executeUpdate();

    javax.swing.JOptionPane.showMessageDialog(this, "User role updated successfully!");
    loadAllUsers();

    txtManageUsername.setText("");

} catch (Exception e) {
    javax.swing.JOptionPane.showMessageDialog(this, "Update Error: " + e.getMessage());
}        // TODO add your handling code here:
    }//GEN-LAST:event_btnUpdateUserActionPerformed

    private void tblUsersMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblUsersMouseClicked
try {
        javax.swing.table.DefaultTableModel model = (javax.swing.table.DefaultTableModel) tblUsers.getModel();
        int rowIndex = tblUsers.getSelectedRow();

        // Put the username into the uneditable text field
        txtManageUsername.setText(model.getValueAt(rowIndex, 0).toString());

        // Set the dropdown to match the user's current role
        String role = model.getValueAt(rowIndex, 1).toString();
        cmbManageRole.setSelectedItem(role);

    } catch (Exception e) {
        e.printStackTrace();
    }        // TODO add your handling code here:
    }//GEN-LAST:event_tblUsersMouseClicked

    private void btnClearUserActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnClearUserActionPerformed
txtManageUsername.setText("");
cmbManageRole.setSelectedIndex(0);        // TODO add your handling code here:
    }//GEN-LAST:event_btnClearUserActionPerformed

    private void btnDeleteUserActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeleteUserActionPerformed
if (txtManageUsername.getText().isEmpty()) {
    javax.swing.JOptionPane.showMessageDialog(this, "Please select a user to delete.");
    return;
}

// Safety check: Don't let the logged-in admin delete themselves!
// (Assuming you stored the logged-in username somewhere, or just show a warning)
int confirm = javax.swing.JOptionPane.showConfirmDialog(this, "Are you sure you want to permanently delete this user?", "Confirm", javax.swing.JOptionPane.YES_NO_OPTION);

if (confirm == javax.swing.JOptionPane.YES_OPTION) {
    String sql = "DELETE FROM Users WHERE username = ?";
    try (java.sql.Connection conn = DBConnection.connect();
         java.sql.PreparedStatement pst = conn.prepareStatement(sql)) {

        pst.setString(1, txtManageUsername.getText().trim());
        pst.executeUpdate();

        javax.swing.JOptionPane.showMessageDialog(this, "User deleted.");
        loadAllUsers();
        txtManageUsername.setText("");

    } catch (Exception e) {
        javax.swing.JOptionPane.showMessageDialog(this, "Delete Error: " + e.getMessage());
    }
}        // TODO add your handling code here:
    }//GEN-LAST:event_btnDeleteUserActionPerformed
        private void clearFields() {
    txtBuoyId.setText("");
    txtModel.setText("");
    txtLat.setText("");
    txtLon.setText("");
    cmbRegion.setSelectedIndex(-1);
}
        private void clearSensorFields() {
    txtSensorId.setText("");
    txtSensorType.setText("");
    txtSerialNumber.setText("");
    // Optionally reset the dropdown to the first item (index 0) or leave it blank (-1)
    if (cmbBuoy.getItemCount() > 0) {
        cmbBuoy.setSelectedIndex(0); 
    }
}
    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new MainDashboard("Administrator").setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAdd;
    private javax.swing.JButton btnAddSensor;
    private javax.swing.JButton btnClearSensor;
    private javax.swing.JButton btnClearUser;
    private javax.swing.JButton btnDelete;
    private javax.swing.JButton btnDeleteSensor;
    private javax.swing.JButton btnDeleteUser;
    private javax.swing.JButton btnUpdate;
    private javax.swing.JButton btnUpdateSensor;
    private javax.swing.JButton btnUpdateUser;
    private javax.swing.JComboBox<BuoyItem> cmbBuoy;
    private javax.swing.JComboBox<String> cmbManageRole;
    private javax.swing.JComboBox<RegionItem> cmbRegion;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JScrollPane jScrollPane5;
    private javax.swing.JTabbedPane jTabbedPane1;
    private javax.swing.JTable jTable1;
    private javax.swing.JTable tblBuoys;
    private javax.swing.JTable tblReadings;
    private javax.swing.JTable tblSensors;
    private javax.swing.JTable tblUsers;
    private javax.swing.JTextField txtBuoyId;
    private javax.swing.JTextField txtLat;
    private javax.swing.JTextField txtLon;
    private javax.swing.JTextField txtManageUsername;
    private javax.swing.JTextField txtModel;
    private javax.swing.JTextField txtSensorId;
    private javax.swing.JTextField txtSensorType;
    private javax.swing.JTextField txtSerialNumber;
    // End of variables declaration//GEN-END:variables
}
