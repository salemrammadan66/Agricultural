package Admin_Ar;

import agricaltural_Ar_new.Agriculture_AR;
import agricaltural_Ar_new.Login_AR;
import agriculture.*;
import com.formdev.flatlaf.FlatClientProperties;
import java.awt.Color;
import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.themes.FlatMacDarkLaf;
import com.formdev.flatlaf.themes.FlatMacLightLaf;
import javax.swing.table.DefaultTableModel;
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
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import javaswingdev.message.MessageDialog;
import javaswingdev.message.MessageDialog1;
import javax.swing.table.TableRowSorter;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import raven.toast.Notifications;

/**
 *
 * @author zeyad
 */
public class show_AR extends javax.swing.JFrame {

    /**
     * Creates new form TheMainPage
     */
    private static HttpURLConnection connection;

    int frame_width, frame_height, position_x, position_y;
    public String password;
    private JMenuItem Accept;
    private JMenuItem Reject;
    private JMenuItem Delete;
    private boolean dataFetched = false;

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

    private final Map<Integer, Integer> meetId;

    public void addMeet(int rowNumber, int id) {
        meetId.put(rowNumber, id);
    }

    // Method to get the link for a specific row number
    public int getMeet(int rowNumber) {
        return meetId.get(rowNumber);
    }

    private final Map<Integer, Integer> managerid;

    public void addManager(int rowNumber, int id) {
        managerid.put(rowNumber, id);
    }

    // Method to get the link for a specific row number
    public int getManager(int rowNumber) {
        return managerid.get(rowNumber);
    }

    public boolean light = false;

    public boolean isLight() {
        return light;
    }

    public void setLight(boolean light) {
        this.light = light;
    }

    public show_AR() {
        initComponents();
        //flatlaf settings and maximized screen 
        new Agriculture().frame_size(this, frame_width, frame_height, position_x, position_y);
        new Agriculture().flatlaf_setting(this);
        FlatMacDarkLaf.setup();
        FlatLaf.updateUI();
        secId = new HashMap<>();
        managerid = new HashMap<>();
        meetId = new HashMap<>();
        clickOnRowSetting();
        clickOnRowSetting2();
        clickOnRowSetting3();
        eorp.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                String searchText = eorp.getText().trim();
                searchAndDisplayResults(searchText);
                DefaultTableModel model = (DefaultTableModel) meetingsTabel.getModel();
                try {
                    if (model.getRowCount() > 0 && model.getColumnCount() > 0) {
                        String x = (String) meetingsTabel.getValueAt(0, 0);
                        String date = (String) meetingsTabel.getValueAt(0, 2);
                    } else {
                        // Handle case when no data is returned
                        eorp.setShadowColor(Color.red);
                    }
                } catch (Exception ex) {
                    System.out.println(ex);
                }
            }
        });
        eorp1.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                String searchText = eorp1.getText().trim();
                searchAndDisplayResults2(searchText);
                DefaultTableModel model = (DefaultTableModel) Secretarytable.getModel();
                try {
                    if (model.getRowCount() > 0 && model.getColumnCount() > 0) {
                        String x = (String) Secretarytable.getValueAt(0, 0);
                        String date = (String) Secretarytable.getValueAt(0, 2);
                    } else {
                        // Handle case when no data is returned
                        eorp1.setShadowColor(Color.red);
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
                searchAndDisplayResults3(searchText);
                DefaultTableModel model = (DefaultTableModel) ManagersTable.getModel();
                try {
                    if (model.getRowCount() > 0 && model.getColumnCount() > 0) {
                        String x = (String) ManagersTable.getValueAt(0, 0);
                        String date = (String) ManagersTable.getValueAt(0, 2);
                    } else {
                        // Handle case when no data is returned
                        eorp2.setShadowColor(Color.red);
                    }
                } catch (Exception ex) {
                    System.out.println(ex);
                }
            }
        });
        eorp.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "ابحث بأسم المدير");
        eorp2.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "ابحث بأسم المستخدم");
        eorp1.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "ابحث بأسم المستخدم");
    }

    public void searchAndDisplayResults(String searchText) {
        DefaultTableModel model = (DefaultTableModel) meetingsTabel.getModel();
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        meetingsTabel.setRowSorter(sorter);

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
        DefaultTableModel model = (DefaultTableModel) Secretarytable.getModel();
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        Secretarytable.setRowSorter(sorter);

        RowFilter<DefaultTableModel, Object> rf = null;
        try {
            // Apply the search filter only to the first column
            rf = RowFilter.regexFilter("(?i)" + searchText, 2); // 0 represents the first column
        } catch (java.util.regex.PatternSyntaxException e) {
            return;
        }
        sorter.setRowFilter(rf);
    }

    public void searchAndDisplayResults3(String searchText) {
        DefaultTableModel model = (DefaultTableModel) ManagersTable.getModel();
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        ManagersTable.setRowSorter(sorter);

        RowFilter<DefaultTableModel, Object> rf = null;
        try {
            // Apply the search filter only to the first column
            rf = RowFilter.regexFilter("(?i)" + searchText, 2); // 0 represents the first column
        } catch (java.util.regex.PatternSyntaxException e) {
            return;
        }
        sorter.setRowFilter(rf);
    }

    class Tableinsert extends Thread {

        public void run() {
            if (Agriculture.isConnected()) {
                try {
                    URL url = new URL(Agriculture.domain + "/dashboard/getAllMeetings");

                    // Create connection
                    HttpURLConnection connection = (HttpURLConnection) url.openConnection();

                    // Set request method
                    connection.setRequestMethod("GET");

                    // Set token header
                    connection.setRequestProperty("token", Login_AR.getToken());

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

                    // Check if the response contains a "meetings" array
                    if (jsonResponse.has("meetings")) {
                        JSONArray meetingsArray = jsonResponse.getJSONArray("meetings");

                        DefaultTableModel dtm = (DefaultTableModel) meetingsTabel.getModel();
                        dtm.setNumRows(0);

                        // Iterate over the array of meetings
                        int counter = -1;
                        int counter2 = 0;
                        int counter3 = 0;
                        LocalDate today = LocalDate.now();
                        for (int i = 0; i < meetingsArray.length(); i++) {
                            JSONObject jsonObject = meetingsArray.getJSONObject(i);
                            try {
                                String attachmentName = jsonObject.optString("attachmentName", "لا يوجد ملف");
                                String stat = jsonObject.optString("statues", "لم يكتمل");
                                if (stat.equals("Not Done") || stat.equals("not done")) {
                                    stat = "لم يكتمل";
                                } else if (stat.equals("Done")) {
                                    stat = "أكتمل";
                                }

                                String statues2 = jsonObject.getString("in_or_out");
                                if (statues2.equals("Inside")) {
                                    statues2 = "في الداخل";
                                } else if (statues2.equals("Outside")) {
                                    statues2 = "في الخارج";
                                }
                                boolean isDeleted = jsonObject.optBoolean("isDeleted", false);
                                if (isDeleted == false) {
                                    counter++;
                                    Object[] rowData = {
                                        jsonObject.getString("Manager_Name"),
                                        jsonObject.getString("time"),
                                        jsonObject.getString("date"),
                                        jsonObject.getString("about"),
                                        statues2,
                                        jsonObject.getString("address"),
                                        jsonObject.getString("notes"),
                                        jsonObject.getString("person"),
                                        stat,
                                        jsonObject.getString("Secertary_Name") + " " + jsonObject.getString("Secertary_LastName"),
                                        attachmentName
                                    };
                                    dtm.addRow(rowData);
                                    addMeet(counter, jsonObject.getInt("meeting_id"));

                                    String dateString = jsonObject.getString("date");
                                    LocalDate meetingDate = LocalDate.parse(dateString);

                                    // Compare the meeting date with today's date
                                    if (meetingDate.isEqual(today)) {
                                        counter2++;
                                        todayMeet.setText(counter2 + "");
                                    }

                                    if (jsonObject.getString("statues").equals("Not Done") || jsonObject.getString("statues").equals("not done")) {
                                        counter3++;
                                        notDoneMeetings.setText(counter3 + "");
                                    }
                                }
                            } catch (JSONException e) {
                                System.out.println("Error processing meeting at index " + i + ": " + e.getMessage());
                            }
                        }

                        int meetingscount = jsonResponse.getInt("count");
                        meetingsCount.setText(meetingscount + "");

                    } else {
                        System.out.println("No 'meetings' array found in the response.");
                    }

                } catch (IOException | JSONException ex) {
                    System.out.println("Error fetching or processing data: " + ex.getMessage());
                }
            } else {
                Notifications.getInstance().show(Notifications.Type.ERROR, "لا يوجد اتصال بالأنترنت");
            }
        }
    }

    class test extends Thread {

        public void run() {
            if (Agriculture.isConnected()) {
                try {

                    URL url = new URL(Agriculture.domain + "/dashboard/getNotAcceptedSec");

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
                    in.close();
                    System.out.println("Response not accepted accounts SEC: " + response.toString()); // Debugging output

                    JSONObject jsonResponse = new JSONObject(response.toString());
                    JSONArray meetingsArray = jsonResponse.getJSONArray("secertaries");
                    DefaultTableModel dtm = (DefaultTableModel) Secretarytable.getModel();

                    // Iterate over the meetings array
                    int counter = -1;
                    dtm.setNumRows(0);
                    for (int i = 0; i < meetingsArray.length(); i++) {
                        JSONObject meetingObject = meetingsArray.getJSONObject(i);
                        try {
                            counter++;
                            Object[] rowData = {
                                meetingObject.getString("first_name"),
                                meetingObject.getString("last_name"),
                                meetingObject.getString("UserName"),
                                meetingObject.getString("E_mail"),
                                meetingObject.getString("createdAt").replace('T', ' '),
                                "غير مقبول"
                            };
                            dtm.addRow(rowData);
                            addSec(counter, meetingObject.getInt("secretary_id"));
                        } catch (JSONException e) {
                            System.out.println(e);
                        }
                    }

                    // Get values from JSON object
                    boolean success = jsonResponse.getBoolean("success");
                    int count = jsonResponse.getInt("count");

                    if (success) {
                        waitAccSec.setText(count + "");
                    }

                } catch (IOException | JSONException ex) {
                    System.out.println(ex);
                }

                try {

                    URL url = new URL(Agriculture.domain + "/dashboard/getNotAcceptedManagers");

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
                    in.close();
                    System.out.println("Response not accepted accounts MGR: " + response.toString()); // Debugging output

                    JSONObject jsonResponse = new JSONObject(response.toString());
                    JSONArray meetingsArray = jsonResponse.getJSONArray("maangers");
                    DefaultTableModel dtm = (DefaultTableModel) ManagersTable.getModel();

                    waitAccsMgr.setText(meetingsArray.length() + "");
                    // Iterate over the meetings array
                    int counter = -1;
                    dtm.setNumRows(0);
                    for (int i = 0; i < meetingsArray.length(); i++) {
                        JSONObject meetingObject = meetingsArray.getJSONObject(i);
                        try {
                            counter++;
                            Object[] rowData = {
                                meetingObject.getString("first_name"),
                                meetingObject.getString("last_name"),
                                meetingObject.getString("UserName"),
                                meetingObject.getString("E_mail"),
                                meetingObject.getString("createdAt").replace('T', ' '),
                                "غير مقبول"
                            };
                            dtm.addRow(rowData);
                            addManager(counter, meetingObject.getInt("manager_id"));
                        } catch (JSONException e) {
                            System.out.println(e);
                        }
                    }

                    // Get values from JSON object
                    boolean success = jsonResponse.getBoolean("success");
                    int count = jsonResponse.getInt("count");

                    // Print values
                    if (success) {
                        waitAccsMgr.setText(count + "");
                    }

                } catch (IOException | JSONException ex) {
                    ex.printStackTrace();
                }
                getAcceptedAccsNum();
            } else {
                Notifications.getInstance().show(Notifications.Type.ERROR, "لا يوجد إتصال بالأنترنت");
            }
        }
    }

    public void getAcceptedAccsNum() {
        try {

            URL url = new URL(Agriculture.domain + "/dashboard/getAllSecretaries");

            // Create connection
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();

            // Set request method
            connection.setRequestMethod("GET");

            // Set token header
            connection.setRequestProperty("token", Login_AR.getToken());

            // Get response code
            int responseCode = connection.getResponseCode();
//            System.out.println("Response Code: " + responseCode);

            // Read response
            BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream()));
            StringBuilder response = new StringBuilder();
            String inputLine;
            while ((inputLine = in.readLine()) != null) {
                response.append(inputLine);
            }
            connection.disconnect();
            in.close();
//            System.out.println("Response: " + response.toString()); // Debugging output

            JSONObject jsonResponse = new JSONObject(response.toString());
            JSONArray meetingsArray = jsonResponse.getJSONArray("secertaries");

            // Iterate over the meetings array
            int counter = 0;
            for (int i = 0; i < meetingsArray.length(); i++) {
                JSONObject meetingObject = meetingsArray.getJSONObject(i);
                boolean Accepted_Acc = meetingObject.getBoolean("Accepted_Acc");
                boolean isDeleted = meetingObject.getBoolean("isDeleted");
                if (Accepted_Acc == true) {
                    if (isDeleted == false) {
                        counter++;
                        ActiveAccsSec.setText(counter + "");
                    }
                }
            }
        } catch (Exception ex) {
            System.out.println(ex);
        }

        try {

            URL url = new URL(Agriculture.domain + "/dashboard/getAllManagers");

            // Create connection
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();

            // Set request method
            connection.setRequestMethod("GET");

            // Set token header
            connection.setRequestProperty("token", Login_AR.getToken());

            // Get response code
            int responseCode = connection.getResponseCode();
//            System.out.println("Response Code: " + responseCode);

            // Read response
            BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream()));
            StringBuilder response = new StringBuilder();
            String inputLine;
            while ((inputLine = in.readLine()) != null) {
                response.append(inputLine);
            }
            connection.disconnect();
            in.close();
//            System.out.println("Response: " + response.toString()); // Debugging output

            JSONObject jsonResponse = new JSONObject(response.toString());
            JSONArray meetingsArray = jsonResponse.getJSONArray("managers");

            // Iterate over the meetings array
            int counter = 0;
            for (int i = 0; i < meetingsArray.length(); i++) {
                JSONObject meetingObject = meetingsArray.getJSONObject(i);
                boolean Accepted_Acc = meetingObject.optBoolean("Accepted_Acc", false);
                boolean isDeleted = meetingObject.getBoolean("isDeleted");
                if (Accepted_Acc == true) {
                    if (isDeleted == false) {
                        counter++;
                        ActiveAccsMgr.setText(counter + "");
                    }
                }
            }
        } catch (Exception ex) {
            System.out.println(ex);
        }
    }

    public void clickOnRowSetting() {
        JPopupMenu popupMenu = new JPopupMenu(); // Create a JPopupMenu instance

        Accept = new JMenuItem("قبول");
        Reject = new JMenuItem("رفض");

        // Add ActionListener for the "Delete" option
        Accept.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (Agriculture.isConnected()) {
                    int selectedRow = Secretarytable.getSelectedRow();
                    try {

                        if (selectedRow >= 0) {

                            // API endpoint URL for delete operation
                            URL url = new URL(Agriculture.domain + "/dashboard/acceptAcc/" + getSec(selectedRow));

                            // Open a connection to the URL
                            HttpURLConnection connection = (HttpURLConnection) url.openConnection();

                            // Set request method to POST
                            connection.setRequestMethod("POST");

                            // Set token header
                            connection.setRequestProperty("token", Login_AR.getToken());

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

                            // Print the response
                            System.out.println("Response: " + response.toString());
                            JSONObject jsonObject = new JSONObject(response.toString());

                            boolean success = jsonObject.getBoolean("success");
                            String message = jsonObject.getString("message");

                            // Show notification based on response
                            if (success) {
                                Notifications.getInstance().show(Notifications.Type.SUCCESS, message);
                                new test().start();
                                int waitSec = Integer.parseInt(waitAccSec.getText());
                                waitAccSec.setText(waitSec - 1 + "");
                                int actSec = Integer.parseInt(ActiveAccsSec.getText());
                                ActiveAccsSec.setText(actSec + 1 + "");
                            } else {
                                Notifications.getInstance().show(Notifications.Type.ERROR, message);
                            }
                        } else {
                            Notifications.getInstance().show(Notifications.Type.ERROR, "لم يتم اختيار صف");
                        }
                    } catch (Exception ex) {
                        System.out.println(ex);
                    }
                } else {
                    Notifications.getInstance().show(Notifications.Type.ERROR, "لا يوجد إتصال بالأنترنت");
                }
            }
        });
        Reject.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Get the selected row index
                if (Agriculture.isConnected()) {
                    int selectedRow = Secretarytable.getSelectedRow();
                    try {

                        if (selectedRow >= 0) {

                            // API endpoint URL for delete operation
                            URL url = new URL(Agriculture.domain + "/dashboard/rejectAcc/" + getSec(selectedRow));

                            // Open a connection to the URL
                            HttpURLConnection connection = (HttpURLConnection) url.openConnection();

                            // Set request method to POST
                            connection.setRequestMethod("POST");

                            // Set token header
                            connection.setRequestProperty("token", Login_AR.getToken());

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

                            // Print the response
                            System.out.println("Response: " + response.toString());
                            JSONObject jsonObject = new JSONObject(response.toString());

                            boolean success = jsonObject.getBoolean("success");
                            String message = jsonObject.getString("message");

                            // Show notification based on response
                            if (success) {
                                Notifications.getInstance().show(Notifications.Type.SUCCESS, "تم رفض هذا الحساب");
                                new Tableinsert().start();
                                int waitSec = Integer.parseInt(waitAccSec.getText());
                                waitAccSec.setText(waitSec - 1 + "");
                            } else {
                                Notifications.getInstance().show(Notifications.Type.ERROR, message);
                            }
                        } else {
                            Notifications.getInstance().show(Notifications.Type.ERROR, "لم يتم اختيار صف");
                        }
                    } catch (Exception ex) {
                        System.out.println(ex);
                    }
                } else {
                    Notifications.getInstance().show(Notifications.Type.ERROR, "لا يوجد إتصال بالأنترنت");
                }
            }
        });

        // Add menu items to the popup menu
        popupMenu.add(Accept);
        popupMenu.add(Reject);

        // Attach the popup menu to the JTable
        Secretarytable.setComponentPopupMenu(popupMenu);

        // Add MouseListener to the table for right-click detection
        Secretarytable.addMouseListener(new MouseAdapter() {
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

        Delete = new JMenuItem("حذف");

        // Add ActionListener for the "Delete" option
        Delete.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (Agriculture.isConnected()) {
                    int selectedRow = meetingsTabel.getSelectedRow();
                    try {

                        if (selectedRow >= 0) {

                            // API endpoint URL for delete operation
                            URL url = new URL(Agriculture.domain + "/dashboard/deleteMeeting/" + getMeet(selectedRow));

                            // Open a connection to the URL
                            HttpURLConnection connection = (HttpURLConnection) url.openConnection();

                            // Set request method to POST
                            connection.setRequestMethod("DELETE");

                            // Set token header
                            connection.setRequestProperty("token", Login_AR.getToken());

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

                            // Print the response
                            System.out.println("Response: " + response.toString());
                            JSONObject jsonObject = new JSONObject(response.toString());

                            boolean success = jsonObject.getBoolean("success");
                            String message = jsonObject.getString("message");

                            // Show notification based on response
                            if (success) {
                                Notifications.getInstance().show(Notifications.Type.SUCCESS, "تم حذف هذا الأجنماع");
                                new Tableinsert().start();
                                int meetcount = Integer.parseInt(meetingsCount.getText());
                                meetingsCount.setText(meetcount - 1 + "");
                                String stat = (String) meetingsTabel.getValueAt(selectedRow, 8);
                                if (stat.equals("لم يكتمل")) {
                                    int notDoneMeet = Integer.parseInt(notDoneMeetings.getText());
                                    notDoneMeetings.setText(notDoneMeet - 1 + "");
                                }
                                String strdate = (String) meetingsTabel.getValueAt(selectedRow, 2);

                                // Define the date format
                                SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");

                                // Parse the string to obtain a Date object
                                Date date = dateFormat.parse(strdate);

                                // Convert Date to LocalDate
                                LocalDate localDate = date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();

                                // Get today's date
                                LocalDate today = LocalDate.now();

                                // Check if the localDate is equal to today
                                if (localDate.isEqual(today)) {
                                    int todaymeets = Integer.parseInt(todayMeet.getText());
                                    todayMeet.setText(todaymeets - 1 + "");
                                }
                            } else {
                                Notifications.getInstance().show(Notifications.Type.ERROR, message);
                            }
                        } else {
                            Notifications.getInstance().show(Notifications.Type.ERROR, "لم يتم إختيار صفر");
                        }
                    } catch (IOException | JSONException ex) {
                        System.out.println(ex);
                    } catch (ParseException ex) {
                        Logger.getLogger(show_AR.class.getName()).log(Level.SEVERE, null, ex);
                    }
                } else {
                    Notifications.getInstance().show(Notifications.Type.ERROR, "لا يوجد إتصال بالأنترنت");
                }
            }
        }
        );

        // Add menu items to the popup menu
        popupMenu.add(Delete);

        // Attach the popup menu to the JTable
        meetingsTabel.setComponentPopupMenu(popupMenu);

        // Add MouseListener to the table for right-click detection
        meetingsTabel.addMouseListener(
                new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e
            ) {
                if (SwingUtilities.isRightMouseButton(e)) {
                    popupMenu.show(e.getComponent(), e.getX(), e.getY());
                }
            }
        }
        );
    }

    public void clickOnRowSetting3() {
        JPopupMenu popupMenu = new JPopupMenu(); // Create a JPopupMenu instance

        Accept = new JMenuItem("قبول");
        Reject = new JMenuItem("رفض");

        // Add ActionListener for the "Delete" option
        Accept.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (Agriculture.isConnected()) {
                    int selectedRow = ManagersTable.getSelectedRow();
                    try {

                        if (selectedRow >= 0) {

                            // API endpoint URL for delete operation
                            URL url = new URL(Agriculture.domain + "/dashboard/acceptManagerAcc/" + getManager(selectedRow));

                            // Open a connection to the URL
                            HttpURLConnection connection = (HttpURLConnection) url.openConnection();

                            // Set request method to POST
                            connection.setRequestMethod("POST");

                            // Set token header
                            connection.setRequestProperty("token", Login_AR.getToken());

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

                            // Print the response
                            JSONObject jsonObject = new JSONObject(response.toString());

                            System.out.println("Response: " + jsonObject.toString());
                            boolean success = jsonObject.getBoolean("success");
                            String message = jsonObject.getString("message");

                            // Show notification based on response
                            System.out.println(success);
                            if (success) {
                                Notifications.getInstance().show(Notifications.Type.SUCCESS, "تم ثبول هذا الحساب");
                                new test().start();
                                int waitMgr = Integer.parseInt(waitAccsMgr.getText());
                                waitAccsMgr.setText(waitMgr - 1 + "");
                                int actMgr = Integer.parseInt(ActiveAccsMgr.getText());
                                ActiveAccsMgr.setText(actMgr + 1 + "");
                            } else {
                                Notifications.getInstance().show(Notifications.Type.ERROR, message);
                            }
                        } else {
                            Notifications.getInstance().show(Notifications.Type.ERROR, "لم يتم إختيار صفر");
                        }
                    } catch (IOException | JSONException ex) {
                        System.out.println(ex);
                    }
                } else {
                    Notifications.getInstance().show(Notifications.Type.ERROR, "لا يوجد إتصال بالأنترنت");
                }
            }
        });
        Reject.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Get the selected row index
                if (Agriculture.isConnected()) {
                    int selectedRow = ManagersTable.getSelectedRow();
                    try {

                        if (selectedRow >= 0) {

                            // API endpoint URL for delete operation
                            URL url = new URL(Agriculture.domain + "/dashboard/rejectManagerAcc/" + getManager(selectedRow));

                            // Open a connection to the URL
                            HttpURLConnection connection = (HttpURLConnection) url.openConnection();

                            // Set request method to POST
                            connection.setRequestMethod("POST");

                            // Set token header
                            connection.setRequestProperty("token", Login_AR.getToken());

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
                            System.out.println("Response: " + response.toString());
                            // Close connection
                            connection.disconnect();

                            // Print the response
//                            System.out.println("Response: " + response.toString());
                            JSONObject jsonObject = new JSONObject(response.toString());

                            boolean success = jsonObject.getBoolean("success");
                            String message = jsonObject.getString("message");

                            // Show notification based on response
                            if (success) {
                                Notifications.getInstance().show(Notifications.Type.SUCCESS, "تم رفض هذا الحساب");
                                new test().start();
                                int waitMgr = Integer.parseInt(waitAccsMgr.getText());
                                waitAccsMgr.setText(waitMgr - 1 + "");
                            } else {
                                Notifications.getInstance().show(Notifications.Type.ERROR, message);
                            }
                        } else {
                            Notifications.getInstance().show(Notifications.Type.ERROR, "لم يتم إختيار صفر");
                        }
                    } catch (IOException | JSONException ex) {
                        System.out.println(ex);
                    }
                } else {
                    Notifications.getInstance().show(Notifications.Type.ERROR, "لا يوجد إتصال بالأنترنت");
                }
            }
        });

        // Add menu items to the popup menu
        popupMenu.add(Accept);
        popupMenu.add(Reject);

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

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        ll = new javax.swing.JLabel();
        mainpage = new javax.swing.JLabel();
        jSeparator1 = new javax.swing.JSeparator();
        LoginHistory = new javax.swing.JLabel();
        jSeparator4 = new javax.swing.JSeparator();
        logout = new javax.swing.JLabel();
        RecoveryPage = new javax.swing.JLabel();
        jSeparator5 = new javax.swing.JSeparator();
        jSeparator2 = new javax.swing.JSeparator();
        AcceptSecForMgr = new javax.swing.JLabel();
        jTabbedPane1 = new javax.swing.JTabbedPane();
        jPanel4 = new javax.swing.JPanel();
        AddPage3 = new javax.swing.JLabel();
        scroll = new javax.swing.JScrollPane();
        meetingsTabel = new javax.swing.JTable();
        jPanel5 = new javax.swing.JPanel();
        panel9 = new components.Panel();
        username1 = new javax.swing.JLabel();
        notDoneMeetings = new javax.swing.JLabel();
        panel10 = new components.Panel();
        jLabel22 = new javax.swing.JLabel();
        meetingsCount = new javax.swing.JLabel();
        panel11 = new components.Panel();
        jLabel23 = new javax.swing.JLabel();
        todayMeet = new javax.swing.JLabel();
        eorp = new textfield.TextField();
        jPanel3 = new javax.swing.JPanel();
        scroll1 = new javax.swing.JScrollPane();
        Secretarytable = new javax.swing.JTable();
        jPanel6 = new javax.swing.JPanel();
        panel12 = new components.Panel();
        username2 = new javax.swing.JLabel();
        ActiveAccsSec = new javax.swing.JLabel();
        panel13 = new components.Panel();
        jLabel24 = new javax.swing.JLabel();
        waitAccSec = new javax.swing.JLabel();
        AddPage4 = new javax.swing.JLabel();
        eorp1 = new textfield.TextField();
        jPanel7 = new javax.swing.JPanel();
        scroll2 = new javax.swing.JScrollPane();
        ManagersTable = new javax.swing.JTable();
        jPanel8 = new javax.swing.JPanel();
        panel14 = new components.Panel();
        username3 = new javax.swing.JLabel();
        ActiveAccsMgr = new javax.swing.JLabel();
        panel15 = new components.Panel();
        jLabel25 = new javax.swing.JLabel();
        waitAccsMgr = new javax.swing.JLabel();
        AddPage5 = new javax.swing.JLabel();
        eorp2 = new textfield.TextField();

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
        mainpage.setText("الصفحة الرئيسة");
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

        LoginHistory.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        LoginHistory.setForeground(new java.awt.Color(50, 213, 131));
        LoginHistory.setText("سجل تسجيل الدخول");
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

        RecoveryPage.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        RecoveryPage.setForeground(new java.awt.Color(50, 213, 131));
        RecoveryPage.setText("إستعادة المحذوفين");
        RecoveryPage.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                RecoveryPageMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                RecoveryPageMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                RecoveryPageMouseExited(evt);
            }
        });

        jSeparator5.setBackground(new java.awt.Color(50, 213, 131));
        jSeparator5.setForeground(new java.awt.Color(50, 213, 131));

        jSeparator2.setBackground(new java.awt.Color(50, 213, 131));
        jSeparator2.setForeground(new java.awt.Color(50, 213, 131));

        AcceptSecForMgr.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        AcceptSecForMgr.setForeground(new java.awt.Color(50, 213, 131));
        AcceptSecForMgr.setText("طلبات السكرتارية");
        AcceptSecForMgr.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                AcceptSecForMgrMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                AcceptSecForMgrMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                AcceptSecForMgrMouseExited(evt);
            }
        });

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(29, 29, 29)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(mainpage, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, 122, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(20, 20, 20)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(AcceptSecForMgr, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(LoginHistory)
                                    .addComponent(ll)
                                    .addComponent(jSeparator4, javax.swing.GroupLayout.PREFERRED_SIZE, 141, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(logout)
                                    .addComponent(jSeparator5, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(RecoveryPage)
                                    .addComponent(jSeparator2, javax.swing.GroupLayout.PREFERRED_SIZE, 135, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(0, 0, Short.MAX_VALUE)))))
                .addGap(22, 24, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(ll)
                .addGap(56, 56, 56)
                .addComponent(mainpage)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, 11, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(LoginHistory)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator4, javax.swing.GroupLayout.PREFERRED_SIZE, 11, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(RecoveryPage)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator5, javax.swing.GroupLayout.PREFERRED_SIZE, 11, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(AcceptSecForMgr)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jSeparator2, javax.swing.GroupLayout.PREFERRED_SIZE, 11, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(logout)
                .addGap(30, 30, 30))
        );

        jPanel4.setBackground(new java.awt.Color(39, 42, 55));

        AddPage3.setFont(new java.awt.Font("Segoe UI", 1, 36)); // NOI18N
        AddPage3.setForeground(new java.awt.Color(244, 253, 255));
        AddPage3.setText("المواعيد");
        AddPage3.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(50, 213, 131)));
        AddPage3.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                AddPage3MouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                AddPage3MouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                AddPage3MouseExited(evt);
            }
        });

        meetingsTabel.setBackground(new java.awt.Color(39, 42, 55));
        meetingsTabel.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "المدير", "الوقت", "التاريخ", "الموضوع", "داخل او خارج", "العنوان", "ملحوظات", "الشخص او الهيئه", "الحالة", "مضاف بواسطة", "ملف"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        meetingsTabel.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                meetingsTabelMouseClicked(evt);
            }
        });
        scroll.setViewportView(meetingsTabel);

        jPanel5.setBackground(new java.awt.Color(39, 42, 55));
        jPanel5.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(50, 213, 131)));

        panel9.setBackground(new java.awt.Color(50, 213, 131));

        username1.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        username1.setForeground(new java.awt.Color(222, 253, 249));
        username1.setText("المواعيد الغير منتهية");

        notDoneMeetings.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        notDoneMeetings.setForeground(new java.awt.Color(0, 0, 102));
        notDoneMeetings.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Image/schedule.png"))); // NOI18N
        notDoneMeetings.setText("0");

        javax.swing.GroupLayout panel9Layout = new javax.swing.GroupLayout(panel9);
        panel9.setLayout(panel9Layout);
        panel9Layout.setHorizontalGroup(
            panel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel9Layout.createSequentialGroup()
                .addGroup(panel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panel9Layout.createSequentialGroup()
                        .addGap(141, 141, 141)
                        .addComponent(notDoneMeetings, javax.swing.GroupLayout.PREFERRED_SIZE, 97, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(panel9Layout.createSequentialGroup()
                        .addGap(74, 74, 74)
                        .addComponent(username1)))
                .addContainerGap(77, Short.MAX_VALUE))
        );
        panel9Layout.setVerticalGroup(
            panel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel9Layout.createSequentialGroup()
                .addGap(33, 33, 33)
                .addComponent(username1)
                .addGap(18, 18, 18)
                .addComponent(notDoneMeetings)
                .addContainerGap(77, Short.MAX_VALUE))
        );

        panel10.setBackground(new java.awt.Color(244, 253, 255));

        jLabel22.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel22.setForeground(new java.awt.Color(50, 213, 131));
        jLabel22.setText("عدد المواعيد");

        meetingsCount.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        meetingsCount.setForeground(new java.awt.Color(0, 0, 102));
        meetingsCount.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Image/schedule.png"))); // NOI18N
        meetingsCount.setText("0");

        javax.swing.GroupLayout panel10Layout = new javax.swing.GroupLayout(panel10);
        panel10.setLayout(panel10Layout);
        panel10Layout.setHorizontalGroup(
            panel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panel10Layout.createSequentialGroup()
                .addContainerGap(104, Short.MAX_VALUE)
                .addGroup(panel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel22)
                    .addGroup(panel10Layout.createSequentialGroup()
                        .addGap(22, 22, 22)
                        .addComponent(meetingsCount, javax.swing.GroupLayout.PREFERRED_SIZE, 97, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(89, 89, 89))
        );
        panel10Layout.setVerticalGroup(
            panel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel10Layout.createSequentialGroup()
                .addGap(22, 22, 22)
                .addComponent(jLabel22)
                .addGap(26, 26, 26)
                .addComponent(meetingsCount)
                .addContainerGap(80, Short.MAX_VALUE))
        );

        panel11.setBackground(new java.awt.Color(244, 253, 255));

        jLabel23.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel23.setForeground(new java.awt.Color(50, 213, 131));
        jLabel23.setText("مواعيد اليوم");

        todayMeet.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        todayMeet.setForeground(new java.awt.Color(0, 0, 102));
        todayMeet.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Image/schedule.png"))); // NOI18N
        todayMeet.setText("0");

        javax.swing.GroupLayout panel11Layout = new javax.swing.GroupLayout(panel11);
        panel11.setLayout(panel11Layout);
        panel11Layout.setHorizontalGroup(
            panel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel11Layout.createSequentialGroup()
                .addGap(104, 104, 104)
                .addComponent(jLabel23)
                .addContainerGap(99, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panel11Layout.createSequentialGroup()
                .addContainerGap(113, Short.MAX_VALUE)
                .addComponent(todayMeet, javax.swing.GroupLayout.PREFERRED_SIZE, 97, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(86, 86, 86))
        );
        panel11Layout.setVerticalGroup(
            panel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel11Layout.createSequentialGroup()
                .addGap(19, 19, 19)
                .addComponent(jLabel23)
                .addGap(18, 18, 18)
                .addComponent(todayMeet)
                .addContainerGap(93, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
            .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(jPanel5Layout.createSequentialGroup()
                    .addGap(66, 66, 66)
                    .addComponent(panel10, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 106, Short.MAX_VALUE)
                    .addComponent(panel9, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 106, Short.MAX_VALUE)
                    .addComponent(panel11, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(67, 67, 67)))
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 293, Short.MAX_VALUE)
            .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(jPanel5Layout.createSequentialGroup()
                    .addGap(57, 57, 57)
                    .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addComponent(panel10, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(panel9, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(panel11, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addContainerGap(49, Short.MAX_VALUE)))
        );

        eorp.setBackground(new java.awt.Color(50, 54, 68));
        eorp.setForeground(new java.awt.Color(126, 126, 190));

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel4Layout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(AddPage3)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(scroll, javax.swing.GroupLayout.DEFAULT_SIZE, 1437, Short.MAX_VALUE)
                    .addComponent(jPanel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel4Layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(eorp, javax.swing.GroupLayout.PREFERRED_SIZE, 719, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(AddPage3, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(eorp, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(33, 33, 33)
                .addComponent(scroll, javax.swing.GroupLayout.DEFAULT_SIZE, 363, Short.MAX_VALUE))
        );

        jTabbedPane1.addTab("المواعيد", jPanel4);

        jPanel3.setBackground(new java.awt.Color(39, 42, 55));

        Secretarytable.setBackground(new java.awt.Color(39, 42, 55));
        Secretarytable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "الاسم الاول", "الاسم الاخير", "اسم المستخدم", "البريد الالكتروني", "تاريخ الانشاء", "الحالة"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        Secretarytable.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                SecretarytableMouseClicked(evt);
            }
        });
        scroll1.setViewportView(Secretarytable);

        jPanel6.setBackground(new java.awt.Color(39, 42, 55));
        jPanel6.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(50, 213, 131)));

        panel12.setBackground(new java.awt.Color(50, 213, 131));

        username2.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        username2.setForeground(new java.awt.Color(222, 253, 249));
        username2.setText("الحسابات المفعلة");

        ActiveAccsSec.setFont(new java.awt.Font("Segoe UI", 1, 26)); // NOI18N
        ActiveAccsSec.setForeground(new java.awt.Color(0, 0, 102));
        ActiveAccsSec.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Image/office.png"))); // NOI18N
        ActiveAccsSec.setText("0");

        javax.swing.GroupLayout panel12Layout = new javax.swing.GroupLayout(panel12);
        panel12.setLayout(panel12Layout);
        panel12Layout.setHorizontalGroup(
            panel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panel12Layout.createSequentialGroup()
                .addContainerGap(97, Short.MAX_VALUE)
                .addComponent(username2)
                .addGap(83, 83, 83))
            .addGroup(panel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(panel12Layout.createSequentialGroup()
                    .addGap(135, 135, 135)
                    .addComponent(ActiveAccsSec)
                    .addContainerGap(136, Short.MAX_VALUE)))
        );
        panel12Layout.setVerticalGroup(
            panel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel12Layout.createSequentialGroup()
                .addGap(23, 23, 23)
                .addComponent(username2)
                .addContainerGap(135, Short.MAX_VALUE))
            .addGroup(panel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(panel12Layout.createSequentialGroup()
                    .addGap(78, 78, 78)
                    .addComponent(ActiveAccsSec, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addContainerGap(79, Short.MAX_VALUE)))
        );

        panel13.setBackground(new java.awt.Color(244, 253, 255));

        jLabel24.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel24.setForeground(new java.awt.Color(50, 213, 131));
        jLabel24.setText("الحسابات المعلقة");

        waitAccSec.setFont(new java.awt.Font("Segoe UI", 1, 26)); // NOI18N
        waitAccSec.setForeground(new java.awt.Color(0, 0, 102));
        waitAccSec.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Image/office.png"))); // NOI18N
        waitAccSec.setText("0");

        javax.swing.GroupLayout panel13Layout = new javax.swing.GroupLayout(panel13);
        panel13.setLayout(panel13Layout);
        panel13Layout.setHorizontalGroup(
            panel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel13Layout.createSequentialGroup()
                .addGap(83, 83, 83)
                .addComponent(jLabel24, javax.swing.GroupLayout.PREFERRED_SIZE, 159, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(70, Short.MAX_VALUE))
            .addGroup(panel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(panel13Layout.createSequentialGroup()
                    .addGap(130, 130, 130)
                    .addComponent(waitAccSec)
                    .addContainerGap(131, Short.MAX_VALUE)))
        );
        panel13Layout.setVerticalGroup(
            panel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel13Layout.createSequentialGroup()
                .addGap(23, 23, 23)
                .addComponent(jLabel24)
                .addContainerGap(137, Short.MAX_VALUE))
            .addGroup(panel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(panel13Layout.createSequentialGroup()
                    .addGap(78, 78, 78)
                    .addComponent(waitAccSec, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addContainerGap(79, Short.MAX_VALUE)))
        );

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel6Layout.createSequentialGroup()
                .addContainerGap(283, Short.MAX_VALUE)
                .addComponent(panel13, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(107, 107, 107)
                .addComponent(panel12, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(225, 225, 225))
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addGap(51, 51, 51)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(panel13, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(panel12, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(57, Short.MAX_VALUE))
        );

        AddPage4.setFont(new java.awt.Font("Segoe UI", 1, 32)); // NOI18N
        AddPage4.setForeground(new java.awt.Color(244, 253, 255));
        AddPage4.setText("الحسابات المعلقة للسكرتارية");
        AddPage4.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(50, 213, 131)));
        AddPage4.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                AddPage4MouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                AddPage4MouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                AddPage4MouseExited(evt);
            }
        });

        eorp1.setBackground(new java.awt.Color(50, 54, 68));
        eorp1.setForeground(new java.awt.Color(126, 126, 190));

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(scroll1, javax.swing.GroupLayout.DEFAULT_SIZE, 1437, Short.MAX_VALUE)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addGap(246, 246, 246)
                                .addComponent(eorp1, javax.swing.GroupLayout.PREFERRED_SIZE, 719, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(AddPage4))
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(AddPage4, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(eorp1, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(33, 33, 33)
                .addComponent(scroll1, javax.swing.GroupLayout.DEFAULT_SIZE, 357, Short.MAX_VALUE))
        );

        jTabbedPane1.addTab("الحسابات المعلقة للسكرتارية", jPanel3);

        jPanel7.setBackground(new java.awt.Color(39, 42, 55));

        ManagersTable.setBackground(new java.awt.Color(39, 42, 55));
        ManagersTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "الاسم الاول", "الاسم الاخير", "اسم المستخدم", "البريد الالكتروني", "تاريخ الانشاء", "الحالة"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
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
        scroll2.setViewportView(ManagersTable);

        jPanel8.setBackground(new java.awt.Color(39, 42, 55));
        jPanel8.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(50, 213, 131)));

        panel14.setBackground(new java.awt.Color(50, 213, 131));

        username3.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        username3.setForeground(new java.awt.Color(222, 253, 249));
        username3.setText("الحسابات المفعلة");

        ActiveAccsMgr.setFont(new java.awt.Font("Segoe UI", 1, 26)); // NOI18N
        ActiveAccsMgr.setForeground(new java.awt.Color(0, 0, 102));
        ActiveAccsMgr.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Image/office.png"))); // NOI18N
        ActiveAccsMgr.setText("0");

        javax.swing.GroupLayout panel14Layout = new javax.swing.GroupLayout(panel14);
        panel14.setLayout(panel14Layout);
        panel14Layout.setHorizontalGroup(
            panel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panel14Layout.createSequentialGroup()
                .addContainerGap(97, Short.MAX_VALUE)
                .addComponent(username3)
                .addGap(83, 83, 83))
            .addGroup(panel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(panel14Layout.createSequentialGroup()
                    .addGap(135, 135, 135)
                    .addComponent(ActiveAccsMgr)
                    .addContainerGap(136, Short.MAX_VALUE)))
        );
        panel14Layout.setVerticalGroup(
            panel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel14Layout.createSequentialGroup()
                .addGap(23, 23, 23)
                .addComponent(username3)
                .addContainerGap(135, Short.MAX_VALUE))
            .addGroup(panel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(panel14Layout.createSequentialGroup()
                    .addGap(78, 78, 78)
                    .addComponent(ActiveAccsMgr, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addContainerGap(79, Short.MAX_VALUE)))
        );

        panel15.setBackground(new java.awt.Color(244, 253, 255));

        jLabel25.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel25.setForeground(new java.awt.Color(50, 213, 131));
        jLabel25.setText("الحسابات المعلقة");

        waitAccsMgr.setFont(new java.awt.Font("Segoe UI", 1, 26)); // NOI18N
        waitAccsMgr.setForeground(new java.awt.Color(0, 0, 102));
        waitAccsMgr.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Image/office.png"))); // NOI18N
        waitAccsMgr.setText("0");

        javax.swing.GroupLayout panel15Layout = new javax.swing.GroupLayout(panel15);
        panel15.setLayout(panel15Layout);
        panel15Layout.setHorizontalGroup(
            panel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel15Layout.createSequentialGroup()
                .addGap(83, 83, 83)
                .addComponent(jLabel25, javax.swing.GroupLayout.PREFERRED_SIZE, 159, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(70, Short.MAX_VALUE))
            .addGroup(panel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(panel15Layout.createSequentialGroup()
                    .addGap(130, 130, 130)
                    .addComponent(waitAccsMgr)
                    .addContainerGap(131, Short.MAX_VALUE)))
        );
        panel15Layout.setVerticalGroup(
            panel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel15Layout.createSequentialGroup()
                .addGap(23, 23, 23)
                .addComponent(jLabel25)
                .addContainerGap(137, Short.MAX_VALUE))
            .addGroup(panel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(panel15Layout.createSequentialGroup()
                    .addGap(78, 78, 78)
                    .addComponent(waitAccsMgr, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addContainerGap(79, Short.MAX_VALUE)))
        );

        javax.swing.GroupLayout jPanel8Layout = new javax.swing.GroupLayout(jPanel8);
        jPanel8.setLayout(jPanel8Layout);
        jPanel8Layout.setHorizontalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel8Layout.createSequentialGroup()
                .addContainerGap(283, Short.MAX_VALUE)
                .addComponent(panel15, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(107, 107, 107)
                .addComponent(panel14, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(225, 225, 225))
        );
        jPanel8Layout.setVerticalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel8Layout.createSequentialGroup()
                .addGap(51, 51, 51)
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(panel15, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(panel14, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(57, Short.MAX_VALUE))
        );

        AddPage5.setFont(new java.awt.Font("Segoe UI", 1, 32)); // NOI18N
        AddPage5.setForeground(new java.awt.Color(244, 253, 255));
        AddPage5.setText("الحسابات المعلقة للمديرين");
        AddPage5.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(50, 213, 131)));
        AddPage5.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                AddPage5MouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                AddPage5MouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                AddPage5MouseExited(evt);
            }
        });

        eorp2.setBackground(new java.awt.Color(50, 54, 68));
        eorp2.setForeground(new java.awt.Color(126, 126, 190));

        javax.swing.GroupLayout jPanel7Layout = new javax.swing.GroupLayout(jPanel7);
        jPanel7.setLayout(jPanel7Layout);
        jPanel7Layout.setHorizontalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(scroll2, javax.swing.GroupLayout.DEFAULT_SIZE, 1437, Short.MAX_VALUE)
                    .addGroup(jPanel7Layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jPanel8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(jPanel7Layout.createSequentialGroup()
                                .addGap(246, 246, 246)
                                .addComponent(eorp2, javax.swing.GroupLayout.PREFERRED_SIZE, 719, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(AddPage5))
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        jPanel7Layout.setVerticalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(AddPage5, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(eorp2, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jPanel8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(33, 33, 33)
                .addComponent(scroll2, javax.swing.GroupLayout.DEFAULT_SIZE, 357, Short.MAX_VALUE))
        );

        jTabbedPane1.addTab("الحسابات المعلقة للمديرين", jPanel7);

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
            .addComponent(jTabbedPane1)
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

    private void formWindowOpened(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_formWindowOpened
        if (isLight()) {
            FlatMacLightLaf.setup();
            FlatLaf.updateUI();
            jPanel1.setBackground(Color.decode("#DEFDF9"));
            jPanel4.setBackground(Color.decode("#DEFDF9"));
            jPanel5.setBackground(Color.decode("#DEFDF9"));
            jPanel3.setBackground(Color.decode("#DEFDF9"));
            jPanel7.setBackground(Color.decode("#DEFDF9"));
            jPanel6.setBackground(Color.decode("#DEFDF9"));
            jPanel8.setBackground(Color.decode("#DEFDF9"));
            jPanel2.setBackground(Color.decode("#28aa68"));
            eorp.setBackground(Color.WHITE);
            eorp2.setBackground(Color.WHITE);
            eorp1.setBackground(Color.WHITE);
            mainpage.setForeground(Color.decode("#DEFDF9"));
            LoginHistory.setForeground(Color.decode("#DEFDF9"));
            RecoveryPage.setForeground(Color.decode("#DEFDF9"));
            AcceptSecForMgr.setForeground(Color.decode("#DEFDF9"));
            jSeparator1.setForeground(Color.decode("#DEFDF9"));
            jSeparator4.setForeground(Color.decode("#DEFDF9"));
            jSeparator5.setForeground(Color.decode("#DEFDF9"));
            AddPage3.setForeground(Color.BLACK);
            AddPage3.setForeground(Color.BLACK);
            AddPage4.setForeground(Color.BLACK);
            AddPage5.setForeground(Color.BLACK);
            meetingsTabel.setBackground(jPanel1.getBackground());
            Secretarytable.setBackground(jPanel1.getBackground());
            ManagersTable.setBackground(jPanel1.getBackground());
            setLight(true);
        }

        new Tableinsert().start();

        new test().start();

    }//GEN-LAST:event_formWindowOpened

    private void mainpageMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_mainpageMouseClicked
        dispose();
        if (isLight()) {
            TheMainPage_AD_AR m = new TheMainPage_AD_AR();
            m.setLight(true);
            m.setVisible(true);
        } else {
            TheMainPage_AD_AR m = new TheMainPage_AD_AR();
            m.setLight(false);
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

    private void LoginHistoryMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_LoginHistoryMouseClicked
        dispose();
        if (isLight()) {
            LoginHistory_AR m = new LoginHistory_AR();
            m.setLight(true);
            m.setVisible(true);
        } else {
            LoginHistory_AR m = new LoginHistory_AR();
            m.setLight(false);
            m.setVisible(true);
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

    private void AddPage3MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_AddPage3MouseClicked
        // TODO add your handling code here:
    }//GEN-LAST:event_AddPage3MouseClicked

    private void AddPage3MouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_AddPage3MouseEntered
        // TODO add your handling code here:
    }//GEN-LAST:event_AddPage3MouseEntered

    private void AddPage3MouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_AddPage3MouseExited
        // TODO add your handling code here:
    }//GEN-LAST:event_AddPage3MouseExited

    private void meetingsTabelMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_meetingsTabelMouseClicked
        // TODO add your handling code here:
    }//GEN-LAST:event_meetingsTabelMouseClicked

    private void SecretarytableMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_SecretarytableMouseClicked
        // TODO add your handling code here:
    }//GEN-LAST:event_SecretarytableMouseClicked

    private void AddPage4MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_AddPage4MouseClicked
        // TODO add your handling code here:
    }//GEN-LAST:event_AddPage4MouseClicked

    private void AddPage4MouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_AddPage4MouseEntered
        // TODO add your handling code here:
    }//GEN-LAST:event_AddPage4MouseEntered

    private void AddPage4MouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_AddPage4MouseExited
        // TODO add your handling code here:
    }//GEN-LAST:event_AddPage4MouseExited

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
                Login_AR l = new Login_AR();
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

    private void formWindowClosing(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_formWindowClosing
        save_language();
        if (isLight()) {
            saveMode("Light");
        } else {
            saveMode("Dark");
        }
    }//GEN-LAST:event_formWindowClosing

    private void RecoveryPageMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_RecoveryPageMouseClicked
        dispose();
        if (isLight()) {
            RecoverPage_AR m = new RecoverPage_AR();
            m.setLight(true);
            m.setVisible(true);
        } else {
            RecoverPage_AR m = new RecoverPage_AR();
            m.setLight(false);
            m.setVisible(true);
        }
    }//GEN-LAST:event_RecoveryPageMouseClicked

    private void RecoveryPageMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_RecoveryPageMouseEntered
        if (!isLight()) {
            if (RecoveryPage.getForeground().equals(Color.decode("#32D583"))) {
                RecoveryPage.setForeground(Color.decode("#29AA68"));
            } else {
                RecoveryPage.setForeground(Color.decode("#DEFDF9"));
            }
        } else {
            if (RecoveryPage.getForeground().equals(Color.WHITE)) {
                RecoveryPage.setForeground(Color.decode("#DEFDF9"));
            } else {
                RecoveryPage.setForeground(Color.WHITE);
            }
        }
    }//GEN-LAST:event_RecoveryPageMouseEntered

    private void RecoveryPageMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_RecoveryPageMouseExited
        if (!isLight()) {
            if (RecoveryPage.getForeground().equals(Color.decode("#29AA68"))) {
                RecoveryPage.setForeground(Color.decode("#32D583"));
            } else {
                RecoveryPage.setForeground(Color.decode("#29AA68"));
            }
        } else {
            if (RecoveryPage.getForeground().equals(Color.decode("#DEFDF9"))) {
                RecoveryPage.setForeground(Color.WHITE);
            } else {
                RecoveryPage.setForeground(Color.decode("#DEFDF9"));
            }
        }
    }//GEN-LAST:event_RecoveryPageMouseExited

    private void ManagersTableMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_ManagersTableMouseClicked
        // TODO add your handling code here:
    }//GEN-LAST:event_ManagersTableMouseClicked

    private void AddPage5MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_AddPage5MouseClicked
        // TODO add your handling code here:
    }//GEN-LAST:event_AddPage5MouseClicked

    private void AddPage5MouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_AddPage5MouseEntered
        // TODO add your handling code here:
    }//GEN-LAST:event_AddPage5MouseEntered

    private void AddPage5MouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_AddPage5MouseExited
        // TODO add your handling code here:
    }//GEN-LAST:event_AddPage5MouseExited

    private void AcceptSecForMgrMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_AcceptSecForMgrMouseClicked
        dispose();
        if (isLight()) {
            AccecptSecretaryManager_AR s = new AccecptSecretaryManager_AR();
            s.setVisible(true);
            s.setLight(true);
        } else {
            AccecptSecretaryManager_AR s = new AccecptSecretaryManager_AR();
            s.setVisible(true);
            s.setLight(false);
        }
    }//GEN-LAST:event_AcceptSecForMgrMouseClicked

    private void AcceptSecForMgrMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_AcceptSecForMgrMouseEntered
        if (!isLight()) {
            if (AcceptSecForMgr.getForeground().equals(Color.decode("#32D583"))) {
                AcceptSecForMgr.setForeground(Color.decode("#29AA68"));
            } else {
                AcceptSecForMgr.setForeground(Color.decode("#DEFDF9"));
            }
        } else {
            if (AcceptSecForMgr.getForeground().equals(Color.WHITE)) {
                AcceptSecForMgr.setForeground(Color.decode("#DEFDF9"));
            } else {
                AcceptSecForMgr.setForeground(Color.WHITE);
            }
        }
    }//GEN-LAST:event_AcceptSecForMgrMouseEntered

    private void AcceptSecForMgrMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_AcceptSecForMgrMouseExited
        if (!isLight()) {
            if (AcceptSecForMgr.getForeground().equals(Color.decode("#29AA68"))) {
                AcceptSecForMgr.setForeground(Color.decode("#32D583"));
            } else {
                AcceptSecForMgr.setForeground(Color.decode("#29AA68"));
            }
        } else {
            if (AcceptSecForMgr.getForeground().equals(Color.decode("#DEFDF9"))) {
                AcceptSecForMgr.setForeground(Color.WHITE);
            } else {
                AcceptSecForMgr.setForeground(Color.decode("#DEFDF9"));
            }
        }
    }//GEN-LAST:event_AcceptSecForMgrMouseExited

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
                new show_AR().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel AcceptSecForMgr;
    public static javax.swing.JLabel ActiveAccsMgr;
    public static javax.swing.JLabel ActiveAccsSec;
    private javax.swing.JLabel AddPage3;
    private javax.swing.JLabel AddPage4;
    private javax.swing.JLabel AddPage5;
    public static javax.swing.JLabel LoginHistory;
    private javax.swing.JTable ManagersTable;
    public static javax.swing.JLabel RecoveryPage;
    private javax.swing.JTable Secretarytable;
    private textfield.TextField eorp;
    private textfield.TextField eorp1;
    private textfield.TextField eorp2;
    private javax.swing.JLabel jLabel22;
    private javax.swing.JLabel jLabel23;
    private javax.swing.JLabel jLabel24;
    private javax.swing.JLabel jLabel25;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JSeparator jSeparator2;
    public static javax.swing.JSeparator jSeparator4;
    public static javax.swing.JSeparator jSeparator5;
    private javax.swing.JTabbedPane jTabbedPane1;
    private javax.swing.JLabel ll;
    private javax.swing.JLabel logout;
    private javax.swing.JLabel mainpage;
    private javax.swing.JLabel meetingsCount;
    private javax.swing.JTable meetingsTabel;
    private javax.swing.JLabel notDoneMeetings;
    private components.Panel panel10;
    private components.Panel panel11;
    private components.Panel panel12;
    private components.Panel panel13;
    private components.Panel panel14;
    private components.Panel panel15;
    private components.Panel panel9;
    private javax.swing.JScrollPane scroll;
    private javax.swing.JScrollPane scroll1;
    private javax.swing.JScrollPane scroll2;
    private javax.swing.JLabel todayMeet;
    private javax.swing.JLabel username1;
    private javax.swing.JLabel username2;
    private javax.swing.JLabel username3;
    public static javax.swing.JLabel waitAccSec;
    public static javax.swing.JLabel waitAccsMgr;
    // End of variables declaration//GEN-END:variables
}
