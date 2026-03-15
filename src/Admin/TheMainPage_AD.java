package Admin;

import agriculture.*;
import com.formdev.flatlaf.FlatClientProperties;
import java.awt.Color;
import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.themes.FlatMacDarkLaf;
import com.formdev.flatlaf.themes.FlatMacLightLaf;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.table.DefaultTableModel;
import javax.swing.JMenuItem;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import javaswingdev.message.MessageDialog;
import javaswingdev.message.MessageDialog1;
import javax.swing.JPopupMenu;
import javax.swing.RowFilter;
import javax.swing.SwingUtilities;
import javax.swing.table.TableRowSorter;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import raven.table.TableGradientCell;
import raven.toast.Notifications;

/**
 *
 * @author zeyad
 */
public class TheMainPage_AD extends javax.swing.JFrame {
    
    int frame_width, frame_height, position_x, position_y;
    public String password;
    private JMenuItem Delete;
    private JMenuItem Delete2;
    private Map<Integer, Integer> mgrId;
    
    public void addMgr(int rowNumber, int id) {
        if (mgrId != null) {
            mgrId.put(rowNumber, id);
        } else {
            // Handle the case when mgrId is null
            // For example, you can log an error message or throw an exception
            System.err.println("mgrId is null");
        }
    }

    // Method to get the link for a specific row number
    public int getMgr(int rowNumber) {
        return mgrId.get(rowNumber);
    }
    
    private Map<Integer, Integer> secId;
    
    public void addSec(int rowNumber, int id) {
        if (secId != null) {
            secId.put(rowNumber, id);
        } else {
            // Handle the case when mgrId is null
            // For example, you can log an error message or throw an exception
            System.err.println("secId is null");
        }
    }

    // Method to get the link for a specific row number
    public int getSec(int rowNumber) {
        return secId.get(rowNumber);
    }
    
    public static boolean light = false;
    
    public boolean isLight() {
        return light;
    }
    
    public void setLight(boolean light) {
        this.light = light;
    }
    
    public TheMainPage_AD() {
        initComponents();
        //make table color like the background 
        ManagersTable.setBackground(Color.decode("#272A37"));
        sec_table.setBackground(Color.decode("#272A37"));
        //flatlaf settings and maximized screen 
        new Agriculture().frame_size(this, frame_width, frame_height, position_x, position_y);
        new Agriculture().flatlaf_setting(this);
        FlatMacDarkLaf.setup();
        FlatLaf.updateUI();
        mgrId = new HashMap<>();
        secId = new HashMap<>();
        eorp.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                String searchText = eorp.getText().trim();
                searchAndDisplayResults(searchText);
                DefaultTableModel model = (DefaultTableModel) ManagersTable.getModel();
                try {
                    if (model.getRowCount() > 0 && model.getColumnCount() > 0) {
                        String x = (String) ManagersTable.getValueAt(0, 0);
                        String date = (String) ManagersTable.getValueAt(0, 2);
                    } else {
                        // Handle case when no data is returned
                        eorp.setShadowColor(Color.red);
                    }
                } catch (Exception ex) {
                    System.out.println(ex);
                }
            }
        });
        eorp.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                String searchText = eorp.getText().trim();
                searchAndDisplayResults2(searchText);
                DefaultTableModel model = (DefaultTableModel) sec_table.getModel();
                try {
                    if (model.getRowCount() > 0 && model.getColumnCount() > 0) {
                        String x = (String) sec_table.getValueAt(0, 0);
                        String date = (String) sec_table.getValueAt(0, 2);
                    } else {
                        // Handle case when no data is returned
                        eorp.setShadowColor(Color.red);
                    }
                } catch (Exception ex) {
                    System.out.println(ex);
                }
            }
        });
        eorp.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Search by first name");
        Notifications.getInstance().show(Notifications.Type.SUCCESS, 1500, "Welcome Admin!");
        clickOnRowSetting();
        clickOnRowSetting2();
    }
    
    public void searchAndDisplayResults(String searchText) {
        DefaultTableModel model = (DefaultTableModel) ManagersTable.getModel();
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        ManagersTable.setRowSorter(sorter);
        
        RowFilter<DefaultTableModel, Object> rf = null;
        try {
            // Apply the search filter only to the first column
            rf = RowFilter.regexFilter("(?i)" + searchText, 0); // 0 represents the first column
        } catch (java.util.regex.PatternSyntaxException e) {
            return;
        }
        sorter.setRowFilter(rf);
    }
    
    public void searchAndDisplayResults2(String searchText) {
        DefaultTableModel model = (DefaultTableModel) sec_table.getModel();
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        sec_table.setRowSorter(sorter);
        
        RowFilter<DefaultTableModel, Object> rf = null;
        try {
            // Apply the search filter only to the first column
            rf = RowFilter.regexFilter("(?i)" + searchText, 0); // 0 represents the first column
        } catch (java.util.regex.PatternSyntaxException e) {
            return;
        }
        sorter.setRowFilter(rf);
    }
    
    class Tableinsert extends Thread {
        
        public void run() {
            if (Agriculture.isConnected()) {
                try {
                    
                    URL url = new URL(Agriculture.domain + "/dashboard/getAllManagers");

                    // Create connection
                    HttpURLConnection connection = (HttpURLConnection) url.openConnection();

                    // Set request method
                    connection.setRequestMethod("GET");

                    // Set token header
                    connection.setRequestProperty("token", Login.getToken());

                    // Get response code
//                    int responseCode = connection.getResponseCode();
//                    System.out.println("Response Code: " + responseCode);
                    // Read response
                    BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                    StringBuilder response = new StringBuilder();
                    String inputLine;
                    while ((inputLine = in.readLine()) != null) {
                        response.append(inputLine);
                    }
                    connection.disconnect();
                    in.close();
                    System.out.println("Response: " + response.toString()); // Debugging output

                    JSONObject jsonResponse = new JSONObject(response.toString());
                    JSONArray meetingsArray = jsonResponse.getJSONArray("managers");
                    
                    DefaultTableModel dtm = (DefaultTableModel) ManagersTable.getModel();

                    // Iterate over the meetings array
                    int c = 0;
                    int counter = -1;
                    dtm.setNumRows(0);
                    for (int i = 0; i < meetingsArray.length(); i++) {
                        JSONObject meetingObject = meetingsArray.getJSONObject(i);
                        connection.disconnect();
                        boolean accAc = meetingObject.optBoolean("Accepted_Acc", false);
                        if (accAc == true) {
                            if (meetingObject.getBoolean("isDeleted") == false) {
                                try {
                                    counter++;
                                    Object[] rowData = {
                                        meetingObject.getString("first_name"),
                                        meetingObject.getString("last_name"),
                                        meetingObject.getString("UserName"),
                                        meetingObject.getString("E_mail")
                                    };
                                    dtm.addRow(rowData);
                                    mgrCount.setText(dtm.getRowCount() + "");
                                } catch (JSONException e) {
                                    System.err.println("Error parsing JSON: " + e.getMessage());
                                }
                                addMgr(counter, meetingObject.getInt("manager_id"));
                            }
                        } else {
                            c++;
                            waitCountMgr.setText(c + "");
                        }
                    }
                    
                } catch (IOException | JSONException ex) {
                    System.out.println(ex);
                }
                try {
                    
                    URL url = new URL(Agriculture.domain + "/dashboard/getAllSecretaries");

                    // Create connection
                    HttpURLConnection connection = (HttpURLConnection) url.openConnection();

                    // Set request method
                    connection.setRequestMethod("GET");

                    // Set token header
                    connection.setRequestProperty("token", Login.getToken());

                    // Get response code
//                    int responseCode = connection.getResponseCode();
//                    System.out.println("Response Code: " + responseCode);
                    // Read response
                    BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                    StringBuilder response = new StringBuilder();
                    String inputLine;
                    while ((inputLine = in.readLine()) != null) {
                        response.append(inputLine);
                    }
                    connection.disconnect();
                    in.close();
//                    System.out.println("Response: " + response.toString()); // Debugging output

                    JSONObject jsonResponse = new JSONObject(response.toString());
                    JSONArray meetingsArray = jsonResponse.getJSONArray("secertaries");
                    DefaultTableModel dtm = (DefaultTableModel) sec_table.getModel();

                    // Iterate over the meetings array
                    int c = 0;
                    int counter = -1;
                    dtm.setNumRows(0);
                    for (int i = 0; i < meetingsArray.length(); i++) {
                        JSONObject meetingObject = meetingsArray.getJSONObject(i);
                        boolean accAc = meetingObject.optBoolean("Accepted_Acc", false);
                        if (accAc == true) {
                            if (meetingObject.getBoolean("isDeleted") == false) {
                                counter++;
                                try {
                                    Object[] rowData = {
                                        meetingObject.getString("first_name"),
                                        meetingObject.getString("last_name"),
                                        meetingObject.getString("UserName"),
                                        meetingObject.getString("E_mail")
                                    };
                                    dtm.addRow(rowData);
                                    addSec(counter, meetingObject.getInt("secretary_id"));
                                } catch (JSONException e) {
                                    System.out.println(e);
                                }
                            }
                        } else {
                            c++;
                            waitCountSec.setText(c + "");
                        }
                    }
                    secCount.setText(dtm.getRowCount() + "");
                } catch (IOException | JSONException ex) {
                    System.out.println(ex);
                }
                try {
                    
                    URL url = new URL(Agriculture.domain + "/dashboard/getAllMeetings");

                    // Create connection
                    HttpURLConnection connection = (HttpURLConnection) url.openConnection();

                    // Set request method
                    connection.setRequestMethod("GET");

                    // Set token header
                    connection.setRequestProperty("token", Login.getToken());

                    // Get response code
//                    int responseCode = connection.getResponseCode();
                    // Read response
                    BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                    StringBuilder response = new StringBuilder();
                    String inputLine;
                    while ((inputLine = in.readLine()) != null) {
                        response.append(inputLine);
                    }
                    in.close();
                    
                    JSONObject jsonResponse = new JSONObject(response.toString());
                    JSONArray meetingsArray = jsonResponse.getJSONArray("meetings");
                    LocalDate today = LocalDate.now();
                    int counter = 0;
                    for (int i = 0; i < meetingsArray.length(); i++) {
                        JSONObject meetingObject = meetingsArray.getJSONObject(i);
                        String dateString = meetingObject.getString("date");
                        connection.disconnect();
                        // Convert the date string from the response to LocalDate
                        LocalDate meetingDate = LocalDate.parse(dateString);

                        // Compare the meeting date with today's date
                        if (meetingDate.isEqual(today)) {
                            counter++;
                            todayMeet.setText(counter + "");
                        }
                    }
                    
                } catch (IOException | JSONException ex) {
                    System.out.println(ex);
                }
            } else {
                Notifications.getInstance().show(Notifications.Type.ERROR, "NO INTERNET CONNECTION!");
            }
        }
    }
    
    public void clickOnRowSetting() {
        JPopupMenu popupMenu = new JPopupMenu(); // Create a JPopupMenu instance

        Delete = new JMenuItem("Delete");

        // Add ActionListener for the "Delete" option
        Delete.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int selectedRow = ManagersTable.getSelectedRow();
                if (Agriculture.isConnected()) {
                    if (selectedRow >= 0) {
                        try {
                            // URL of the DELETE request
                            URL url = new URL(Agriculture.domain + "/dashboard/deleteManager/" + getMgr(selectedRow));

                            // Open connection
                            HttpURLConnection connection = (HttpURLConnection) url.openConnection();

                            // Set request method to DELETE
                            connection.setRequestMethod("DELETE");

                            // Set token header
                            connection.setRequestProperty("token", Login.getToken());

                            // Get response code
//                            int responseCode = connection.getResponseCode();
//                            System.out.println("Response Code: " + responseCode);
                            // Read response
                            BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                            String inputLine;
                            StringBuilder response = new StringBuilder();
                            while ((inputLine = in.readLine()) != null) {
                                response.append(inputLine);
                            }
                            in.close();

                            // Print response
//                            System.out.println("Response: " + response.toString());
                            JSONObject jsonResponse = new JSONObject(response.toString());

                            // Get values from JSON object
                            boolean success = jsonResponse.getBoolean("success");
                            String message = jsonResponse.getString("message");
                            
                            if (success) {
                                Notifications.getInstance().show(Notifications.Type.SUCCESS, message);
                                new Tableinsert().start();
                                int mgrc = Integer.parseInt(mgrCount.getText());
                                mgrCount.setText(mgrc - 1 + "");
                            } else {
                                Notifications.getInstance().show(Notifications.Type.ERROR, message);
                            }

                            // Close connection
                            connection.disconnect();
                            
                        } catch (IOException | JSONException ex) {
                            System.out.println(ex);
                        }
                    } else {
                        Notifications.getInstance().show(Notifications.Type.ERROR, "NO ROW SELECTED!");
                    }
                } else {
                    Notifications.getInstance().show(Notifications.Type.ERROR, "NO INTERNET CONNECTION!");
                }
            }
        });

        // Add menu items to the popup menu
        popupMenu.add(Delete);

        // Attach the popup menu to the JTable
        ManagersTable.setComponentPopupMenu(popupMenu);

        // Add MouseListener to the table for right-click detection
        ManagersTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (SwingUtilities.isRightMouseButton(e)) {
                    popupMenu.show(e.getComponent(), e.getX(), e.getY());
                }
            }
        });
    }
    
    public void clickOnRowSetting2() {
        JPopupMenu popupMenu = new JPopupMenu(); // Create a JPopupMenu instance

        Delete2 = new JMenuItem("Delete");

        // Add ActionListener for the "Delete" option
        Delete2.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int selectedRow = sec_table.getSelectedRow();
                if (Agriculture.isConnected()) {
                    if (selectedRow >= 0) {
                        try {
                            // URL of the DELETE request
                            URL url = new URL(Agriculture.domain + "/dashboard/deleteSecretary/" + getSec(selectedRow));

                            // Open connection
                            HttpURLConnection connection = (HttpURLConnection) url.openConnection();

                            // Set request method to DELETE
                            connection.setRequestMethod("DELETE");

                            // Set token header
                            connection.setRequestProperty("token", Login.getToken());

                            // Get response code
//                            int responseCode = connection.getResponseCode();
//                            System.out.println("Response Code: " + responseCode);
                            // Read response
                            BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                            String inputLine;
                            StringBuilder response = new StringBuilder();
                            while ((inputLine = in.readLine()) != null) {
                                response.append(inputLine);
                            }
                            in.close();

                            // Print response
//                            System.out.println("Response: " + response.toString());
                            // Close connection
                            connection.disconnect();
                            
                            JSONObject jsonResponse = new JSONObject(response.toString());

                            // Get values from JSON object
                            boolean success = jsonResponse.getBoolean("success");
                            String message = jsonResponse.getString("message");

                            // Print values
                            if (success) {
                                Notifications.getInstance().show(Notifications.Type.SUCCESS, message);
                                new Tableinsert().start();
                                int secc = Integer.parseInt(secCount.getText());
                                secCount.setText(secc - 1 + "");
                            } else {
                                Notifications.getInstance().show(Notifications.Type.ERROR, message);
                            }
                            
                        } catch (IOException | JSONException ex) {
                            System.out.println(ex);
                        } catch (Exception x) {
                            System.out.println(x);
                        }
                        
                    } else {
                        Notifications.getInstance().show(Notifications.Type.ERROR, "NO ROW SELECTED!");
                    }
                } else {
                    Notifications.getInstance().show(Notifications.Type.ERROR, "NO INTERNET CONNECTION!");
                }
            }
        });

        // Add menu items to the popup menu
        popupMenu.add(Delete2);

        // Attach the popup menu to the JTable
        sec_table.setComponentPopupMenu(popupMenu);

        // Add MouseListener to the table for right-click detection
        sec_table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (SwingUtilities.isRightMouseButton(e)) {
                    popupMenu.show(e.getComponent(), e.getX(), e.getY());
                }
            }
        });
    }
    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        ll = new javax.swing.JLabel();
        meetings = new javax.swing.JLabel();
        jSeparator1 = new javax.swing.JSeparator();
        LoginHistory = new javax.swing.JLabel();
        jSeparator4 = new javax.swing.JSeparator();
        logout = new javax.swing.JLabel();
        settings = new javax.swing.JLabel();
        RecoverPage = new javax.swing.JLabel();
        jSeparator5 = new javax.swing.JSeparator();
        Accept_SforM = new javax.swing.JLabel();
        jSeparator6 = new javax.swing.JSeparator();
        eorp = new textfield.TextField();
        scroll = new javax.swing.JScrollPane();
        ManagersTable = new javax.swing.JTable();
        jPanel3 = new javax.swing.JPanel();
        panel9 = new components.Panel();
        username1 = new javax.swing.JLabel();
        jLabel24 = new javax.swing.JLabel();
        waitCountMgr = new javax.swing.JLabel();
        waitCountSec = new javax.swing.JLabel();
        jLabel25 = new javax.swing.JLabel();
        panel10 = new components.Panel();
        jLabel21 = new javax.swing.JLabel();
        jLabel20 = new javax.swing.JLabel();
        mgrCount = new javax.swing.JLabel();
        secCount = new javax.swing.JLabel();
        jLabel22 = new javax.swing.JLabel();
        panel11 = new components.Panel();
        jLabel23 = new javax.swing.JLabel();
        todayMeet = new javax.swing.JLabel();
        scroll1 = new javax.swing.JScrollPane();
        sec_table = new javax.swing.JTable();
        Secretaries = new javax.swing.JLabel();
        Managers = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowClosing(java.awt.event.WindowEvent evt) {
                formWindowClosing(evt);
            }
            public void windowOpened(java.awt.event.WindowEvent evt) {
                formWindowOpened(evt);
            }
        });

        jPanel1.setBackground(new java.awt.Color(39, 42, 55));

        jPanel2.setBackground(new java.awt.Color(21, 24, 29));

        ll.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        ll.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Image/Logo4.png"))); // NOI18N

        meetings.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        meetings.setForeground(new java.awt.Color(50, 213, 131));
        meetings.setText("Meetings &Waitings");
        meetings.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                meetingsMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                meetingsMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                meetingsMouseExited(evt);
            }
        });

        jSeparator1.setBackground(new java.awt.Color(50, 213, 131));
        jSeparator1.setForeground(new java.awt.Color(50, 213, 131));

        LoginHistory.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        LoginHistory.setForeground(new java.awt.Color(50, 213, 131));
        LoginHistory.setText("Login History");
        LoginHistory.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                LoginHistoryMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                LoginHistoryMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                LoginHistoryMouseExited(evt);
            }
        });

        jSeparator4.setBackground(new java.awt.Color(50, 213, 131));
        jSeparator4.setForeground(new java.awt.Color(50, 213, 131));

        logout.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        logout.setForeground(new java.awt.Color(222, 253, 249));
        logout.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Image/log-out.png"))); // NOI18N
        logout.setText("Log Out");
        logout.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                logoutMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                logoutMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                logoutMouseExited(evt);
            }
        });

        settings.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        settings.setForeground(new java.awt.Color(222, 253, 249));
        settings.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Image/cogwheel.png"))); // NOI18N
        settings.setText(" Setting");
        settings.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                settingsMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                settingsMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                settingsMouseExited(evt);
            }
        });

        RecoverPage.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        RecoverPage.setForeground(new java.awt.Color(50, 213, 131));
        RecoverPage.setText("Recovery Page");
        RecoverPage.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                RecoverPageMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                RecoverPageMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                RecoverPageMouseExited(evt);
            }
        });

        jSeparator5.setBackground(new java.awt.Color(50, 213, 131));
        jSeparator5.setForeground(new java.awt.Color(50, 213, 131));

        Accept_SforM.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        Accept_SforM.setForeground(new java.awt.Color(50, 213, 131));
        Accept_SforM.setText("Secretary Acceptance");
        Accept_SforM.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                Accept_SforMMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                Accept_SforMMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                Accept_SforMMouseExited(evt);
            }
        });

        jSeparator6.setBackground(new java.awt.Color(50, 213, 131));
        jSeparator6.setForeground(new java.awt.Color(50, 213, 131));

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(settings)
                        .addComponent(logout, javax.swing.GroupLayout.DEFAULT_SIZE, 151, Short.MAX_VALUE))
                    .addComponent(ll))
                .addGap(37, 37, 37))
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(meetings, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(LoginHistory, javax.swing.GroupLayout.PREFERRED_SIZE, 139, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jSeparator4, javax.swing.GroupLayout.PREFERRED_SIZE, 126, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(RecoverPage, javax.swing.GroupLayout.PREFERRED_SIZE, 139, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jSeparator5, javax.swing.GroupLayout.PREFERRED_SIZE, 126, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addComponent(jSeparator1)
                    .addComponent(jSeparator6)
                    .addComponent(Accept_SforM, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(ll)
                .addGap(45, 45, 45)
                .addComponent(meetings)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, 11, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(LoginHistory)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator4, javax.swing.GroupLayout.PREFERRED_SIZE, 11, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(RecoverPage)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator5, javax.swing.GroupLayout.PREFERRED_SIZE, 11, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(Accept_SforM)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator6, javax.swing.GroupLayout.PREFERRED_SIZE, 11, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(logout)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(settings)
                .addGap(24, 24, 24))
        );

        eorp.setBackground(new java.awt.Color(50, 54, 68));
        eorp.setForeground(new java.awt.Color(126, 126, 190));

        ManagersTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "First name", "Last name", "User name", "Email"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        ManagersTable.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                ManagersTableMouseClicked(evt);
            }
        });
        scroll.setViewportView(ManagersTable);

        jPanel3.setBackground(new java.awt.Color(39, 42, 55));
        jPanel3.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(50, 213, 131)));

        panel9.setBackground(new java.awt.Color(50, 213, 131));

        username1.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        username1.setForeground(new java.awt.Color(222, 253, 249));
        username1.setText("Waiting Accounts");

        jLabel24.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel24.setForeground(new java.awt.Color(255, 255, 255));
        jLabel24.setText("Managers");

        waitCountMgr.setFont(new java.awt.Font("Segoe UI", 1, 26)); // NOI18N
        waitCountMgr.setForeground(new java.awt.Color(0, 0, 102));
        waitCountMgr.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Image/office.png"))); // NOI18N
        waitCountMgr.setText("0");

        waitCountSec.setFont(new java.awt.Font("Segoe UI", 1, 26)); // NOI18N
        waitCountSec.setForeground(new java.awt.Color(0, 0, 102));
        waitCountSec.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Image/office.png"))); // NOI18N
        waitCountSec.setText("0");

        jLabel25.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel25.setForeground(new java.awt.Color(255, 255, 255));
        jLabel25.setText("Secretary");

        javax.swing.GroupLayout panel9Layout = new javax.swing.GroupLayout(panel9);
        panel9.setLayout(panel9Layout);
        panel9Layout.setHorizontalGroup(
            panel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel9Layout.createSequentialGroup()
                .addGroup(panel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panel9Layout.createSequentialGroup()
                        .addGap(83, 83, 83)
                        .addComponent(username1))
                    .addGroup(panel9Layout.createSequentialGroup()
                        .addGap(12, 12, 12)
                        .addGroup(panel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel24)
                            .addComponent(jLabel25)
                            .addGroup(panel9Layout.createSequentialGroup()
                                .addGap(6, 6, 6)
                                .addGroup(panel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(waitCountSec)
                                    .addComponent(waitCountMgr))))))
                .addContainerGap(85, Short.MAX_VALUE))
        );
        panel9Layout.setVerticalGroup(
            panel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel9Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(username1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel24)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(waitCountMgr, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel25)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(waitCountSec, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(18, Short.MAX_VALUE))
        );

        panel10.setBackground(new java.awt.Color(244, 253, 255));

        jLabel21.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Image/management (1).png"))); // NOI18N

        jLabel20.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel20.setForeground(new java.awt.Color(50, 213, 131));
        jLabel20.setText("Managers");

        mgrCount.setFont(new java.awt.Font("Segoe UI", 1, 26)); // NOI18N
        mgrCount.setForeground(new java.awt.Color(0, 0, 102));
        mgrCount.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Image/office.png"))); // NOI18N
        mgrCount.setText("0");

        secCount.setFont(new java.awt.Font("Segoe UI", 1, 26)); // NOI18N
        secCount.setForeground(new java.awt.Color(0, 0, 102));
        secCount.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Image/office.png"))); // NOI18N
        secCount.setText("0");

        jLabel22.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel22.setForeground(new java.awt.Color(50, 213, 131));
        jLabel22.setText("Secretary");

        javax.swing.GroupLayout panel10Layout = new javax.swing.GroupLayout(panel10);
        panel10.setLayout(panel10Layout);
        panel10Layout.setHorizontalGroup(
            panel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel10Layout.createSequentialGroup()
                .addGap(19, 19, 19)
                .addGroup(panel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panel10Layout.createSequentialGroup()
                        .addComponent(jLabel20)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 171, Short.MAX_VALUE)
                        .addComponent(jLabel21))
                    .addGroup(panel10Layout.createSequentialGroup()
                        .addGroup(panel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel22)
                            .addComponent(secCount)
                            .addComponent(mgrCount))
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        panel10Layout.setVerticalGroup(
            panel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel10Layout.createSequentialGroup()
                .addGroup(panel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panel10Layout.createSequentialGroup()
                        .addGap(17, 17, 17)
                        .addComponent(jLabel20))
                    .addGroup(panel10Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jLabel21, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(mgrCount, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLabel22)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(secCount, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(26, Short.MAX_VALUE))
        );

        panel11.setBackground(new java.awt.Color(244, 253, 255));

        jLabel23.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel23.setForeground(new java.awt.Color(50, 213, 131));
        jLabel23.setText("Today Meetings");

        todayMeet.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        todayMeet.setForeground(new java.awt.Color(0, 0, 102));
        todayMeet.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Image/schedule.png"))); // NOI18N
        todayMeet.setText("0");

        javax.swing.GroupLayout panel11Layout = new javax.swing.GroupLayout(panel11);
        panel11.setLayout(panel11Layout);
        panel11Layout.setHorizontalGroup(
            panel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel11Layout.createSequentialGroup()
                .addGroup(panel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(panel11Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(todayMeet, javax.swing.GroupLayout.PREFERRED_SIZE, 97, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, panel11Layout.createSequentialGroup()
                        .addGap(92, 92, 92)
                        .addComponent(jLabel23)))
                .addContainerGap(107, Short.MAX_VALUE))
        );
        panel11Layout.setVerticalGroup(
            panel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel11Layout.createSequentialGroup()
                .addGap(19, 19, 19)
                .addComponent(jLabel23)
                .addGap(28, 28, 28)
                .addComponent(todayMeet)
                .addContainerGap(83, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
            .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(jPanel3Layout.createSequentialGroup()
                    .addGap(66, 66, 66)
                    .addComponent(panel10, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 58, Short.MAX_VALUE)
                    .addComponent(panel9, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 57, Short.MAX_VALUE)
                    .addComponent(panel11, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(67, 67, 67)))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 282, Short.MAX_VALUE)
            .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(jPanel3Layout.createSequentialGroup()
                    .addGap(57, 57, 57)
                    .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addComponent(panel10, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(panel9, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(panel11, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addContainerGap(38, Short.MAX_VALUE)))
        );

        sec_table.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "First name", "Last name", "Username", "Email"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        scroll1.setViewportView(sec_table);

        Secretaries.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        Secretaries.setForeground(new java.awt.Color(244, 253, 255));
        Secretaries.setText(" Secretaries");
        Secretaries.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(50, 213, 131), 1, true));
        Secretaries.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                SecretariesMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                SecretariesMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                SecretariesMouseExited(evt);
            }
        });

        Managers.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        Managers.setForeground(new java.awt.Color(244, 253, 255));
        Managers.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        Managers.setText("Managers");
        Managers.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(50, 213, 131)));
        Managers.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                ManagersMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                ManagersMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                ManagersMouseExited(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(eorp, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(60, 60, 60)
                        .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(54, 54, 54))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(scroll, javax.swing.GroupLayout.DEFAULT_SIZE, 656, Short.MAX_VALUE))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(Managers, javax.swing.GroupLayout.PREFERRED_SIZE, 99, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(0, 0, Short.MAX_VALUE)))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(scroll1, javax.swing.GroupLayout.DEFAULT_SIZE, 674, Short.MAX_VALUE)
                                .addContainerGap())
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                                .addComponent(Secretaries, javax.swing.GroupLayout.PREFERRED_SIZE, 106, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(343, 343, 343))))))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(eorp, javax.swing.GroupLayout.PREFERRED_SIZE, 49, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(Secretaries, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(Managers, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(scroll, javax.swing.GroupLayout.DEFAULT_SIZE, 429, Short.MAX_VALUE)
                    .addComponent(scroll1)))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void ManagersTableMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_ManagersTableMouseClicked
        // TODO add your handling code here:
    }//GEN-LAST:event_ManagersTableMouseClicked

    private void formWindowOpened(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_formWindowOpened
        if (isLight()) {
            FlatMacLightLaf.setup();
            FlatLaf.updateUI();
            jPanel1.setBackground(Color.decode("#DEFDF9"));
            jPanel3.setBackground(Color.decode("#DEFDF9"));
            jPanel2.setBackground(Color.decode("#28aa68"));
            eorp.setBackground(Color.WHITE);
            eorp.setBackground(Color.WHITE);
            meetings.setForeground(Color.decode("#DEFDF9"));
            LoginHistory.setForeground(Color.decode("#DEFDF9"));
            RecoverPage.setForeground(Color.decode("#DEFDF9"));
            Accept_SforM.setForeground(Color.decode("#DEFDF9"));
            jSeparator1.setForeground(Color.decode("#DEFDF9"));
            jSeparator4.setForeground(Color.decode("#DEFDF9"));
            jSeparator5.setForeground(Color.decode("#DEFDF9"));
            jSeparator6.setForeground(Color.decode("#DEFDF9"));
            ManagersTable.setBackground(Color.decode("#DEFDF9"));
            sec_table.setBackground(Color.decode("#DEFDF9"));
            Managers.setForeground(Color.BLACK);
            Secretaries.setForeground(Color.BLACK);
        } else {
            TableGradientCell.col = "#272A37";
            TableGradientCell.col2 = "#272A37";
        }
        new Tableinsert().start();
    }//GEN-LAST:event_formWindowOpened

    private void meetingsMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_meetingsMouseClicked
        dispose();
        if (isLight()) {
            show s = new show();
            s.setVisible(true);
            s.setLight(true);
            DefaultTableModel dtm = (DefaultTableModel) sec_table.getModel();
            DefaultTableModel dtm2 = (DefaultTableModel) ManagersTable.getModel();
            show.ActiveAccsSec.setText(dtm.getRowCount() + "");
            show.ActiveAccsMgr.setText(dtm2.getRowCount() + "");
        } else {
            show s = new show();
            s.setVisible(true);
            s.setLight(false);
            DefaultTableModel dtm = (DefaultTableModel) sec_table.getModel();
            DefaultTableModel dtm2 = (DefaultTableModel) ManagersTable.getModel();
            show.ActiveAccsSec.setText(dtm.getRowCount() + "");
            show.ActiveAccsMgr.setText(dtm2.getRowCount() + "");
        }
    }//GEN-LAST:event_meetingsMouseClicked

    private void meetingsMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_meetingsMouseEntered
        if (!isLight()) {
            if (meetings.getForeground().equals(Color.decode("#32D583"))) {
                meetings.setForeground(Color.decode("#29AA68"));
            } else {
                meetings.setForeground(Color.decode("#DEFDF9"));
            }
        } else {
            if (meetings.getForeground().equals(Color.WHITE)) {
                meetings.setForeground(Color.decode("#DEFDF9"));
            } else {
                meetings.setForeground(Color.WHITE);
            }
        }
    }//GEN-LAST:event_meetingsMouseEntered

    private void meetingsMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_meetingsMouseExited
        if (!isLight()) {
            if (meetings.getForeground().equals(Color.decode("#29AA68"))) {
                meetings.setForeground(Color.decode("#32D583"));
            } else {
                meetings.setForeground(Color.decode("#29AA68"));
            }
        } else {
            if (meetings.getForeground().equals(Color.decode("#DEFDF9"))) {
                meetings.setForeground(Color.WHITE);
            } else {
                meetings.setForeground(Color.decode("#DEFDF9"));
            }
        }
    }//GEN-LAST:event_meetingsMouseExited

    private void LoginHistoryMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_LoginHistoryMouseClicked
        dispose();
        if (isLight()) {
            LoginHistory s = new LoginHistory();
            s.setLight(true);
            s.setVisible(true);
        } else {
            LoginHistory s = new LoginHistory();
            s.setLight(false);
            s.setVisible(true);
        }
    }//GEN-LAST:event_LoginHistoryMouseClicked

    private void LoginHistoryMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_LoginHistoryMouseEntered
        if (!isLight()) {
            if (LoginHistory.getForeground().equals(Color.decode("#32D583"))) {
                LoginHistory.setForeground(Color.decode("#29AA68"));
            } else {
                LoginHistory.setForeground(Color.decode("#DEFDF9"));
            }
        } else {
            if (LoginHistory.getForeground().equals(Color.WHITE)) {
                LoginHistory.setForeground(Color.decode("#DEFDF9"));
            } else {
                LoginHistory.setForeground(Color.WHITE);
            }
        }
    }//GEN-LAST:event_LoginHistoryMouseEntered

    private void LoginHistoryMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_LoginHistoryMouseExited
        if (!isLight()) {
            if (LoginHistory.getForeground().equals(Color.decode("#29AA68"))) {
                LoginHistory.setForeground(Color.decode("#32D583"));
            } else {
                LoginHistory.setForeground(Color.decode("#29AA68"));
            }
        } else {
            if (LoginHistory.getForeground().equals(Color.decode("#DEFDF9"))) {
                LoginHistory.setForeground(Color.WHITE);
            } else {
                LoginHistory.setForeground(Color.decode("#DEFDF9"));
            }
        }
    }//GEN-LAST:event_LoginHistoryMouseExited

    private void SecretariesMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_SecretariesMouseClicked
        // TODO add your handling code here:
    }//GEN-LAST:event_SecretariesMouseClicked

    private void SecretariesMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_SecretariesMouseEntered
        // TODO add your handling code here:
    }//GEN-LAST:event_SecretariesMouseEntered

    private void SecretariesMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_SecretariesMouseExited
        // TODO add your handling code here:
    }//GEN-LAST:event_SecretariesMouseExited

    private void ManagersMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_ManagersMouseClicked
        // TODO add your handling code here:
    }//GEN-LAST:event_ManagersMouseClicked

    private void ManagersMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_ManagersMouseEntered
        // TODO add your handling code here:
    }//GEN-LAST:event_ManagersMouseEntered

    private void ManagersMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_ManagersMouseExited
        // TODO add your handling code here:
    }//GEN-LAST:event_ManagersMouseExited

    private void logoutMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_logoutMouseClicked
        new Agriculture().save_dimenstions(this);
        if (isLight()) {
            MessageDialog1 obj = new MessageDialog1(this);
            obj.showMessage("Log Out ?", "Are you sure you want to leave?\nAll your work will be lost.");
            if (obj.getMessageType() == MessageDialog1.MessageType.OK) {
                this.dispose();
                emptyFile("files\\Users.txt");
                Login l = new Login();
                l.setLight(true);
                l.setVisible(true);
            } else {
            }
        } else {
            MessageDialog obj = new MessageDialog(this);
            obj.showMessage("Log Out ?", "Are you sure you want to leave?\nAll your work will be lost.");
            if (obj.getMessageType() == MessageDialog.MessageType.OK) {
                this.dispose();
                emptyFile("files\\Users.txt");
                Login l = new Login();
                l.setLight(false);
                l.setVisible(true);
            } else {
            }
        }
    }//GEN-LAST:event_logoutMouseClicked

    private void logoutMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_logoutMouseEntered

    }//GEN-LAST:event_logoutMouseEntered

    private void logoutMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_logoutMouseExited

    }//GEN-LAST:event_logoutMouseExited

    private void settingsMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_settingsMouseClicked
        Notifications.getInstance().setJFrame(this);
        new Agriculture().save_dimenstions(this);
        if (!Setting_AD.isOpen) {
            if (isLight() == true) {
                Setting_AD s = new Setting_AD();
                s.setLight(true);
                Setting_AD.langB.setOn(false);
                s.setVisible(true);
            } else {
                Setting_AD s = new Setting_AD();
                s.setLight(false);
                Setting_AD.langB.setOn(false);
                s.setVisible(true);
            }
        } else {
            Notifications.getInstance().show(Notifications.Type.WARNING, "ALREADY OPENED!");
        }
    }//GEN-LAST:event_settingsMouseClicked

    private void settingsMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_settingsMouseEntered

    }//GEN-LAST:event_settingsMouseEntered

    private void settingsMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_settingsMouseExited

    }//GEN-LAST:event_settingsMouseExited

    private void formWindowClosing(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_formWindowClosing
        save_language();
        if (isLight()) {
            saveMode("Light");
        } else {
            saveMode("Dark");
        }
    }//GEN-LAST:event_formWindowClosing

    private void RecoverPageMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_RecoverPageMouseClicked
        dispose();
        if (isLight()) {
            RecoverPage s = new RecoverPage();
            s.setLight(true);
            s.setVisible(true);
        } else {
            RecoverPage s = new RecoverPage();
            s.setLight(false);
            s.setVisible(true);
        }
    }//GEN-LAST:event_RecoverPageMouseClicked

    private void RecoverPageMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_RecoverPageMouseEntered
        if (!isLight()) {
            if (RecoverPage.getForeground().equals(Color.decode("#32D583"))) {
                RecoverPage.setForeground(Color.decode("#29AA68"));
            } else {
                RecoverPage.setForeground(Color.decode("#DEFDF9"));
            }
        } else {
            if (RecoverPage.getForeground().equals(Color.WHITE)) {
                RecoverPage.setForeground(Color.decode("#DEFDF9"));
            } else {
                RecoverPage.setForeground(Color.WHITE);
            }
        }
    }//GEN-LAST:event_RecoverPageMouseEntered

    private void RecoverPageMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_RecoverPageMouseExited
        if (!isLight()) {
            if (RecoverPage.getForeground().equals(Color.decode("#29AA68"))) {
                RecoverPage.setForeground(Color.decode("#32D583"));
            } else {
                RecoverPage.setForeground(Color.decode("#29AA68"));
            }
        } else {
            if (RecoverPage.getForeground().equals(Color.decode("#DEFDF9"))) {
                RecoverPage.setForeground(Color.WHITE);
            } else {
                RecoverPage.setForeground(Color.decode("#DEFDF9"));
            }
        }
    }//GEN-LAST:event_RecoverPageMouseExited

    private void Accept_SforMMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_Accept_SforMMouseClicked
        dispose();
        if (isLight()) {
            AccecptSecretaryManager s = new AccecptSecretaryManager();
            s.setLight(true);
            s.setVisible(true);
        } else {
            AccecptSecretaryManager s = new AccecptSecretaryManager();
            s.setLight(false);
            s.setVisible(true);
        }
    }//GEN-LAST:event_Accept_SforMMouseClicked

    private void Accept_SforMMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_Accept_SforMMouseEntered
        if (!isLight()) {
            if (Accept_SforM.getForeground().equals(Color.decode("#32D583"))) {
                Accept_SforM.setForeground(Color.decode("#29AA68"));
            } else {
                Accept_SforM.setForeground(Color.decode("#DEFDF9"));
            }
        } else {
            if (Accept_SforM.getForeground().equals(Color.WHITE)) {
                Accept_SforM.setForeground(Color.decode("#DEFDF9"));
            } else {
                Accept_SforM.setForeground(Color.WHITE);
            }
        }
    }//GEN-LAST:event_Accept_SforMMouseEntered

    private void Accept_SforMMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_Accept_SforMMouseExited
        if (!isLight()) {
            if (Accept_SforM.getForeground().equals(Color.decode("#29AA68"))) {
                Accept_SforM.setForeground(Color.decode("#32D583"));
            } else {
                Accept_SforM.setForeground(Color.decode("#29AA68"));
            }
        } else {
            if (Accept_SforM.getForeground().equals(Color.decode("#DEFDF9"))) {
                Accept_SforM.setForeground(Color.WHITE);
            } else {
                Accept_SforM.setForeground(Color.decode("#DEFDF9"));
            }
        }
    }//GEN-LAST:event_Accept_SforMMouseExited
    
    public void save_language() {
        String file = "files\\language.txt";
        try {
            FileWriter fw = new FileWriter(file);
            BufferedWriter bw = new BufferedWriter(fw);
            bw.write("English");
            bw.close();
            fw.close();
        } catch (Exception ex) {
            System.out.println("error");
        }
    }
    
    private static final String MODE_FILE_PATH = "files\\mode.txt";
    
    public static void saveMode(String mode) {
        try {
            FileWriter writer = new FileWriter(MODE_FILE_PATH);
            writer.write(mode);
            writer.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    public static void emptyFile(String filePath) {
        try {
            // Open the file in write mode
            FileWriter fileWriter = new FileWriter(filePath);

            // Write nothing to the file (effectively emptying it)
            // Alternatively, you can write an empty string or any other content you want
//            fileWriter.write(""); // Writing an empty string
            // Close the file
            fileWriter.close();
            
            System.out.println("File emptied successfully.");
        } catch (IOException e) {
            System.out.println("An error occurred: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        FlatLaf.registerCustomDefaultsSource("raven.table");
        FlatMacDarkLaf.setup();
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new TheMainPage_AD().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    public static javax.swing.JLabel Accept_SforM;
    public static javax.swing.JLabel LoginHistory;
    public static javax.swing.JLabel Managers;
    public static javax.swing.JTable ManagersTable;
    public static javax.swing.JLabel RecoverPage;
    public static javax.swing.JLabel Secretaries;
    public static textfield.TextField eorp;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JLabel jLabel21;
    private javax.swing.JLabel jLabel22;
    private javax.swing.JLabel jLabel23;
    private javax.swing.JLabel jLabel24;
    private javax.swing.JLabel jLabel25;
    public static javax.swing.JPanel jPanel1;
    public static javax.swing.JPanel jPanel2;
    public static javax.swing.JPanel jPanel3;
    public static javax.swing.JSeparator jSeparator1;
    public static javax.swing.JSeparator jSeparator4;
    public static javax.swing.JSeparator jSeparator5;
    public static javax.swing.JSeparator jSeparator6;
    private javax.swing.JLabel ll;
    private javax.swing.JLabel logout;
    public static javax.swing.JLabel meetings;
    public static javax.swing.JLabel mgrCount;
    private components.Panel panel10;
    private components.Panel panel11;
    private components.Panel panel9;
    private javax.swing.JScrollPane scroll;
    private javax.swing.JScrollPane scroll1;
    public static javax.swing.JLabel secCount;
    public static javax.swing.JTable sec_table;
    private javax.swing.JLabel settings;
    private javax.swing.JLabel todayMeet;
    private javax.swing.JLabel username1;
    public static javax.swing.JLabel waitCountMgr;
    public static javax.swing.JLabel waitCountSec;
    // End of variables declaration//GEN-END:variables
}
