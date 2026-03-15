package Admin;

import agriculture.*;
import static agriculture.Agriculture.domain;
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
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import javaswingdev.message.MessageDialog;
import javaswingdev.message.MessageDialog1;
import javax.swing.JMenuItem;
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
public class RecoverPage extends javax.swing.JFrame {

    /**
     * Creates new form TheMainPage_AD
     */
    private static HttpURLConnection connection;

    int frame_width, frame_height, position_x, position_y;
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

    private final Map<Integer, Integer> secId;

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

    private Map<Integer, Integer> meetId;

    // Method to add a link to a specific row
    public void addMeet(int rowNumber, int id) {
        meetId.put(rowNumber, id);
    }

    // Method to get the link for a specific row number
    public int getMeet(int rowNumber) {
        return meetId.get(rowNumber);
    }

    public boolean light = false;

    public boolean isLight() {
        return light;
    }

    public void setLight(boolean light) {
        this.light = light;
    }

    public RecoverPage() {
        initComponents();
        //make table color like the background 
        ManagersTable.setBackground(Color.decode("#272A37"));
        SecretaryTable.setBackground(Color.decode("#272A37"));
        MeetingsTable.setBackground(Color.decode("#272A37"));
        //flatlaf settings and maximized screen 
        new Agriculture().frame_size(this, frame_width, frame_height, position_x, position_y);
        new Agriculture().flatlaf_setting(this);
        FlatMacDarkLaf.setup();
        FlatLaf.updateUI();
        meetId = new HashMap<>();
        secId = new HashMap<>();
        mgrId = new HashMap<>();
        clickOnRowSetting();
        clickOnRowSetting2();
        eorp.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                String searchText = eorp.getText().trim();
                searchAndDisplayResults(searchText);
                DefaultTableModel model = (DefaultTableModel) ManagersTable.getModel();
                try {
                    if (model.getRowCount() > 0 && model.getColumnCount() > 0) {

                    } else {
                        // Handle case when no data is returned
                        eorp.setShadowColor(Color.red);
                    }
                } catch (Exception ex) {
                    System.out.println(ex);
                }
            }
        });
        eorp2.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                String searchText = eorp2.getText().trim();
                searchAndDisplayResults2(searchText);
                DefaultTableModel model = (DefaultTableModel) SecretaryTable.getModel();
                try {
                    if (model.getRowCount() > 0 && model.getColumnCount() > 0) {

                    } else {
                        // Handle case when no data is returned
                        eorp2.setShadowColor(Color.red);
                    }
                } catch (Exception ex) {
                    System.out.println(ex);
                }
            }
        });
        eorp3.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                String searchText = eorp3.getText().trim();
                searchAndDisplayResults3(searchText);
                DefaultTableModel model = (DefaultTableModel) MeetingsTable.getModel();
                try {
                    if (model.getRowCount() > 0 && model.getColumnCount() > 0) {

                    } else {
                        // Handle case when no data is returned
                        eorp3.setShadowColor(Color.red);
                    }
                } catch (Exception ex) {
                    System.out.println(ex);
                }
            }
        });
        eorp.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Search by full name");
        eorp2.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Search by full name");
        eorp3.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Search by manager name");
    }

    public void searchAndDisplayResults(String searchText) {
        DefaultTableModel model = (DefaultTableModel) ManagersTable.getModel();
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        ManagersTable.setRowSorter(sorter);

        RowFilter<DefaultTableModel, Object> rf = null;
        try {
            // Apply the search filter only to the first column
            rf = RowFilter.regexFilter("(?i)" + searchText, 1); // 0 represents the first column
        } catch (java.util.regex.PatternSyntaxException e) {
            return;
        }
        sorter.setRowFilter(rf);
    }

    public void searchAndDisplayResults2(String searchText) {
        DefaultTableModel model = (DefaultTableModel) SecretaryTable.getModel();
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        SecretaryTable.setRowSorter(sorter);

        RowFilter<DefaultTableModel, Object> rf = null;
        try {
            // Apply the search filter only to the first column
            rf = RowFilter.regexFilter("(?i)" + searchText, 1); // 0 represents the first column
        } catch (java.util.regex.PatternSyntaxException e) {
            return;
        }
        sorter.setRowFilter(rf);
    }

    public void searchAndDisplayResults3(String searchText) {
        DefaultTableModel model = (DefaultTableModel) MeetingsTable.getModel();
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        MeetingsTable.setRowSorter(sorter);

        RowFilter<DefaultTableModel, Object> rf = null;
        try {
            // Apply the search filter only to the first column
            rf = RowFilter.regexFilter("(?i)" + searchText, 0); // 0 represents the first column
        } catch (java.util.regex.PatternSyntaxException e) {
            return;
        }
        sorter.setRowFilter(rf);
    }

    public void clickOnRowSetting() {
        JPopupMenu popupMenu = new JPopupMenu(); // Create a JPopupMenu instance

        Delete = new JMenuItem("Recover");

        // Add ActionListener for the "Delete" option
        Delete.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int selectedRow = ManagersTable.getSelectedRow();
                if (Agriculture.isConnected()) {
                    if (selectedRow >= 0) {
                        try {
                            // URL of the DELETE request
                            URL url = new URL(Agriculture.domain + "/dashboard/recoverManager/" + getMgr(selectedRow));

                            // Open connection
                            HttpURLConnection connection = (HttpURLConnection) url.openConnection();

                            // Set request method to DELETE
                            connection.setRequestMethod("POST");

                            // Set token header
                            connection.setRequestProperty("token", Login.getToken());

                            // Get response code
                            int responseCode = connection.getResponseCode();
                            System.out.println("Response Code: " + responseCode);

                            // Read response
                            BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                            String inputLine;
                            StringBuilder response = new StringBuilder();
                            while ((inputLine = in.readLine()) != null) {
                                response.append(inputLine);
                            }
                            in.close();

                            // Print response
                            System.out.println("Response: " + response.toString());

                            JSONObject jsonResponse = new JSONObject(response.toString());

                            // Get values from JSON object
                            boolean success = jsonResponse.getBoolean("success");
                            String message = jsonResponse.getString("message");

                            if (success) {
                                Notifications.getInstance().show(Notifications.Type.SUCCESS, message);
                                new Tableinsert().start();
                            } else {
                                Notifications.getInstance().show(Notifications.Type.ERROR, message);
                            }

                            // Close connection
                            connection.disconnect();

                        } catch (Exception ex) {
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

        Delete2 = new JMenuItem("Recover");

        // Add ActionListener for the "Delete" option
        Delete2.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int selectedRow = SecretaryTable.getSelectedRow();
                if (Agriculture.isConnected()) {
                    if (selectedRow >= 0) {
                        try {
                            // URL of the DELETE request
                            URL url = new URL(Agriculture.domain + "/dashboard/recoverSec/" + getSec(selectedRow));

                            // Open connection
                            HttpURLConnection connection = (HttpURLConnection) url.openConnection();

                            // Set request method to DELETE
                            connection.setRequestMethod("POST");

                            // Set token header
                            connection.setRequestProperty("token", Login.getToken());

                            // Get response code
                            int responseCode = connection.getResponseCode();
                            System.out.println("Response Code: " + responseCode);

                            // Read response
                            BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                            String inputLine;
                            StringBuilder response = new StringBuilder();
                            while ((inputLine = in.readLine()) != null) {
                                response.append(inputLine);
                            }
                            in.close();

                            // Print response
                            System.out.println("Response: " + response.toString());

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
                            } else {
                                Notifications.getInstance().show(Notifications.Type.ERROR, message);
                            }

                        } catch (Exception ex) {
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
        popupMenu.add(Delete2);

        // Attach the popup menu to the JTable
        SecretaryTable.setComponentPopupMenu(popupMenu);

        // Add MouseListener to the table for right-click detection
        SecretaryTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (SwingUtilities.isRightMouseButton(e)) {
                    popupMenu.show(e.getComponent(), e.getX(), e.getY());
                }
            }
        });
    }

    class Tableinsert extends Thread {

        public void run() {
            if (Agriculture.isConnected()) {
                try {
                    URL url = new URL(Agriculture.domain + "/dashboard/getDeletedManageres");

                    // Create connection
                    HttpURLConnection connection = (HttpURLConnection) url.openConnection();

                    // Set request method
                    connection.setRequestMethod("GET");

                    // Set token header
                    connection.setRequestProperty("token", Login.getToken());

                    // Get response code
                    int responseCode = connection.getResponseCode();
                    System.out.println("Response Code: " + responseCode);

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
                    JSONArray jsonArray = jsonResponse.getJSONArray("managers");

                    DefaultTableModel dtm = (DefaultTableModel) ManagersTable.getModel();
                    // Iterate over the JSON array
                    dtm.setNumRows(0);
                    int counter = -1;
                    for (int i = 0; i < jsonArray.length(); i++) {
                        JSONObject jsonObject = jsonArray.getJSONObject(i);
                        try {
                            // Extracting data
                            String email = jsonObject.getString("E_mail");
                            String fullname = jsonObject.getString("first_name") + " " + jsonObject.getString("last_name");
                            String userName = jsonObject.getString("UserName");

                            // Add data to table
                            Object[] rowData = {
                                userName,
                                fullname,
                                email,};
                            dtm.addRow(rowData);
                            counter++;
                            addMgr(counter, jsonObject.getInt("manager_id"));
                        } catch (JSONException e) {
                            System.out.println(e);
                        }
                    }
                } catch (Exception ex) {
                    System.out.println(ex);
                }
                try {
                    URL url = new URL(Agriculture.domain + "/dashboard/getDeletedSecretaries");

                    // Create connection
                    HttpURLConnection connection = (HttpURLConnection) url.openConnection();

                    // Set request method
                    connection.setRequestMethod("GET");

                    // Set token header
                    connection.setRequestProperty("token", Login.getToken());

                    // Get response code
                    int responseCode = connection.getResponseCode();
                    System.out.println("Response Code: " + responseCode);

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
                    JSONArray jsonArray = jsonResponse.getJSONArray("secertaries");

                    DefaultTableModel dtm = (DefaultTableModel) SecretaryTable.getModel();
                    // Iterate over the JSON array
                    dtm.setNumRows(0);
                    int counter = -1;
                    for (int i = 0; i < jsonArray.length(); i++) {
                        JSONObject jsonObject = jsonArray.getJSONObject(i);
                        try {
                            // Extracting data
                            String email = jsonObject.getString("E_mail");
                            String fullname = jsonObject.getString("first_name") + " " + jsonObject.getString("last_name");
                            String userName = jsonObject.getString("UserName");

                            // Add data to table
                            Object[] rowData = {
                                userName,
                                fullname,
                                email,};
                            dtm.addRow(rowData);
                            counter++;
                            addSec(counter, jsonObject.getInt("secretary_id"));
                        } catch (JSONException e) {
                            System.out.println(e);
                        }
                    }
                } catch (Exception ex) {
                    System.out.println(ex);
                }

                try {
                    URL url = new URL(Agriculture.domain + "/dashboard/getDeletedMeetings");

                    // Create connection
                    HttpURLConnection connection = (HttpURLConnection) url.openConnection();

                    // Set request method
                    connection.setRequestMethod("GET");

                    // Set token header
                    connection.setRequestProperty("token", Login.getToken());

                    // Get response code
                    int responseCode = connection.getResponseCode();
                    System.out.println("Response Code: " + responseCode);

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
                    JSONArray jsonArray = jsonResponse.getJSONArray("meetings");

                    DefaultTableModel dtm = (DefaultTableModel) MeetingsTable.getModel();
                    // Iterate over the JSON array
                    dtm.setNumRows(0);
                    int counter = -1;
                    for (int i = 0; i < jsonArray.length(); i++) {
                        JSONObject jsonObject = jsonArray.getJSONObject(i);
                        try {
                            // Extracting data
                            String mgrName = jsonObject.getString("Manager_Name");
                            String time = jsonObject.getString("time");
                            String date = jsonObject.getString("date");
                            String topic = jsonObject.getString("about");
                            String inorout = jsonObject.getString("in_or_out");
                            String address = jsonObject.getString("address");
                            String notes = jsonObject.getString("notes");
                            String person = jsonObject.getString("person");
                            String addedby = jsonObject.getString("Secertary_Name");
                            String attachmentName = jsonObject.optString("attachmentName", "NO FILE");

                            // Add data to table
                            Object[] rowData = {
                                mgrName,
                                time,
                                date,
                                topic,
                                inorout,
                                address,
                                notes,
                                person,
                                addedby,
                                attachmentName
                            };
                            dtm.addRow(rowData);
                        } catch (JSONException e) {
                            System.out.println(e);
                        }
                    }
                } catch (Exception ex) {
                    System.out.println(ex);
                }

            } else {

            }
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        ll = new javax.swing.JLabel();
        meetings = new javax.swing.JLabel();
        jSeparator1 = new javax.swing.JSeparator();
        MainPage = new javax.swing.JLabel();
        jSeparator4 = new javax.swing.JSeparator();
        logout = new javax.swing.JLabel();
        LoginHistory = new javax.swing.JLabel();
        jSeparator5 = new javax.swing.JSeparator();
        Accept_SforM = new javax.swing.JLabel();
        jSeparator6 = new javax.swing.JSeparator();
        jTabbedPane1 = new javax.swing.JTabbedPane();
        jPanel4 = new javax.swing.JPanel();
        scroll = new javax.swing.JScrollPane();
        ManagersTable = new javax.swing.JTable();
        eorp = new textfield.TextField();
        jPanel3 = new javax.swing.JPanel();
        eorp2 = new textfield.TextField();
        scroll1 = new javax.swing.JScrollPane();
        SecretaryTable = new javax.swing.JTable();
        jPanel5 = new javax.swing.JPanel();
        eorp3 = new textfield.TextField();
        scroll2 = new javax.swing.JScrollPane();
        MeetingsTable = new javax.swing.JTable();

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

        MainPage.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        MainPage.setForeground(new java.awt.Color(50, 213, 131));
        MainPage.setText("Main Page");
        MainPage.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                MainPageMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                MainPageMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                MainPageMouseExited(evt);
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
                    .addComponent(logout, javax.swing.GroupLayout.DEFAULT_SIZE, 106, Short.MAX_VALUE)
                    .addComponent(ll))
                .addGap(16, 69, Short.MAX_VALUE))
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(MainPage, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jSeparator4, javax.swing.GroupLayout.PREFERRED_SIZE, 97, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(LoginHistory, javax.swing.GroupLayout.PREFERRED_SIZE, 139, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jSeparator5, javax.swing.GroupLayout.PREFERRED_SIZE, 126, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(meetings, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jSeparator1))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jSeparator6)
                    .addComponent(Accept_SforM, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(ll)
                .addGap(43, 43, 43)
                .addComponent(meetings)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, 11, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(MainPage)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator4, javax.swing.GroupLayout.PREFERRED_SIZE, 11, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(LoginHistory)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator5, javax.swing.GroupLayout.PREFERRED_SIZE, 11, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(Accept_SforM)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator6, javax.swing.GroupLayout.PREFERRED_SIZE, 11, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(logout)
                .addGap(35, 35, 35))
        );

        jPanel4.setBackground(new java.awt.Color(39, 42, 55));

        ManagersTable.setAutoCreateRowSorter(true);
        ManagersTable.setBackground(new java.awt.Color(39, 42, 55));
        ManagersTable.setForeground(new java.awt.Color(204, 204, 204));
        ManagersTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "User name", "Full name", "Email"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        ManagersTable.setSelectionBackground(new java.awt.Color(102, 102, 102));
        ManagersTable.setShowGrid(true);
        ManagersTable.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                ManagersTableMouseClicked(evt);
            }
        });
        scroll.setViewportView(ManagersTable);

        eorp.setBackground(new java.awt.Color(50, 54, 68));
        eorp.setForeground(new java.awt.Color(126, 126, 190));
        eorp.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                eorpActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(scroll)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel4Layout.createSequentialGroup()
                        .addGap(0, 114, Short.MAX_VALUE)
                        .addComponent(eorp, javax.swing.GroupLayout.PREFERRED_SIZE, 1112, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 98, Short.MAX_VALUE)))
                .addContainerGap())
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(eorp, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(scroll, javax.swing.GroupLayout.DEFAULT_SIZE, 726, Short.MAX_VALUE)
                .addContainerGap())
        );

        jTabbedPane1.addTab("Managers", jPanel4);

        jPanel3.setBackground(new java.awt.Color(39, 42, 55));

        eorp2.setBackground(new java.awt.Color(50, 54, 68));
        eorp2.setForeground(new java.awt.Color(126, 126, 190));
        eorp2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                eorp2ActionPerformed(evt);
            }
        });

        SecretaryTable.setAutoCreateRowSorter(true);
        SecretaryTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "User name", "Full name", "Email"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        SecretaryTable.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                SecretaryTableMouseClicked(evt);
            }
        });
        scroll1.setViewportView(SecretaryTable);

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(scroll1, javax.swing.GroupLayout.DEFAULT_SIZE, 1324, Short.MAX_VALUE)
                .addContainerGap())
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(eorp2, javax.swing.GroupLayout.PREFERRED_SIZE, 1112, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(97, 97, 97))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(eorp2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(scroll1, javax.swing.GroupLayout.DEFAULT_SIZE, 726, Short.MAX_VALUE)
                .addContainerGap())
        );

        jTabbedPane1.addTab("Secretary", jPanel3);

        jPanel5.setBackground(new java.awt.Color(39, 42, 55));

        eorp3.setBackground(new java.awt.Color(50, 54, 68));
        eorp3.setForeground(new java.awt.Color(126, 126, 190));
        eorp3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                eorp3ActionPerformed(evt);
            }
        });

        MeetingsTable.setAutoCreateRowSorter(true);
        MeetingsTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Manager", "Time", "Date", "Topic", "Inside or Outside", "Address", "notes", "person", "Added By", "File"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        MeetingsTable.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                MeetingsTableMouseClicked(evt);
            }
        });
        scroll2.setViewportView(MeetingsTable);

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(scroll2, javax.swing.GroupLayout.DEFAULT_SIZE, 1324, Short.MAX_VALUE)
                .addContainerGap())
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel5Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(eorp3, javax.swing.GroupLayout.PREFERRED_SIZE, 1112, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(97, 97, 97))
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(eorp3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(scroll2, javax.swing.GroupLayout.DEFAULT_SIZE, 726, Short.MAX_VALUE)
                .addContainerGap())
        );

        jTabbedPane1.addTab("Meetings", jPanel5);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jTabbedPane1)
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jTabbedPane1)
                .addContainerGap())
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
            jPanel4.setBackground(Color.decode("#DEFDF9"));
            jPanel5.setBackground(Color.decode("#DEFDF9"));
            jPanel2.setBackground(Color.decode("#28aa68"));
            eorp.setBackground(Color.WHITE);
            eorp2.setBackground(Color.WHITE);
            eorp3.setBackground(Color.WHITE);
            meetings.setForeground(Color.decode("#DEFDF9"));
            MainPage.setForeground(Color.decode("#DEFDF9"));
            LoginHistory.setForeground(Color.decode("#DEFDF9"));
            Accept_SforM.setForeground(Color.decode("#DEFDF9"));
            jSeparator1.setForeground(Color.decode("#DEFDF9"));
            jSeparator4.setForeground(Color.decode("#DEFDF9"));
            jSeparator5.setForeground(Color.decode("#DEFDF9"));
            jSeparator6.setForeground(Color.decode("#DEFDF9"));
            ManagersTable.setBackground(Color.decode("#DEFDF9"));
            ManagersTable.setForeground(Color.BLACK);
            SecretaryTable.setBackground(Color.decode("#DEFDF9"));
            SecretaryTable.setForeground(Color.BLACK);
            MeetingsTable.setBackground(Color.decode("#DEFDF9"));
            MeetingsTable.setForeground(Color.BLACK);
        } else {
            TableGradientCell x = new TableGradientCell();
            x.col = "#272A37";
            x.col2 = "#272A37";
        }

        new Tableinsert().start();
    }//GEN-LAST:event_formWindowOpened

    private void meetingsMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_meetingsMouseClicked
        dispose();
        if (isLight()) {
            show s = new show();
            s.setVisible(true);
            s.setLight(true);
        } else {
            show s = new show();
            s.setVisible(true);
            s.setLight(false);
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

    private void MainPageMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_MainPageMouseClicked
        dispose();
        if (isLight()) {
            TheMainPage_AD s = new TheMainPage_AD();
            s.setVisible(true);
            s.setLight(true);
        } else {
            TheMainPage_AD s = new TheMainPage_AD();
            s.setVisible(true);
            s.setLight(false);
        }
    }//GEN-LAST:event_MainPageMouseClicked

    private void MainPageMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_MainPageMouseEntered
        if (!isLight()) {
            if (MainPage.getForeground().equals(Color.decode("#32D583"))) {
                MainPage.setForeground(Color.decode("#29AA68"));
            } else {
                MainPage.setForeground(Color.decode("#DEFDF9"));
            }
        } else {
            if (MainPage.getForeground().equals(Color.WHITE)) {
                MainPage.setForeground(Color.decode("#DEFDF9"));
            } else {
                MainPage.setForeground(Color.WHITE);
            }
        }
    }//GEN-LAST:event_MainPageMouseEntered

    private void MainPageMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_MainPageMouseExited
        if (!isLight()) {
            if (MainPage.getForeground().equals(Color.decode("#29AA68"))) {
                MainPage.setForeground(Color.decode("#32D583"));
            } else {
                MainPage.setForeground(Color.decode("#29AA68"));
            }
        } else {
            if (MainPage.getForeground().equals(Color.decode("#DEFDF9"))) {
                MainPage.setForeground(Color.WHITE);
            } else {
                MainPage.setForeground(Color.decode("#DEFDF9"));
            }
        }
    }//GEN-LAST:event_MainPageMouseExited

    private void logoutMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_logoutMouseClicked
        new Agriculture().save_dimenstions(this);
        if (isLight()) {
            MessageDialog1 obj = new MessageDialog1(this);
            obj.showMessage("Log Out ?", "Are you sure you want to leave?\nAll your work will be lost.");
            if (obj.getMessageType() == MessageDialog1.MessageType.OK) {
                this.dispose();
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

    private void SecretaryTableMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_SecretaryTableMouseClicked
        // TODO add your handling code here:
    }//GEN-LAST:event_SecretaryTableMouseClicked

    private void eorpActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_eorpActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_eorpActionPerformed

    private void eorp2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_eorp2ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_eorp2ActionPerformed

    private void formWindowClosing(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_formWindowClosing
        save_language();
        if (isLight()) {
            saveMode("Light");
        } else {
            saveMode("Dark");
        }
    }//GEN-LAST:event_formWindowClosing

    private void eorp3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_eorp3ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_eorp3ActionPerformed

    private void MeetingsTableMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_MeetingsTableMouseClicked
        // TODO add your handling code here:
    }//GEN-LAST:event_MeetingsTableMouseClicked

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

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        FlatLaf.registerCustomDefaultsSource("raven.table");
        FlatMacDarkLaf.setup();
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new RecoverPage().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    public static javax.swing.JLabel Accept_SforM;
    public static javax.swing.JLabel LoginHistory;
    public static javax.swing.JLabel MainPage;
    private javax.swing.JTable ManagersTable;
    private javax.swing.JTable MeetingsTable;
    private javax.swing.JTable SecretaryTable;
    private textfield.TextField eorp;
    private textfield.TextField eorp2;
    private textfield.TextField eorp3;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JSeparator jSeparator1;
    public static javax.swing.JSeparator jSeparator4;
    public static javax.swing.JSeparator jSeparator5;
    public static javax.swing.JSeparator jSeparator6;
    private javax.swing.JTabbedPane jTabbedPane1;
    private javax.swing.JLabel ll;
    private javax.swing.JLabel logout;
    private javax.swing.JLabel meetings;
    private javax.swing.JScrollPane scroll;
    private javax.swing.JScrollPane scroll1;
    private javax.swing.JScrollPane scroll2;
    // End of variables declaration//GEN-END:variables
}
