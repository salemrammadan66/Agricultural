package agricaltural_Ar_new;

import agriculture.*;
import java.awt.Color;
import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.themes.FlatMacDarkLaf;
import com.formdev.flatlaf.themes.FlatMacLightLaf;
import javax.swing.table.DefaultTableModel;
import raven.table.TableGradientCell;
import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import javax.swing.*;
import java.awt.event.MouseEvent;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import javaswingdev.message.MessageDialog;
import javaswingdev.message.MessageDialog1;
import javax.swing.table.TableColumnModel;
import javax.swing.table.TableRowSorter;
import org.json.JSONArray;
import org.json.JSONObject;
import raven.toast.Notifications;

/**
 *
 * @author zeyad
 */
public class TheMainPage_AR extends javax.swing.JFrame {

    /**
     * Creates new form TheMainPage_AR
     */
    private static HttpURLConnection connection;

    int frame_width, frame_height, position_x, position_y;
    public String password;
    private JMenuItem deleteItem;
    private JMenuItem updateItem;
    private JMenuItem done;
    private Map<Integer, String> linkMap;
    private Map<Integer, Integer> meetId;

    public void addLink(int rowNumber, String link) {
        linkMap.put(rowNumber, link);
    }

    // Method to get the link for a specific row number
    public String getLink(int rowNumber) {
        return linkMap.get(rowNumber);
    }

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

    public TheMainPage_AR() {
        initComponents();
        setting();
        meetId = new HashMap<>();
        linkMap = new HashMap<>();
    }

    public final void setting() {
        //make table color like the background 
        theMainPtable.setBackground(jPanel1.getBackground());
        //flatlaf settings and maximized screen 
        new Agriculture().frame_size(this, frame_width, frame_height, position_x, position_y);
        new Agriculture().flatlaf_setting(this);
        FlatMacDarkLaf.setup();
        FlatLaf.updateUI();
        //execute all methods 
        tableSetting();
        clickOnRowSetting();
        //to serach inside a table by name and set the username with the searched name if there is no data return the first name in the table
        eorp.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                if (eorp.getText().isEmpty()) {
                    meetingsnum.setText(0 + "");
                    username.setText("اسم المدير");
                    nearestM.setText("اسم المدير");
                    nearestD.setText("");
                    String searchText = eorp.getText().trim();
                    searchAndDisplayResults(searchText);
                } else {
                    String searchText = eorp.getText().trim();
                    searchAndDisplayResults(searchText);
                    DefaultTableModel model = (DefaultTableModel) theMainPtable.getModel();
                    try {
                        if (model.getRowCount() > 0 && model.getColumnCount() > 0) {
                            String x = (String) theMainPtable.getValueAt(0, 0);
                            username.setText(shortenName(x));
                            nearestM.setText(shortenName(x));
                            String date = (String) theMainPtable.getValueAt(0, 2);
                            nearestD.setText(getNearestDateAsString(theMainPtable, 2));
                        } else {
                            // Handle case when no data is returned
                            eorp.setShadowColor(Color.red);
                        }
                    } catch (Exception ex) {
                        System.out.println(ex);
                    }
                }
            }
        });
        eorp.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "أبحث بأسم المدير");
        Notifications.getInstance().show(Notifications.Type.SUCCESS, 1500, "مرحبا سيكريتر");
    }

    public static String getNearestDateAsString(JTable table, int columnIndex) {
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        Date today = new Date();

        Date nearestDate = null;
        long nearestDifference = Long.MAX_VALUE;

        for (int row = 0; row < table.getRowCount(); row++) {
            try {
                Object dateObj = table.getValueAt(row, columnIndex);
                if (dateObj instanceof String) {
                    Date date = dateFormat.parse((String) dateObj);
                    long difference = Math.abs(date.getTime() - today.getTime());
                    if (difference < nearestDifference) {
                        nearestDifference = difference;
                        nearestDate = date;
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        if (nearestDate != null) {
            return dateFormat.format(nearestDate);
        } else {
            return ""; // Return empty string if no nearest date found
        }
    }

    //to return the number of managers 
    class getUniqueData extends Thread {

        public void run() {
            int counter = 0;
            if (Agriculture.isConnected()) {
                try {

                    URL url = new URL(Agriculture.domain + "/secretary/getSecManagers");

                    // Create connection
                    HttpURLConnection connection = (HttpURLConnection) url.openConnection();

                    // Set request method
                    connection.setRequestMethod("GET");

                    // Set token header
                    connection.setRequestProperty("token", Login_AR.getToken());

                    // Get response code
                    int responseCode = connection.getResponseCode();
                    System.out.println("Response Code: " + responseCode);

                    // Read response
                    BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                    String inputLine;
                    StringBuffer response = new StringBuffer();
                    while ((inputLine = in.readLine()) != null) {
                        response.append(inputLine);
                    }

                    JSONObject jsonResponse = new JSONObject(response.toString());
                    JSONArray meetingsArray = jsonResponse.getJSONArray("managers");

                    Managerscount.setText("" + meetingsArray.length());

                    in.close();

                    // Parse the JSON response
                    System.out.println("Response: " + response.toString());

                } catch (Exception e) {
                    e.printStackTrace();
                }
            } else {
                Notifications.getInstance().show(Notifications.Type.ERROR, "لا يوجد اتصال بالانترنت");
            }
        }
    }
    //allow to search in table

    public void searchAndDisplayResults(String searchText) {
        DefaultTableModel model = (DefaultTableModel) theMainPtable.getModel();
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        theMainPtable.setRowSorter(sorter);

        RowFilter<DefaultTableModel, Object> rf = null;
        try {
            // Apply the search filter only to the first column
            rf = RowFilter.regexFilter("(?i)" + searchText, 0); // 0 represents the first column
        } catch (java.util.regex.PatternSyntaxException e) {
            return;
        }
        sorter.setRowFilter(rf);

        // Count meetings for the searched manager (with partial name matching)
        int rowCount = theMainPtable.getRowCount();
        int meetingCount = 0;
        for (int i = 0; i < rowCount; i++) {
            String managerName = (String) theMainPtable.getValueAt(i, 0); // Retrieve value from the first column
            if (managerName != null && managerName.toLowerCase().contains(searchText.toLowerCase().trim())) {
                meetingCount++;
            }
        }
        // Display meeting count for the searched manager
        System.out.println("Meeting count for manager " + searchText + ": " + meetingCount);
        if (!eorp.getText().isEmpty()) {
            meetingsnum.setText(meetingCount + "");
        } else {
            meetingsnum.setText(0 + "");
        }
    }

    //idk 
    public void tableSetting() {
        theMainPtable.setDefaultRenderer(Object.class, new TableGradientCell());
        jPanel1.putClientProperty(FlatClientProperties.STYLE, ""
                + "border:1,1,1,1,$TableHeader.bottomSeparatorColor,,10");
        theMainPtable.getTableHeader().putClientProperty(FlatClientProperties.STYLE, ""
                + "hoverBackground:null;"
                + "pressedBackground:null;"
                + "separatorColor:$TableHeader.background");
        scroll.putClientProperty(FlatClientProperties.STYLE, ""
                + "border:3,0,3,0,$Table.background,10,10");
        scroll.getVerticalScrollBar().putClientProperty(FlatClientProperties.STYLE, ""
                + "hoverTrackColor:null");
        eorp.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "البحث");
    }

    //appear a popup menu with delete , update , done
    public void clickOnRowSetting() {
        JPopupMenu popupMenu = new JPopupMenu(); // Create a JPopupMenu instance

        deleteItem = new JMenuItem("حذف");
        updateItem = new JMenuItem("تعديل");
        done = new JMenuItem("تغير الحالة"); // Initialize the 'done' JMenuItem

        // Add ActionListener for the "Delete" option
        deleteItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int selectedRow = theMainPtable.getSelectedRow();
                // Check if a row is selected
                if (Agriculture.isConnected()) {
                    if (selectedRow >= 0) {
                        try {
                            // API endpoint URL for delete operation
                            URL url = new URL(Agriculture.domain + "/secretary/deleteMeeting/" + getMeet(selectedRow));

                            // Open a connection to the URL
                            HttpURLConnection connection = (HttpURLConnection) url.openConnection();

                            // Set the request method to DELETE
                            connection.setRequestMethod("DELETE");

                            // Set request headers
                            connection.setRequestProperty("token", Login_AR.getToken());

                            // Get the response code
                            int responseCode = connection.getResponseCode();
                            System.out.println("Response Code: " + responseCode);

                            // Read the response from the server
                            BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                            String inputLine;
                            StringBuffer response = new StringBuffer();
                            while ((inputLine = reader.readLine()) != null) {
                                response.append(inputLine);
                            }
                            reader.close();

                            // Print the response
                            System.out.println("Response: " + response.toString());
                            JSONObject jsonObject = new JSONObject(response.toString());

                            boolean success = jsonObject.getBoolean("success");
                            String message = jsonObject.getString("message");

                            System.out.println("Success: " + success);
                            System.out.println("Message: " + message);

                            // Show notification based on response
                            if (success) {
                                String arr[] = message.split(",");
                                String word = arr[0];
                                if ("Meeting Deleted Successfully".equals(word)) {
                                    Notifications.getInstance().show(Notifications.Type.SUCCESS, "تم حذف الاجتماع بنجاح");
                                }
                                new Tableinsert().start();
                            } else {
                                Notifications.getInstance().show(Notifications.Type.ERROR, message);
                            }
                        } catch (Exception ex) {
                            System.out.println(ex);
                        }

                    } else {
                        Notifications.getInstance().show(Notifications.Type.ERROR, "لا يوجد صف مختار");
                    }
                } else {
                    Notifications.getInstance().show(Notifications.Type.ERROR, "لا يوجد اتصال بالانترنت");
                }
            }
        });

        // Add ActionListener for the "Update" option
        updateItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int selectedRow = theMainPtable.getSelectedRow();
                System.out.println(selectedRow);

                // Check if a row is selected
                if (Agriculture.isConnected()) {
                    if (selectedRow >= 0) {
                        // Access the data only if a row is selected
                        DefaultTableModel dtm = (DefaultTableModel) theMainPtable.getModel();
                        String checkdate = (String) dtm.getValueAt(selectedRow, 2);
                        String checktime = (String) dtm.getValueAt(selectedRow, 1);
                        // Get the current date and time
                        LocalDateTime currentDateTime = LocalDateTime.now();

                        // Define the format of the date and time string
                        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

                        // Parse the given date and time string
                        System.out.println("passing d&t");
                        LocalDateTime meetingDateTime = LocalDateTime.parse(checkdate + " " + checktime, formatter);
                        if (currentDateTime.isAfter(meetingDateTime) || currentDateTime.isEqual(meetingDateTime)) {
                            Notifications.getInstance().show(Notifications.Type.ERROR, "لا يمكنك تعديل اجتماع انتهي");
                        } else {
                            // Access the data only if a row is selected
                            String Magername = (String) dtm.getValueAt(selectedRow, 0);
                            String about = (String) dtm.getValueAt(selectedRow, 3);
                            String notes = (String) dtm.getValueAt(selectedRow, 6);
                            String person = (String) dtm.getValueAt(selectedRow, 7);
                            String address = (String) dtm.getValueAt(selectedRow, 5);
                            String time = (String) dtm.getValueAt(selectedRow, 1);
                            String date = (String) dtm.getValueAt(selectedRow, 2);
                            String inorout = (String) dtm.getValueAt(selectedRow, 4);
                            String fileName = (String) dtm.getValueAt(selectedRow, 9);

                            if (isLight() == true) {
                                TheMainPage_AR.this.dispose();
                                MainPage_AR m = new MainPage_AR();
                                m.setLight(true);
                                m.setVisible(true);
                            } else {
                                TheMainPage_AR.this.dispose();
                                MainPage_AR m = new MainPage_AR();
                                m.setLight(false);
                                m.setVisible(true);
                            }

                            MainPage_AR.GlobalMeetingID = getMeet(selectedRow);
                            MainPage_AR.GlobalManagerName = Magername;
                            MainPage_AR.meetingdate.setText(date);
                            MainPage_AR.meetingtime.setText(time);
                            MainPage_AR.meetingtopic.setText(about);
                            MainPage_AR.comments.setText(notes);
                            MainPage_AR.address.setText(address);
                            MainPage_AR.eorp.setText(person);
                            MainPage_AR.selectedF.setText(fileName);
                            MainPage_AR.theMainPageFileLink = getLink(selectedRow);

                            if (inorout.equals("في الخارج")) {
                                MainPage_AR.outsideRB.setSelected(true);
                                MainPage_AR.insideRB.setSelected(false);
                            } else {
                                MainPage_AR.outsideRB.setSelected(false);
                                MainPage_AR.insideRB.setSelected(true);
                            }
                            MainPage_AR.jComboBox1.setSelectedItem("تعديل");
                        }
                    } else {
                        // Handle the case when no row is selected (show a message, etc.)
                        Notifications.getInstance().show(Notifications.Type.INFO, "لم يتم اختيار صف");
                    }
                } else {
                    Notifications.getInstance().show(Notifications.Type.ERROR, "لا يوجد اتصال بالانترنت");
                }
            }
        });
        done.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Get the selected row index
                int selectedRow = theMainPtable.getSelectedRow();

                // Check if a valid row is selected
                if (Agriculture.isConnected()) {
                    if (selectedRow >= 0) {
                        // Get the current status of the selected row
                        Object currentStatus = theMainPtable.getValueAt(selectedRow, 8);

                        // Toggle between "Done" and "Not done"
                        String newStatus = (currentStatus != null && currentStatus.equals("أكتمل")) ? "لم يكتمل" : "أكتمل";

                        // Update the status of the selected row
                        theMainPtable.setValueAt(newStatus, selectedRow, 8);
                        if ((theMainPtable.getValueAt(selectedRow, 8).equals("لم يكتمل") || theMainPtable.getValueAt(selectedRow, 8).equals("")) && done.getText().equals("Not Done")) {
                            popupMenu.remove(done);
                            popupMenu.add(done);
                        } else if (!theMainPtable.getValueAt(selectedRow, 8).equals("لم يكتمل") && done.getText().equals("أكتمل")) {
                            popupMenu.remove(done);
                            popupMenu.add(done);
                        } else {
                            popupMenu.remove(done);
                            popupMenu.add(done);
                        }
                        try {
                            // API endpoint URL
                            String endpointUrl = Agriculture.domain + "/secretary/changeStatus/" + getMeet(selectedRow);
                            URL url = new URL(endpointUrl);

                            // Open a connection to the URL
                            HttpURLConnection connection = (HttpURLConnection) url.openConnection();

                            // Set the request method to POST
                            connection.setRequestMethod("POST");

                            // Set request headers
                            connection.setRequestProperty("Content-Type", "application/json");
                            connection.setRequestProperty("token", Login_AR.getToken());

                            // Construct the request body
                            JSONObject requestBody = new JSONObject();
                            String sentStatues = null;
                            if (newStatus.equals("أكتمل")) {
                                sentStatues = "Done";
                            } else if (newStatus.equals("لم يكتمل")) {
                                sentStatues = "Not Done";
                            }
                            requestBody.put("status", sentStatues);

                            // Enable output for sending data
                            connection.setDoOutput(true);

                            // Write the request body to the connection's output stream
                            try (OutputStream outputStream = connection.getOutputStream()) {
                                byte[] requestBodyBytes = requestBody.toString().getBytes(StandardCharsets.UTF_8);
                                outputStream.write(requestBodyBytes, 0, requestBodyBytes.length);
                            }

                            // Get the response code
                            int responseCode = connection.getResponseCode();
                            System.out.println("Response Code: " + responseCode);

                            // Read the response from the server
                            try (BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()))) {
                                StringBuilder response = new StringBuilder();
                                String inputLine;
                                while ((inputLine = reader.readLine()) != null) {
                                    response.append(inputLine);
                                }

                                // Print the response
                                System.out.println("Response: " + response.toString());

                                // Parse the response JSON
                                JSONObject jsonResponse = new JSONObject(response.toString());
                                boolean success = jsonResponse.getBoolean("success");
                                String message = jsonResponse.getString("message");

                                System.out.println("Success: " + success);
                                if (success) {
                                    String arr[] = message.split(",");
                                    String word = arr[0];
                                    if ("Meeting Status Changed Successfully".equals(word)) {
                                        Notifications.getInstance().show(Notifications.Type.SUCCESS, 1500, "تم تغيير حالة الاجتماع بنجاح");
                                    } else {
                                        Notifications.getInstance().show(Notifications.Type.SUCCESS, 2000, message);
                                    }
                                } else {
                                    Notifications.getInstance().show(Notifications.Type.ERROR, 2000, message);
                                }
                            }
                        } catch (Exception ex) {
                            ex.printStackTrace();
                        }

                    } else {
                        Notifications.getInstance().show(Notifications.Type.INFO, "لا يوجد صف مختار");
                    }
                } else {
                    Notifications.getInstance().show(Notifications.Type.ERROR, "لا يوجد اتصال بالانترنت");
                }
            }
        });

        // Add menu items to the popup menu
        popupMenu.add(deleteItem);
        popupMenu.add(updateItem);
        popupMenu.add(done);

        // Attach the popup menu to the JTable
        theMainPtable.setComponentPopupMenu(popupMenu);

        // Add MouseListener to the table for right-click detection
        theMainPtable.addMouseListener(new MouseAdapter() {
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
                    URL url = new URL(Agriculture.domain + "/secretary/getSecMeetings");

                    // Create connection
                    HttpURLConnection connection = (HttpURLConnection) url.openConnection();

                    // Set request method
                    connection.setRequestMethod("GET");

                    // Set token header
                    connection.setRequestProperty("token", Login_AR.getToken());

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

                    // Check if the response contains a "meetings" array
                    if (jsonResponse.has("meetings")) {
                        JSONArray meetingsArray = jsonResponse.getJSONArray("meetings");

                        DefaultTableModel dtm = (DefaultTableModel) theMainPtable.getModel();
                        dtm.setNumRows(0);

                        // Iterate over the array of meetings
                        for (int i = 0; i < meetingsArray.length(); i++) {
                            JSONObject jsonObject = meetingsArray.getJSONObject(i);
                            try {
                                String attachmentName = jsonObject.optString("attachmentName", "لا يوجد ملف");
                                String statues = jsonObject.getString("statues");
                                if (statues.equals("Done")) {
                                    statues = "أكتمل";
                                } else if (statues.equals("Not Done") || statues.equals("not done")) {
                                    statues = "لم يكتمل";
                                }
                                String statues2 = jsonObject.getString("in_or_out");
                                if (statues2.equals("Inside")) {
                                    statues2 = "في الداخل";
                                } else if (statues2.equals("Outside")) {
                                    statues2 = "في الخارج";
                                }
                                Object[] rowData = {
                                    jsonObject.getString("Manager_Name"),
                                    jsonObject.getString("time"),
                                    jsonObject.getString("date"),
                                    jsonObject.getString("about"),
                                    statues2,
                                    jsonObject.getString("address"),
                                    jsonObject.getString("notes"),
                                    jsonObject.getString("person"),
                                    statues,
                                    jsonObject.getString("Secertary_Name") + " " + jsonObject.getString("Secertary_LastName"),
                                    attachmentName
                                };
                                dtm.addRow(rowData);
                                addMeet(i, jsonObject.getInt("meeting_id"));
                                addLink(i, jsonObject.optString("attachmentLink"));
                            } catch (Exception e) {
                                System.out.println("Error processing meeting at index " + i + ": " + e.getMessage());
                            }
                        }
                    } else {
                        System.out.println("No 'meetings' array found in the response.");
                    }
                } catch (Exception ex) {
                    System.out.println("Error fetching or processing data: " + ex.getMessage());
                }
            } else {
                Notifications.getInstance().show(Notifications.Type.ERROR, "لا يوجد اتصال يالأنترنت");
            }
        }
    }

    class meetingsnum extends Thread {

        public void run() {
            DefaultTableModel dtm = (DefaultTableModel) theMainPtable.getModel();
            meetingsnum.setText(dtm.getRowCount() + "");
        }
    }

    class x extends Thread {

        public void run() {
            if (Agriculture.isConnected()) {
                try {
                    URL url = new URL(Agriculture.domain + "/secretary/getSecDetails");

                    // Create connection
                    HttpURLConnection connection = (HttpURLConnection) url.openConnection();

                    // Set request method
                    connection.setRequestMethod("GET");

                    // Set token header
                    connection.setRequestProperty("token", Login_AR.getToken());

                    // Get response code
                    int responseCode = connection.getResponseCode();
                    System.out.println("Response Code: " + responseCode);

                    // Read response
                    BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                    String inputLine;
                    StringBuffer response = new StringBuffer();
                    while ((inputLine = in.readLine()) != null) {
                        response.append(inputLine);
                    }
                    in.close();

                    // Parse the JSON response
                    System.out.println("Response: " + response.toString());
                    JSONObject jsonResponse = new JSONObject(response.toString());

                    // Get the success flag
                    boolean success = jsonResponse.getBoolean("success");
                    System.out.println("Success: " + success);

                    if (success) {
                        // Get the secretary object
                        JSONObject secretary = jsonResponse.getJSONObject("secertary");

                        // Get attributes of the secretary
                        String firstName = secretary.getString("first_name");

                        secWelcomeMsg.setText("! " + firstName + "اهلا بك ");
                    } else {
                        System.out.println("Failed to retrieve secretary details.");
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            } else {
                Notifications.getInstance().show(Notifications.Type.ERROR, "لا يوجد اتصال بالانترنت");
            }
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        ll = new javax.swing.JLabel();
        mainpage = new javax.swing.JLabel();
        jSeparator1 = new javax.swing.JSeparator();
        mgrctrllist = new javax.swing.JLabel();
        jSeparator5 = new javax.swing.JSeparator();
        mgrcreate = new javax.swing.JLabel();
        jSeparator4 = new javax.swing.JSeparator();
        logout = new javax.swing.JLabel();
        eorp = new textfield.TextField();
        scroll = new javax.swing.JScrollPane();
        theMainPtable = new javax.swing.JTable();
        secWelcomeMsg = new javax.swing.JLabel();
        panel1 = new components.Panel();
        jLabel3 = new javax.swing.JLabel();
        Managerscount = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        panel6 = new components.Panel();
        nearestD = new javax.swing.JLabel();
        jLabel15 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        nearestM = new javax.swing.JLabel();
        jSeparator3 = new javax.swing.JSeparator();
        jLabel6 = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        panel7 = new components.Panel();
        jLabel10 = new javax.swing.JLabel();
        meetingsnum = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        username = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jSeparator2 = new javax.swing.JSeparator();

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

        mainpage.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        mainpage.setForeground(new java.awt.Color(50, 213, 131));
        mainpage.setText("صفحة التعديل");
        mainpage.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                mainpageMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                mainpageMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                mainpageMouseExited(evt);
            }
        });

        jSeparator1.setBackground(new java.awt.Color(50, 213, 131));
        jSeparator1.setForeground(new java.awt.Color(50, 213, 131));

        mgrctrllist.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        mgrctrllist.setForeground(new java.awt.Color(50, 213, 131));
        mgrctrllist.setText("اضافة مدير");
        mgrctrllist.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                mgrctrllistMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                mgrctrllistMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                mgrctrllistMouseExited(evt);
            }
        });

        jSeparator5.setBackground(new java.awt.Color(50, 213, 131));
        jSeparator5.setForeground(new java.awt.Color(50, 213, 131));

        mgrcreate.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        mgrcreate.setForeground(new java.awt.Color(50, 213, 131));
        mgrcreate.setText("أنشاء حساب مدير");
        mgrcreate.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                mgrcreateMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                mgrcreateMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                mgrcreateMouseExited(evt);
            }
        });

        jSeparator4.setBackground(new java.awt.Color(50, 213, 131));
        jSeparator4.setForeground(new java.awt.Color(50, 213, 131));

        logout.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        logout.setForeground(new java.awt.Color(222, 253, 249));
        logout.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Image/log-out.png"))); // NOI18N
        logout.setText("تسجيل خروج");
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

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(mainpage, javax.swing.GroupLayout.PREFERRED_SIZE, 139, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, 109, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addComponent(mgrcreate, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jSeparator4, javax.swing.GroupLayout.PREFERRED_SIZE, 139, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(mgrctrllist, javax.swing.GroupLayout.PREFERRED_SIZE, 139, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jSeparator5, javax.swing.GroupLayout.PREFERRED_SIZE, 88, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(logout)
                    .addComponent(ll))
                .addContainerGap(49, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(ll)
                .addGap(40, 40, 40)
                .addComponent(mainpage)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, 11, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(mgrctrllist)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator5, javax.swing.GroupLayout.PREFERRED_SIZE, 11, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(mgrcreate)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator4, javax.swing.GroupLayout.PREFERRED_SIZE, 11, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(logout)
                .addGap(56, 56, 56))
        );

        eorp.setBackground(new java.awt.Color(50, 54, 68));
        eorp.setForeground(new java.awt.Color(126, 126, 190));
        eorp.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                eorpActionPerformed(evt);
            }
        });

        theMainPtable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "المدير", "الوقت", "التاريخ", "الموضوع", "داخل ام خارج الهيئة", "العنوان", "الملاحظات", "الشخص", "الحالة", "مضاف بواسطة", "الملف"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        theMainPtable.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                theMainPtableMouseClicked(evt);
            }
        });
        scroll.setViewportView(theMainPtable);

        secWelcomeMsg.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        secWelcomeMsg.setForeground(new java.awt.Color(244, 253, 255));
        secWelcomeMsg.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        secWelcomeMsg.setText("اهلا بك زياد !");
        secWelcomeMsg.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                secWelcomeMsgMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                secWelcomeMsgMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                secWelcomeMsgMouseExited(evt);
            }
        });

        panel1.setBackground(new java.awt.Color(244, 253, 255));

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(50, 213, 131));
        jLabel3.setText("المديرون");

        Managerscount.setFont(new java.awt.Font("Segoe UI", 1, 26)); // NOI18N
        Managerscount.setForeground(new java.awt.Color(0, 0, 102));
        Managerscount.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Image/office.png"))); // NOI18N
        Managerscount.setText("0");

        jLabel4.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Image/management (1).png"))); // NOI18N

        javax.swing.GroupLayout panel1Layout = new javax.swing.GroupLayout(panel1);
        panel1.setLayout(panel1Layout);
        panel1Layout.setHorizontalGroup(
            panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel4)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 266, Short.MAX_VALUE)
                .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(Managerscount)
                    .addComponent(jLabel3))
                .addContainerGap())
        );
        panel1Layout.setVerticalGroup(
            panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jLabel4, javax.swing.GroupLayout.DEFAULT_SIZE, 42, Short.MAX_VALUE)
                    .addComponent(jLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(Managerscount, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(133, Short.MAX_VALUE))
        );

        panel6.setBackground(new java.awt.Color(244, 253, 255));

        nearestD.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        nearestD.setForeground(new java.awt.Color(0, 0, 102));
        nearestD.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        nearestD.setText("14/1/2024");

        jLabel15.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel15.setForeground(new java.awt.Color(0, 0, 102));
        jLabel15.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Image/schedule.png"))); // NOI18N

        jLabel12.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel12.setForeground(new java.awt.Color(0, 0, 102));
        jLabel12.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel12.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Image/manager (2).png"))); // NOI18N

        nearestM.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        nearestM.setForeground(new java.awt.Color(0, 0, 102));
        nearestM.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        nearestM.setText("اسم المدير");

        jSeparator3.setBackground(new java.awt.Color(255, 255, 255));
        jSeparator3.setForeground(new java.awt.Color(0, 0, 0));

        jLabel6.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(50, 213, 131));
        jLabel6.setText("اقرب موعد");

        jLabel1.setBackground(new java.awt.Color(0, 0, 0));
        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(0, 0, 102));
        jLabel1.setText("اسم المدير : ");

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(0, 0, 102));
        jLabel2.setText("التاريخ : ");

        javax.swing.GroupLayout panel6Layout = new javax.swing.GroupLayout(panel6);
        panel6.setLayout(panel6Layout);
        panel6Layout.setHorizontalGroup(
            panel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel6Layout.createSequentialGroup()
                .addContainerGap(53, Short.MAX_VALUE)
                .addGroup(panel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panel6Layout.createSequentialGroup()
                        .addComponent(jSeparator3, javax.swing.GroupLayout.PREFERRED_SIZE, 212, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(84, 84, 84))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panel6Layout.createSequentialGroup()
                        .addGroup(panel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panel6Layout.createSequentialGroup()
                                .addComponent(nearestD)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jLabel2))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panel6Layout.createSequentialGroup()
                                .addComponent(nearestM, javax.swing.GroupLayout.PREFERRED_SIZE, 169, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jLabel1)))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(panel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel12)
                            .addComponent(jLabel15))
                        .addGap(21, 21, 21))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panel6Layout.createSequentialGroup()
                        .addComponent(jLabel6)
                        .addGap(146, 146, 146))))
        );
        panel6Layout.setVerticalGroup(
            panel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel6Layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(jLabel6)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator3, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(panel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel12)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(nearestM)
                        .addComponent(jLabel1)))
                .addGap(30, 30, 30)
                .addGroup(panel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jLabel2)
                        .addComponent(nearestD))
                    .addComponent(jLabel15))
                .addContainerGap(49, Short.MAX_VALUE))
        );

        panel7.setBackground(new java.awt.Color(50, 213, 131));

        jLabel10.setFont(new java.awt.Font("Segoe UI", 1, 22)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(222, 253, 249));
        jLabel10.setText("المواعيد القادمة");

        meetingsnum.setFont(new java.awt.Font("Segoe UI", 1, 22)); // NOI18N
        meetingsnum.setForeground(new java.awt.Color(222, 253, 249));
        meetingsnum.setText("0");
        meetingsnum.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                meetingsnumKeyPressed(evt);
            }
        });

        jLabel11.setFont(new java.awt.Font("Segoe UI", 1, 22)); // NOI18N
        jLabel11.setForeground(new java.awt.Color(222, 253, 249));
        jLabel11.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Image/meeting.png"))); // NOI18N

        username.setFont(new java.awt.Font("Segoe UI", 1, 26)); // NOI18N
        username.setForeground(new java.awt.Color(222, 253, 249));
        username.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        username.setText("اسم المدير");

        jLabel7.setFont(new java.awt.Font("Segoe UI", 1, 26)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(222, 253, 249));
        jLabel7.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Image/manager (2).png"))); // NOI18N

        jSeparator2.setBackground(new java.awt.Color(255, 255, 255));
        jSeparator2.setForeground(new java.awt.Color(0, 0, 0));

        javax.swing.GroupLayout panel7Layout = new javax.swing.GroupLayout(panel7);
        panel7.setLayout(panel7Layout);
        panel7Layout.setHorizontalGroup(
            panel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel7Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel11)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(meetingsnum, javax.swing.GroupLayout.PREFERRED_SIZE, 19, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel10)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(panel7Layout.createSequentialGroup()
                .addGap(81, 81, 81)
                .addGroup(panel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jSeparator2, javax.swing.GroupLayout.PREFERRED_SIZE, 230, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(panel7Layout.createSequentialGroup()
                        .addComponent(username, javax.swing.GroupLayout.PREFERRED_SIZE, 155, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jLabel7, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(8, 8, 8)))
                .addGap(65, 65, 65))
        );
        panel7Layout.setVerticalGroup(
            panel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel7Layout.createSequentialGroup()
                .addGroup(panel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panel7Layout.createSequentialGroup()
                        .addGap(17, 17, 17)
                        .addComponent(username, javax.swing.GroupLayout.DEFAULT_SIZE, 59, Short.MAX_VALUE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panel7Layout.createSequentialGroup()
                        .addGap(26, 26, 26)
                        .addComponent(jLabel7, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(14, 14, 14)))
                .addComponent(jSeparator2, javax.swing.GroupLayout.PREFERRED_SIZE, 17, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(16, 16, 16)
                .addGroup(panel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel11, javax.swing.GroupLayout.DEFAULT_SIZE, 55, Short.MAX_VALUE)
                    .addGroup(panel7Layout.createSequentialGroup()
                        .addGap(10, 10, 10)
                        .addGroup(panel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(meetingsnum, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel10))))
                .addGap(45, 45, 45))
        );

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(scroll)
                        .addContainerGap())
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 42, Short.MAX_VALUE)
                        .addComponent(panel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 42, Short.MAX_VALUE)
                        .addComponent(panel7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 45, Short.MAX_VALUE)
                        .addComponent(panel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap(48, Short.MAX_VALUE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(32, 32, 32)
                        .addComponent(eorp, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(secWelcomeMsg, javax.swing.GroupLayout.PREFERRED_SIZE, 168, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(14, 14, 14))))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(eorp, javax.swing.GroupLayout.PREFERRED_SIZE, 49, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(secWelcomeMsg, javax.swing.GroupLayout.PREFERRED_SIZE, 49, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(91, 91, 91)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(panel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(panel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(panel7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(scroll, javax.swing.GroupLayout.DEFAULT_SIZE, 465, Short.MAX_VALUE))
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

    private void secWelcomeMsgMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_secWelcomeMsgMouseClicked
        // TODO add your handling code here:
    }//GEN-LAST:event_secWelcomeMsgMouseClicked

    private void secWelcomeMsgMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_secWelcomeMsgMouseEntered
        // TODO add your handling code here:
    }//GEN-LAST:event_secWelcomeMsgMouseEntered

    private void secWelcomeMsgMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_secWelcomeMsgMouseExited
        // TODO add your handling code here:
    }//GEN-LAST:event_secWelcomeMsgMouseExited

    private void theMainPtableMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_theMainPtableMouseClicked
        // TODO add your handling code here:
    }//GEN-LAST:event_theMainPtableMouseClicked

    private void formWindowOpened(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_formWindowOpened
        if (isLight()) {
            FlatMacLightLaf.setup();
            FlatLaf.updateUI();
            jPanel1.setBackground(Color.decode("#DEFDF9"));
            jPanel2.setBackground(Color.decode("#28aa68"));
            eorp.setBackground(Color.WHITE);
            eorp.setBackground(Color.WHITE);
            mainpage.setForeground(Color.decode("#DEFDF9"));
            mgrcreate.setForeground(Color.decode("#DEFDF9"));
            mgrctrllist.setForeground(Color.decode("#DEFDF9"));
            secWelcomeMsg.setForeground(Color.BLACK);
            jSeparator1.setForeground(Color.decode("#DEFDF9"));
            jSeparator4.setForeground(Color.decode("#DEFDF9"));
            jSeparator5.setForeground(Color.decode("#DEFDF9"));
            TableGradientCell x = new TableGradientCell();
            x.col = "#DEFDF9";
            x.col2 = "#DEFDF9";
            theMainPtable.setBackground(jPanel1.getBackground());
        } else {
            TableGradientCell x = new TableGradientCell();
            x.col = "#272A37";
            x.col2 = "#272A37";
        }

        Tableinsert t = new Tableinsert();
        t.start();

        getUniqueData gu = new getUniqueData();
        gu.start();

        new x().start();

    }//GEN-LAST:event_formWindowOpened

    private void meetingsnumKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_meetingsnumKeyPressed

    }//GEN-LAST:event_meetingsnumKeyPressed

    private void formWindowClosing(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_formWindowClosing
        save_language();
        if (isLight()) {
            saveMode("Light");
        } else {
            saveMode("Dark");
        }
    }//GEN-LAST:event_formWindowClosing

    private void eorpActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_eorpActionPerformed

    }//GEN-LAST:event_eorpActionPerformed

    private void mainpageMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_mainpageMouseClicked
        if (isLight() == true) {
            this.dispose();
            MainPage_AR m = new MainPage_AR();
            m.setLight(true);
            m.setVisible(true);
        } else {
            this.dispose();
            MainPage_AR m = new MainPage_AR();
            m.setVisible(true);
        }
    }//GEN-LAST:event_mainpageMouseClicked

    private void mainpageMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_mainpageMouseEntered
        if (!isLight()) {
            if (mainpage.getForeground().equals(Color.decode("#32D583"))) {
                mainpage.setForeground(Color.decode("#29AA68"));
            } else {
                mainpage.setForeground(Color.decode("#DEFDF9"));
            }
        } else {
            if (mainpage.getForeground().equals(Color.WHITE)) {
                mainpage.setForeground(Color.decode("#DEFDF9"));
            } else {
                mainpage.setForeground(Color.WHITE);
            }
        }
    }//GEN-LAST:event_mainpageMouseEntered

    private void mainpageMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_mainpageMouseExited
        if (!isLight()) {
            if (mainpage.getForeground().equals(Color.decode("#29AA68"))) {
                mainpage.setForeground(Color.decode("#32D583"));
            } else {
                mainpage.setForeground(Color.decode("#29AA68"));
            }
        } else {
            if (mainpage.getForeground().equals(Color.decode("#DEFDF9"))) {
                mainpage.setForeground(Color.WHITE);
            } else {
                mainpage.setForeground(Color.decode("#DEFDF9"));
            }
        }
    }//GEN-LAST:event_mainpageMouseExited

    private void mgrctrllistMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_mgrctrllistMouseClicked
        if (isLight()) {
            ManagersControllList_AR m = new ManagersControllList_AR();
            m.setLight(true);
            dispose();
            m.setVisible(true);
        } else {
            ManagersControllList_AR m = new ManagersControllList_AR();
            dispose();
            m.setVisible(true);
        }
    }//GEN-LAST:event_mgrctrllistMouseClicked

    private void mgrctrllistMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_mgrctrllistMouseEntered
        if (!isLight()) {
            if (mgrctrllist.getForeground().equals(Color.decode("#32D583"))) {
                mgrctrllist.setForeground(Color.decode("#29AA68"));
            } else {
                mgrctrllist.setForeground(Color.decode("#DEFDF9"));
            }
        } else {
            if (mgrctrllist.getForeground().equals(Color.WHITE)) {
                mgrctrllist.setForeground(Color.decode("#DEFDF9"));
            } else {
                mgrctrllist.setForeground(Color.WHITE);
            }
        }
    }//GEN-LAST:event_mgrctrllistMouseEntered

    private void mgrctrllistMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_mgrctrllistMouseExited
        if (!isLight()) {
            if (mgrctrllist.getForeground().equals(Color.decode("#29AA68"))) {
                mgrctrllist.setForeground(Color.decode("#32D583"));
            } else {
                mgrctrllist.setForeground(Color.decode("#29AA68"));
            }
        } else {
            if (mgrctrllist.getForeground().equals(Color.decode("#DEFDF9"))) {
                mgrctrllist.setForeground(Color.WHITE);
            } else {
                mgrctrllist.setForeground(Color.decode("#DEFDF9"));
            }
        }
    }//GEN-LAST:event_mgrctrllistMouseExited

    private void mgrcreateMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_mgrcreateMouseClicked
        if (isLight()) {
            ManagerCreating_AR m = new ManagerCreating_AR();
            m.setLight(true);
            dispose();
            m.setVisible(true);
        } else {
            ManagerCreating_AR m = new ManagerCreating_AR();
            dispose();
            m.setVisible(true);
        }
    }//GEN-LAST:event_mgrcreateMouseClicked

    private void mgrcreateMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_mgrcreateMouseEntered
        if (!isLight()) {
            if (mgrcreate.getForeground().equals(Color.decode("#32D583"))) {
                mgrcreate.setForeground(Color.decode("#29AA68"));
            } else {
                mgrcreate.setForeground(Color.decode("#DEFDF9"));
            }
        } else {
            if (mgrcreate.getForeground().equals(Color.WHITE)) {
                mgrcreate.setForeground(Color.decode("#DEFDF9"));
            } else {
                mgrcreate.setForeground(Color.WHITE);
            }
        }
    }//GEN-LAST:event_mgrcreateMouseEntered

    private void mgrcreateMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_mgrcreateMouseExited
        if (!isLight()) {
            if (mgrcreate.getForeground().equals(Color.decode("#29AA68"))) {
                mgrcreate.setForeground(Color.decode("#32D583"));
            } else {
                mgrcreate.setForeground(Color.decode("#29AA68"));
            }
        } else {
            if (mgrcreate.getForeground().equals(Color.decode("#DEFDF9"))) {
                mgrcreate.setForeground(Color.WHITE);
            } else {
                mgrcreate.setForeground(Color.decode("#DEFDF9"));
            }
        }
    }//GEN-LAST:event_mgrcreateMouseExited

    private void logoutMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_logoutMouseClicked
        new Agriculture_AR().save_dimenstions(this);
        if (isLight()) {
            MessageDialog1 obj = new MessageDialog1(this);
            obj.showMessage("تسجيل خروج ؟", "هل أنت متأكد من أنك تريد المغادرة ؟،\n ستفقد كل أعمالك؟");
            if (obj.getMessageType() == MessageDialog1.MessageType.OK) {
                this.dispose();
                Login_AR l = new Login_AR();
                l.setLight(true);
                l.setVisible(true);
            } else {
            }
        } else {
            MessageDialog obj = new MessageDialog(this);
            obj.showMessage("تسجيل خروج ؟", "هل أنت متأكد من أنك تريد المغادرة ؟،\n ستفقد كل أعمالك؟");
            if (obj.getMessageType() == MessageDialog.MessageType.OK) {
                this.dispose();
                new Login_AR().setVisible(true);
            } else {
            }
        }
    }//GEN-LAST:event_logoutMouseClicked

    private void logoutMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_logoutMouseEntered

    }//GEN-LAST:event_logoutMouseEntered

    private void logoutMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_logoutMouseExited

    }//GEN-LAST:event_logoutMouseExited
    public static void exportToCSV(JTable table, String filename) {
        try {
            FileWriter csvWriter = new FileWriter(filename);

            // Write column names
            TableColumnModel columnModel = table.getColumnModel();
            for (int i = 0; i < columnModel.getColumnCount(); i++) {
                csvWriter.write(columnModel.getColumn(i).getHeaderValue().toString());
                if (i < columnModel.getColumnCount() - 1) {
                    csvWriter.write(",");
                }
            }
            csvWriter.write("\n");

            // Write data
            for (int i = 0; i < table.getRowCount(); i++) {
                for (int j = 0; j < table.getColumnCount(); j++) {
                    if (j == 8) { // Check if it's the column of "status"
                        csvWriter.write(table.getValueAt(i, j).toString()); // Write the data from "status" column
                    } else {
                        csvWriter.write(table.getValueAt(i, j).toString());
                    }
                    if (j < table.getColumnCount() - 1) {
                        csvWriter.write(",");
                    }
                }
                csvWriter.write("\n");
            }
            csvWriter.close();
            System.out.println("CSV file has been created successfully!");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void save_language() {
        String file = "files\\language.txt";
        try {
            FileWriter fw = new FileWriter(file);
            BufferedWriter bw = new BufferedWriter(fw);
            bw.write("Arabic");
            bw.close();
            fw.close();
        } catch (Exception ex) {
            System.out.println("error");
        }
    }

    public static String shortenName(String name) {
        if (name.length() > 15) {
            return name.substring(0, 15) + "...";
        } else {
            return name;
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
                new TheMainPage_AR().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    public static javax.swing.JLabel Managerscount;
    private textfield.TextField eorp;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JSeparator jSeparator2;
    private javax.swing.JSeparator jSeparator3;
    public static javax.swing.JSeparator jSeparator4;
    public static javax.swing.JSeparator jSeparator5;
    private javax.swing.JLabel ll;
    private javax.swing.JLabel logout;
    private javax.swing.JLabel mainpage;
    private javax.swing.JLabel meetingsnum;
    public static javax.swing.JLabel mgrcreate;
    public static javax.swing.JLabel mgrctrllist;
    private javax.swing.JLabel nearestD;
    private javax.swing.JLabel nearestM;
    private components.Panel panel1;
    private components.Panel panel6;
    private components.Panel panel7;
    private javax.swing.JScrollPane scroll;
    private javax.swing.JLabel secWelcomeMsg;
    private javax.swing.JTable theMainPtable;
    private javax.swing.JLabel username;
    // End of variables declaration//GEN-END:variables
}
