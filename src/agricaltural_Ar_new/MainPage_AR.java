package agricaltural_Ar_new;

import agriculture.Agriculture;
import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.themes.FlatMacDarkLaf;
import com.formdev.flatlaf.themes.FlatMacLightLaf;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Desktop;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.awt.datatransfer.UnsupportedFlavorException;
import java.awt.dnd.DnDConstants;
import java.awt.dnd.DropTarget;
import java.awt.dnd.DropTargetAdapter;
import java.awt.dnd.DropTargetDragEvent;
import java.awt.dnd.DropTargetDropEvent;
import java.awt.dnd.DropTargetEvent;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Timer;
import java.util.TimerTask;
import javaswingdev.message.MessageDialog;
import javaswingdev.message.MessageDialog1;
import javaswingdev.swing.Glass;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;
import org.json.JSONArray;
import org.json.JSONObject;
import raven.toast.Notifications;

public class MainPage_AR extends javax.swing.JFrame {

    private static HttpURLConnection connection;
    private Glass glass;

    private JMenuItem deleteItem;

    public static String theMainPageFileLink = null;
    int frame_width, frame_height, position_x, position_y;
    public String password;
    public boolean close = false;
    public boolean del;
    int GlobalManagerID;
    public static int GlobalMeetingID;
    public static String GlobalManagerName;
    File globalFile;
    private GlassPane glassPane;
    private Map<Integer, String> linkMap;
    private Map<Integer, Integer> meetId;
    public static Object managersIds[] = new Object[20];

    // Method to add a link to a specific row
    public void addLink(int rowNumber, String link) {
        linkMap.put(rowNumber, link);
    }

    // Method to get the link for a specific row number
    public String getLink(int rowNumber) {
        return linkMap.get(rowNumber);
    }

    // Method to add a link to a specific row
    public void addMeet(int rowNumber, int id) {
        meetId.put(rowNumber, id);
    }

    // Method to get the link for a specific row number
    public int getMeet(int rowNumber) {
        return meetId.get(rowNumber);
    }

    public static boolean light = false;

    public boolean isLight() {
        return light;
    }

    public void setLight(boolean light) {
        this.light = light;
    }

    public MainPage_AR() {
        initComponents();
        setting();
        clickOnRowSetting();
        linkMap = new HashMap<>();
        meetId = new HashMap<>();
    }

    public void setButtonText() {
        try {
            String comBoxSelected = (String) jComboBox1.getSelectedItem();
            switch (comBoxSelected) {
                case "اضافة":
                    button1.setText("اضافة");
                    break;
                case "حذف":
                    button1.setText("حذف");
                    break;
                case "تعديل":
                    button1.setText("تعديل");
                    break;
            }
        } catch (Exception e) {
            System.out.println(e);
        }
    }

    public void setting() {
        new Agriculture_AR().flatlaf_setting(this);
        FlatMacDarkLaf.setup();
        FlatLaf.updateUI();
        Notifications.getInstance().setJFrame(this);
        new Agriculture_AR().frame_size(this, frame_width, frame_height, position_x, position_y);
        new Tableinsert().start();
        new managerinsert().start();
        meetingdate.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "تاريخ الاجتماع");
        meetingtime.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "وقت الاجتماع");
        eorp.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "اسم الشخص او اسم الهيئة");
        meetingtopic.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "موضوع الاجتماع");
        address.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "عنوان الاجتماع");
        comments.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "ملاحظات");
        selectedF.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "أضف ملف هنا");
        enableFileDrop(this);
        glassPane = new GlassPane();
        setGlassPane(glassPane);
        selectedF.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (SwingUtilities.isRightMouseButton(e)) {
                    showPopupMenu(e);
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

                        DefaultTableModel dtm = (DefaultTableModel) table.getModel();
                        dtm.setNumRows(0);

                        // Iterate over the array of meetings
                        for (int i = 0; i < meetingsArray.length(); i++) {
                            JSONObject jsonObject = meetingsArray.getJSONObject(i);
                            try {
                                String attachmentName = jsonObject.optString("attachmentName", "لا يوجد ملف");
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
                                    jsonObject.get("Secertary_Name") + " " + jsonObject.getString("Secertary_Name"),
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
                Notifications.getInstance().show(Notifications.Type.ERROR, "لا يوجد اتصال بالأنترنت");
            }
        }
    }

    public void clickOnRowSetting() {
        Notifications.getInstance().setJFrame(this);
        JPopupMenu popupMenu = new JPopupMenu(); // Create a JPopupMenu instance

        deleteItem = new JMenuItem("حذف");

        // Add ActionListener for the "Delete" option
        deleteItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int selectedRow = table.getSelectedRow();
                // Check if a row is selected
                if (Agriculture_AR.isConnected()) {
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
                            String arr[] = message.split(",");
                            String word = arr[0];
                            if (success) {
                                if ("Meeting Deleted Successfully".equals(word)) {
                                    Notifications.getInstance().show(Notifications.Type.SUCCESS, "تم حذف الاجتماع بنجاح");
                                    new Tableinsert().start();
                                } else {
                                    Notifications.getInstance().show(Notifications.Type.SUCCESS, message);
                                }
                                new Tableinsert().start();
                                meetingdate.setText("");
                                meetingtime.setText("");
                                meetingtopic.setText("");
                                address.setText("");
                                comments.setText("");
                                eorp.setText("");
                                GlobalManagerID = 0;
                                GlobalManagerName = null;
                                globalFile = null;
                                GlobalMeetingID = 0;
                                insideRB.setSelected(false);
                                outsideRB.setSelected(false);
                                for (int i = 0; i < managersIds.length; i++) {
                                    managersIds[i] = null;
                                }
                            } else {
                                if ("Time In This Date Already Exits".equals(word)) {
                                    Notifications.getInstance().show(Notifications.Type.ERROR, jComboBox2.getSelectedItem() + " " + "هناك اجتماع بالفعل بحلول هذا الوقت عند المدير ");
                                } else if (word.contains("\"date\" must be greater than")) {
                                    Notifications.getInstance().show(Notifications.Type.ERROR, "يرجى اختيار تاريخ جديد");

                                } else {
                                    Notifications.getInstance().show(Notifications.Type.ERROR, message);
                                }
                            }
                        } catch (Exception ex) {
                            System.out.println(ex);
                        }

                    } else {
                        Notifications.getInstance().show(Notifications.Type.ERROR, "لم يتم تحديد صف");
                    }
                } else {
                    Notifications.getInstance().show(Notifications.Type.ERROR, "لا يوجد اتصال بالإنترنت");
                }
            }
        });

        // Add ActionListener for the "Update" option
        popupMenu.add(deleteItem);
        // Attach the popup menu to the JTable
        table.setComponentPopupMenu(popupMenu);
        // Add MouseListener to the table for right-click detection
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (SwingUtilities.isRightMouseButton(e)) {
                    popupMenu.show(e.getComponent(), e.getX(), e.getY());
                }
            }
        });
    }

    public void SetComboBoxWithManagers() {
        if (Agriculture_AR.isConnected()) {
            try {
                URL url = new URL(Agriculture.domain + "/secretary/getSecManagers");
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");
                connection.setRequestProperty("token", Login_AR.getToken());
                int responseCode = connection.getResponseCode();
                System.out.println("Response Code: " + responseCode);

                BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                String inputLine;
                StringBuffer response = new StringBuffer();
                while ((inputLine = in.readLine()) != null) {
                    response.append(inputLine);
                }
                in.close();
                System.out.println("Response: " + response.toString());

                JSONObject jsonResponse = new JSONObject(response.toString());
                JSONArray managersArray = jsonResponse.getJSONArray("managers");
                String[][] managerData = new String[managersArray.length()][3]; // 3 columns: first name, last name, id

                // Print first and last names of managers
                for (int i = 0; i < managersArray.length(); i++) {
                    JSONObject manager = managersArray.getJSONObject(i);
                    String firstName = manager.getString("first_name");
                    String lastName = manager.getString("last_name");
                    int id = manager.getInt("manager_id");

                    // Store data in the 2D array
                    managerData[i][0] = firstName;
                    managerData[i][1] = lastName;
                    managerData[i][2] = String.valueOf(id);

                    jComboBox2.addItem(firstName + " " + lastName);
                }
                int selectedIndex = jComboBox2.getSelectedIndex();
                String managerId = managerData[selectedIndex][2];
                System.out.println("Selected Manager ID: " + managerId);
                GlobalManagerID = Integer.parseInt(managerId);
                // Add ActionListener to the combo box to handle selection
                jComboBox2.addActionListener(new ActionListener() {
                    public void actionPerformed(ActionEvent e) {
                        // Get the selected item index
                        int selectedIndex = jComboBox2.getSelectedIndex();
                        // Retrieve the corresponding manager ID from the managerData array
                        String managerId = managerData[selectedIndex][2];
                        // Print or use the manager ID as needed
                        GlobalManagerID = Integer.parseInt(managerId);
                    }
                });
                String managerName = managerData[selectedIndex][0] + " " + managerData[selectedIndex][1];
                GlobalManagerName = managerName;
                System.out.println("glob mgr  name=" + GlobalManagerName);
                if (GlobalManagerName != null) {
                    jComboBox2.setSelectedItem(GlobalManagerName);
                }
            } catch (Exception e) {
                System.out.println(e);
            }
        } else {
            Notifications.getInstance().show(Notifications.Type.ERROR, "لا يوجد اتصال بالإنترنت");
        }
    }

    class managerinsert extends Thread {

        public void run() {
            SetComboBoxWithManagers();
        }

    }

    public void ButtonAction() {
        Notifications.getInstance().setJFrame(this);
        if (Agriculture_AR.isConnected()) {
            String comBoxSelected = (String) jComboBox1.getSelectedItem();
            switch (comBoxSelected) {
                case "اضافة":
                    //data base code
                    if (meetingdate.getText().equals("") || meetingtime.getText().equals("") || meetingtopic.getText().equals("") || address.getText().equals("") || eorp.getText().equals("")) {
                        Notifications.getInstance().show(Notifications.Type.ERROR, "برجاء إدخال جميع البيانات");
                    } else {
                        if (!outsideRB.isSelected() && !insideRB.isSelected()) {
                            Notifications.getInstance().show(Notifications.Type.ERROR, "يرجى الاختيار داخل الهيئه ام خارجها");
                        } else {
                            Notifications.getInstance().show(Notifications.Type.INFO, "تحميل");
                            try {
                                // API endpoint URL
                                URL url = new URL(Agriculture.domain + "/secretary/createMeeting/" + GlobalManagerID);

                                // Open a connection to the URL
                                HttpURLConnection connection = (HttpURLConnection) url.openConnection();

                                // Set the request method to POST
                                connection.setRequestMethod("POST");

                                // Enable output and input streams for reading and writing data
                                connection.setDoOutput(true);
                                connection.setDoInput(true);

                                // Set request headers for form data
                                String boundary = "Boundary-" + System.currentTimeMillis();
                                connection.setRequestProperty("Content-Type", "multipart/form-data; boundary=" + boundary);
                                connection.setRequestProperty("token", Login_AR.getToken());

                                // Create the multipart/form-data content
                                OutputStream outputStream = connection.getOutputStream();
                                PrintWriter writer = new PrintWriter(new OutputStreamWriter(outputStream, "UTF-8"), true);

                                // Add form fields
                                writer.append("--" + boundary).append("\r\n");
                                writer.append("Content-Disposition: form-data; name=\"person\"").append("\r\n\r\n");
                                writer.append(eorp.getText()).append("\r\n");

                                writer.append("--" + boundary).append("\r\n");
                                writer.append("Content-Disposition: form-data; name=\"about\"").append("\r\n\r\n");
                                writer.append(meetingtopic.getText()).append("\r\n");

                                writer.append("--" + boundary).append("\r\n");
                                writer.append("Content-Disposition: form-data; name=\"address\"").append("\r\n\r\n");
                                writer.append(address.getText()).append("\r\n");

                                writer.append("--" + boundary).append("\r\n");
                                writer.append("Content-Disposition: form-data; name=\"time\"").append("\r\n\r\n");
                                writer.append(meetingtime.getText()).append("\r\n");

                                writer.append("--" + boundary).append("\r\n");
                                writer.append("Content-Disposition: form-data; name=\"date\"").append("\r\n\r\n");
                                writer.append(meetingdate.getText()).append("\r\n");

                                String inOrOut = "";
                                if (outsideRB.isSelected() && !insideRB.isSelected()) {
                                    inOrOut = "Outside";
                                } else if (!outsideRB.isSelected() && insideRB.isSelected()) {
                                    inOrOut = "Inside";
                                }

                                writer.append("--" + boundary).append("\r\n");
                                writer.append("Content-Disposition: form-data; name=\"in_or_out\"").append("\r\n\r\n");
                                writer.append(inOrOut).append("\r\n");

                                writer.append("--" + boundary).append("\r\n");
                                writer.append("Content-Disposition: form-data; name=\"notes\"").append("\r\n\r\n");
                                writer.append(comments.getText()).append("\r\n");

                                if (inOrOut.equals("Inside")) {
                                    if (arrayNotEmpty(managersIds)) {
                                        Object[] newArray = removeNulls(managersIds);

                                        for (int i = 0; i < newArray.length; i++) {
                                            if (newArray[i] != null) {
                                                int idd = (int) newArray[i];
                                                String strid = String.valueOf(idd);
                                                writer.append("--" + boundary).append("\r\n");
                                                writer.append("Content-Disposition: form-data; name=\"insidePersons[]\"").append("\r\n\r\n");
                                                writer.append(strid).append("\r\n");
                                            }
                                        }
                                    }
                                }

                                // Add file attachment
                                File file = globalFile;
                                if (file != null && file.exists() && file.length() > 0) {
                                    // File is not empty, proceed with appending content
                                    writer.append("--" + boundary).append("\r\n");
                                    writer.append("Content-Disposition: form-data; name=\"attachment\"; filename=\"" + file.getName() + "\"").append("\r\n");
                                    writer.append("Content-Type: application/pdf").append("\r\n\r\n");
                                    writer.flush();
                                    // Write file content
                                    Files.copy(file.toPath(), outputStream);
                                    outputStream.flush();
                                }

                                // Finish the multipart/form-data content
                                writer.append("\r\n").flush();
                                writer.append("--" + boundary + "--").append("\r\n");
                                writer.close();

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
                                String arr[] = message.split(",");
                                String word = arr[0];
                                if (success) {
                                    if ("Meeting created Successfully".equals(word)) {
                                        Notifications.getInstance().show(Notifications.Type.SUCCESS, "تم إنشاء الاجتماع بنجاح");
                                    } else {
                                        Notifications.getInstance().show(Notifications.Type.SUCCESS, message);
                                    }
                                    new Tableinsert().start();
                                    delete();
                                } else {
                                    if ("Time In This Date Already Exits".equals(word)) {
                                        Notifications.getInstance().show(Notifications.Type.ERROR, jComboBox2.getSelectedItem() + " " + "هناك اجتماع بالفعل بحلول هذا الوقت عند المدير ");
                                    } else if (word.contains("\"date\" must be greater than")) {
                                        Notifications.getInstance().show(Notifications.Type.ERROR, "يرجى اختيار تاريخ جديد");
                                    } else {
                                        Notifications.getInstance().show(Notifications.Type.ERROR, message);
                                    }
                                }
                            } catch (Exception ex) {
                                System.out.println(ex);
                            }
                        }
                    }
                    break;

                case "تعديل":
                    //data base code
                    try {
                        // API endpoint URL
                        if (meetingdate.getText().equals("") || meetingtime.getText().equals("") || meetingtopic.getText().equals("") || address.getText().equals("") || eorp.getText().equals("")) {
                            Notifications.getInstance().show(Notifications.Type.ERROR, "برجاء إدخال جميع البيانات");
                        } else {
                            Notifications.getInstance().show(Notifications.Type.INFO, "تحميل");
                            int selectedRow = table.getSelectedRow();

                            if (selectedRow >= 0) {

                                URL url = new URL(Agriculture.domain + "/secretary/updateMeeting/" + getMeet(selectedRow));

                                // Open a connection to the URL
                                HttpURLConnection connection = (HttpURLConnection) url.openConnection();

                                // Set the request method to POST
                                connection.setRequestMethod("POST");

                                // Enable output and input streams for reading and writing data
                                connection.setDoOutput(true);
                                connection.setDoInput(true);

                                // Set request headers for form data
                                String boundary = "Boundary-" + System.currentTimeMillis();
                                connection.setRequestProperty("Content-Type", "multipart/form-data; boundary=" + boundary);
                                connection.setRequestProperty("token", Login_AR.getToken());

                                // Create the multipart/form-data content
                                OutputStream outputStream = connection.getOutputStream();
                                PrintWriter writer = new PrintWriter(new OutputStreamWriter(outputStream, "UTF-8"), true);

                                // Add form fields
                                writer.append("--" + boundary).append("\r\n");
                                writer.append("Content-Disposition: form-data; name=\"person\"").append("\r\n\r\n");
                                writer.append(eorp.getText()).append("\r\n");

                                writer.append("--" + boundary).append("\r\n");
                                writer.append("Content-Disposition: form-data; name=\"about\"").append("\r\n\r\n");
                                writer.append(meetingtopic.getText()).append("\r\n");

                                writer.append("--" + boundary).append("\r\n");
                                writer.append("Content-Disposition: form-data; name=\"address\"").append("\r\n\r\n");
                                writer.append(address.getText()).append("\r\n");

                                writer.append("--" + boundary).append("\r\n");
                                writer.append("Content-Disposition: form-data; name=\"time\"").append("\r\n\r\n");
                                writer.append(meetingtime.getText()).append("\r\n");

                                writer.append("--" + boundary).append("\r\n");
                                writer.append("Content-Disposition: form-data; name=\"date\"").append("\r\n\r\n");
                                writer.append(meetingdate.getText()).append("\r\n");

                                String inOrOut = "";
                                if (outsideRB.isSelected() && !insideRB.isSelected()) {
                                    inOrOut = "Outside";
                                } else if (!outsideRB.isSelected() && insideRB.isSelected()) {
                                    inOrOut = "Inside";
                                }

                                writer.append("--" + boundary).append("\r\n");
                                writer.append("Content-Disposition: form-data; name=\"in_or_out\"").append("\r\n\r\n");
                                writer.append(inOrOut).append("\r\n");

                                writer.append("--" + boundary).append("\r\n");
                                writer.append("Content-Disposition: form-data; name=\"notes\"").append("\r\n\r\n");
                                writer.append(comments.getText()).append("\r\n");
                                
                                if (inOrOut.equals("Inside")) {
                                    if (arrayNotEmpty(managersIds)) {
                                        Object[] newArray = removeNulls(managersIds);

                                        for (int i = 0; i < newArray.length; i++) {
                                            if (newArray[i] != null) {
                                                int idd = (int) newArray[i];
                                                String strid = String.valueOf(idd);
                                                writer.append("--" + boundary).append("\r\n");
                                                writer.append("Content-Disposition: form-data; name=\"insidePersons[]\"").append("\r\n\r\n");
                                                writer.append(strid).append("\r\n");
                                            }
                                        }
                                    }
                                }

                                System.out.println("global file" + globalFile);
                                if (globalFile != null && globalFile.exists()) {
                                    System.out.println("salem");
                                    // The globalFile variable is not null and it refers to an existing file
                                    // Your code here
                                    File file = globalFile;
                                    writer.append("--" + boundary).append("\r\n");
                                    writer.append("Content-Disposition: form-data; name=\"attachment\"; filename=\"" + file.getName() + "\"").append("\r\n");
                                    writer.append("Content-Type: application/pdf").append("\r\n\r\n");
                                    writer.flush();
                                    // Add file attachment
                                    Files.copy(file.toPath(), outputStream);
                                    outputStream.flush();
                                    writer.append("\r\n").flush();

                                } else {
                                    System.out.println("do not send file");
                                }

                                // Write file content
                                // Finish the multipart/form-data content
                                writer.append("--" + boundary + "--").append("\r\n");
                                writer.close();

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
                                System.out.println("Success: " + success);
                                String arr[] = message.split(",");
                                String word = arr[0];
                                if (success) {
                                    if ("Meeting Updated Successfully".equals(word)) {
                                        Notifications.getInstance().show(Notifications.Type.SUCCESS, "تم تعديل الاجتماع بنجاح");
                                        new Tableinsert().start();
                                    } else {
                                        Notifications.getInstance().show(Notifications.Type.SUCCESS, message);
                                    }
                                    new Tableinsert().start();
                                    delete();
                                } else {
                                    if ("Time In This Date Already Exits".equals(word)) {
                                        Notifications.getInstance().show(Notifications.Type.ERROR, jComboBox2.getSelectedItem() + " " + "هناك اجتماع بالفعل بحلول هذا الوقت عند المدير ");
                                    } else if (word.contains("\"date\" must be greater than")) {
                                        Notifications.getInstance().show(Notifications.Type.ERROR, "يرجى اختيار تاريخ جديد");

                                    } else {
                                        Notifications.getInstance().show(Notifications.Type.ERROR, message);
                                    }
                                }
                            } else {
                                URL url = new URL(Agriculture.domain + "/secretary/updateMeeting/" + GlobalMeetingID);

                                // Open a connection to the URL
                                HttpURLConnection connection = (HttpURLConnection) url.openConnection();

                                // Set the request method to POST
                                connection.setRequestMethod("POST");

                                // Enable output and input streams for reading and writing data
                                connection.setDoOutput(true);
                                connection.setDoInput(true);

                                // Set request headers for form data
                                String boundary = "Boundary-" + System.currentTimeMillis();
                                connection.setRequestProperty("Content-Type", "multipart/form-data; boundary=" + boundary);
                                connection.setRequestProperty("token", Login_AR.getToken());

                                // Create the multipart/form-data content
                                OutputStream outputStream = connection.getOutputStream();
                                PrintWriter writer = new PrintWriter(new OutputStreamWriter(outputStream, "UTF-8"), true);

                                // Add form fields
                                writer.append("--" + boundary).append("\r\n");
                                writer.append("Content-Disposition: form-data; name=\"person\"").append("\r\n\r\n");
                                writer.append(eorp.getText()).append("\r\n");

                                writer.append("--" + boundary).append("\r\n");
                                writer.append("Content-Disposition: form-data; name=\"about\"").append("\r\n\r\n");
                                writer.append(meetingtopic.getText()).append("\r\n");

                                writer.append("--" + boundary).append("\r\n");
                                writer.append("Content-Disposition: form-data; name=\"address\"").append("\r\n\r\n");
                                writer.append(address.getText()).append("\r\n");

                                writer.append("--" + boundary).append("\r\n");
                                writer.append("Content-Disposition: form-data; name=\"time\"").append("\r\n\r\n");
                                writer.append(meetingtime.getText()).append("\r\n");

                                writer.append("--" + boundary).append("\r\n");
                                writer.append("Content-Disposition: form-data; name=\"date\"").append("\r\n\r\n");
                                writer.append(meetingdate.getText()).append("\r\n");

                                String inOrOut = "";
                                if (outsideRB.isSelected() && !insideRB.isSelected()) {
                                    inOrOut = "Outside";
                                } else if (!outsideRB.isSelected() && insideRB.isSelected()) {
                                    inOrOut = "Inside";
                                }

                                writer.append("--" + boundary).append("\r\n");
                                writer.append("Content-Disposition: form-data; name=\"in_or_out\"").append("\r\n\r\n");
                                writer.append(inOrOut).append("\r\n");

                                writer.append("--" + boundary).append("\r\n");
                                writer.append("Content-Disposition: form-data; name=\"notes\"").append("\r\n\r\n");
                                writer.append(comments.getText()).append("\r\n");
                                
                                if (inOrOut.equals("Inside")) {
                                    if (arrayNotEmpty(managersIds)) {
                                        Object[] newArray = removeNulls(managersIds);

                                        for (int i = 0; i < newArray.length; i++) {
                                            if (newArray[i] != null) {
                                                int idd = (int) newArray[i];
                                                String strid = String.valueOf(idd);
                                                writer.append("--" + boundary).append("\r\n");
                                                writer.append("Content-Disposition: form-data; name=\"insidePersons[]\"").append("\r\n\r\n");
                                                writer.append(strid).append("\r\n");
                                            }
                                        }
                                    }
                                }

                                if (globalFile != null && globalFile.exists()) {
                                    System.out.println("salem");
                                    // The globalFile variable is not null and it refers to an existing file
                                    // Your code here
                                    File file = globalFile;
                                    writer.append("--" + boundary).append("\r\n");
                                    writer.append("Content-Disposition: form-data; name=\"attachment\"; filename=\"" + file.getName() + "\"").append("\r\n");
                                    writer.append("Content-Type: application/pdf").append("\r\n\r\n");
                                    writer.flush();
                                    // Add file attachment
                                    Files.copy(file.toPath(), outputStream);
                                    outputStream.flush();
                                } else {
                                    System.out.println("Zeyad");
                                }
                                System.out.println("sayed");

                                // Write file content
                                // Finish the multipart/form-data content
                                writer.append("\r\n").flush();
                                writer.append("--" + boundary + "--").append("\r\n");
                                writer.close();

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
                                String arr[] = message.split(",");
                                String word = arr[0];
                                if (success) {
                                    if ("Meeting Updated Successfully".equals(word)) {
                                        Notifications.getInstance().show(Notifications.Type.SUCCESS, "تم تعديل الاجتماع بنجاح");
                                    } else {
                                        Notifications.getInstance().show(Notifications.Type.SUCCESS, message);
                                    }
                                    new Tableinsert().start();
                                    delete();
                                } else {
                                    if ("Time In This Date Already Exits".equals(word)) {
                                        Notifications.getInstance().show(Notifications.Type.ERROR, jComboBox2.getSelectedItem() + " " + "هناك اجتماع بالفعل بحلول هذا الوقت عند المدير ");
                                    } else if (word.contains("\"date\" must be greater than")) {
                                        Notifications.getInstance().show(Notifications.Type.ERROR, "يرجى اختيار تاريخ جديد");

                                    } else {
                                        Notifications.getInstance().show(Notifications.Type.ERROR, message);
                                    }
                                }
                            }
                        }
                    } catch (Exception ex) {
                        System.out.println(ex);
                    }

                    break;

                case "حذف":
                    //data base code
                    try {
                        int selectedRow = table.getSelectedRow();

                        if (selectedRow >= 0) {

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
//                                    System.out.println("Response: " + response.toString());
                            JSONObject jsonObject = new JSONObject(response.toString());

                            boolean success = jsonObject.getBoolean("success");
                            String message = jsonObject.getString("message");

                            // Show notification based on response
                            String arr[] = message.split(",");
                            String word = arr[0];
                            if (success) {
                                if ("Meeting Deleted Successfully".equals(word)) {
                                    Notifications.getInstance().show(Notifications.Type.SUCCESS, "تم حذف الاجتماع بنجاح");
                                } else {
                                    Notifications.getInstance().show(Notifications.Type.SUCCESS, message);
                                }
                                new Tableinsert().start();
                                delete();
                            } else {
                                if ("Time In This Date Already Exits".equals(word)) {
                                    Notifications.getInstance().show(Notifications.Type.ERROR, jComboBox2.getSelectedItem() + " " + "هناك اجتماع بالفعل بحلول هذا الوقت عند المدير ");
                                } else if (word.contains("\"date\" must be greater than")) {
                                    Notifications.getInstance().show(Notifications.Type.ERROR, "يرجى اختيار تاريخ جديد");
                                } else {
                                    Notifications.getInstance().show(Notifications.Type.ERROR, message);
                                }
                            }
                        } else {
                            Notifications.getInstance().show(Notifications.Type.ERROR, "لم يتم تحديد صف");
                        }
                    } catch (Exception ex) {
                        System.out.println(ex);
                    }
                    break;

                default:
                    Notifications.getInstance().show(Notifications.Type.ERROR, "عدم تحديد اجراء");
            }
        } else {
            Notifications.getInstance().show(Notifications.Type.ERROR, "لا يوجد اتصال بالإنترنت");
        }
    }

    class btnaction extends Thread {

        public void run() {
            button1.setEnabled(false); // Disable the button
            countdown(button1, 5);
            ButtonAction();
        }
    }

    private static void countdown(JButton button, int seconds) {
        Timer timer = new Timer();
        button.setForeground(Color.decode("#DEFDF9")); // Set text color

        // Schedule a TimerTask to update button text and re-enable the button
        timer.scheduleAtFixedRate(new TimerTask() {
            int count = seconds;
            String btn = button1.getText();

            @Override
            public void run() {
                if (count == 0) {
                    timer.cancel(); // Stop the timer
                    SwingUtilities.invokeLater(new Runnable() {
                        @Override
                        public void run() {
                            button.setEnabled(true); // Re-enable the button
                            button.setText(btn); // Reset button text
                        }
                    });
                } else {
                    SwingUtilities.invokeLater(new Runnable() {
                        @Override
                        public void run() {
                            button.setText(String.valueOf(count)); // Update button text
                        }
                    });
                    count--;
                }
            }
        }, 0, 1000); // Run every 1 second
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        buttonGroup1 = new javax.swing.ButtonGroup();
        jCheckBox1 = new javax.swing.JCheckBox();
        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        ll = new javax.swing.JLabel();
        logout = new javax.swing.JLabel();
        settings = new javax.swing.JLabel();
        themainpage = new javax.swing.JLabel();
        jSeparator1 = new javax.swing.JSeparator();
        mgrctrllist = new javax.swing.JLabel();
        jSeparator2 = new javax.swing.JSeparator();
        mgrcreate = new javax.swing.JLabel();
        jSeparator3 = new javax.swing.JSeparator();
        meetingdate = new textfield.TextField();
        eorp = new textfield.TextField();
        meetingtime = new textfield.TextField();
        meetingtopic = new textfield.TextField();
        address = new textfield.TextField();
        comments = new textfield.TextField();
        jScrollPane1 = new javax.swing.JScrollPane();
        table = new javax.swing.JTable();
        button1 = new button_bardo.button();
        insideRB = new javax.swing.JRadioButton();
        outsideRB = new javax.swing.JRadioButton();
        jComboBox1 = new javax.swing.JComboBox<>();
        jButton1 = new javax.swing.JButton();
        jComboBox2 = new javax.swing.JComboBox<>();
        selectedF = new javax.swing.JTextField();
        Tagify = new javax.swing.JButton();
        jButton4 = new javax.swing.JButton();

        jCheckBox1.setText("jCheckBox1");

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                formFocusGained(evt);
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                formFocusLost(evt);
            }
        });
        addWindowFocusListener(new java.awt.event.WindowFocusListener() {
            public void windowGainedFocus(java.awt.event.WindowEvent evt) {
                formWindowGainedFocus(evt);
            }
            public void windowLostFocus(java.awt.event.WindowEvent evt) {
                formWindowLostFocus(evt);
            }
        });
        addPropertyChangeListener(new java.beans.PropertyChangeListener() {
            public void propertyChange(java.beans.PropertyChangeEvent evt) {
                formPropertyChange(evt);
            }
        });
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

        settings.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        settings.setForeground(new java.awt.Color(222, 253, 249));
        settings.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Image/cogwheel.png"))); // NOI18N
        settings.setText("الاعدادات");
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

        themainpage.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        themainpage.setForeground(new java.awt.Color(50, 213, 131));
        themainpage.setText("الصفحه الرئيسية");
        themainpage.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                themainpageMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                themainpageMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                themainpageMouseExited(evt);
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

        jSeparator2.setBackground(new java.awt.Color(50, 213, 131));
        jSeparator2.setForeground(new java.awt.Color(50, 213, 131));

        mgrcreate.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        mgrcreate.setForeground(new java.awt.Color(50, 213, 131));
        mgrcreate.setText("إنشاء مدير");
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

        jSeparator3.setBackground(new java.awt.Color(50, 213, 131));
        jSeparator3.setForeground(new java.awt.Color(50, 213, 131));

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(themainpage, javax.swing.GroupLayout.PREFERRED_SIZE, 139, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(ll)
                    .addComponent(settings)
                    .addComponent(logout)
                    .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, 127, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jSeparator2, javax.swing.GroupLayout.PREFERRED_SIZE, 86, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jSeparator3, javax.swing.GroupLayout.PREFERRED_SIZE, 80, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                        .addComponent(mgrcreate, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(mgrctrllist, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 96, Short.MAX_VALUE)))
                .addContainerGap(40, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(ll)
                .addGap(48, 48, 48)
                .addComponent(themainpage)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, 11, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(mgrctrllist)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator2, javax.swing.GroupLayout.PREFERRED_SIZE, 11, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(mgrcreate)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator3, javax.swing.GroupLayout.PREFERRED_SIZE, 11, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(logout)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(settings)
                .addGap(35, 35, 35))
        );

        meetingdate.setBackground(new java.awt.Color(50, 54, 68));
        meetingdate.setForeground(new java.awt.Color(126, 126, 190));
        meetingdate.setFocusable(false);
        meetingdate.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                meetingdateActionPerformed(evt);
            }
        });

        eorp.setBackground(new java.awt.Color(50, 54, 68));
        eorp.setForeground(new java.awt.Color(126, 126, 190));

        meetingtime.setBackground(new java.awt.Color(50, 54, 68));
        meetingtime.setForeground(new java.awt.Color(126, 126, 190));
        meetingtime.setFocusable(false);
        meetingtime.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                meetingtimeActionPerformed(evt);
            }
        });

        meetingtopic.setBackground(new java.awt.Color(50, 54, 68));
        meetingtopic.setForeground(new java.awt.Color(126, 126, 190));
        meetingtopic.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                meetingtopicActionPerformed(evt);
            }
        });

        address.setBackground(new java.awt.Color(50, 54, 68));
        address.setForeground(new java.awt.Color(126, 126, 190));
        address.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                addressActionPerformed(evt);
            }
        });

        comments.setBackground(new java.awt.Color(50, 54, 68));
        comments.setForeground(new java.awt.Color(126, 126, 190));
        comments.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        comments.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                commentsActionPerformed(evt);
            }
        });

        table.setBackground(new java.awt.Color(39, 42, 55));
        table.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        table.setForeground(new java.awt.Color(204, 204, 204));
        table.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "المدير", "الوقت", "التاريخ", "الموضوع", "داخل ام خارج الهيئة", "العنوان", "ملاحظات", "الشخص", "مضاف من", "الملف"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        table.setSelectionBackground(new java.awt.Color(102, 102, 102));
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tableMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(table);

        button1.setText("اضافة");
        button1.setBorderColor(new java.awt.Color(39, 42, 55));
        button1.setBorderPainted(false);
        button1.setColor(new java.awt.Color(50, 213, 131));
        button1.setColorClick(new java.awt.Color(31, 128, 78));
        button1.setColorOver(new java.awt.Color(41, 170, 104));
        button1.setRadius(35);
        button1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                button1ActionPerformed(evt);
            }
        });

        insideRB.setForeground(new java.awt.Color(222, 253, 249));
        insideRB.setText("داخل الهيئة");
        insideRB.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                insideRBActionPerformed(evt);
            }
        });

        outsideRB.setForeground(new java.awt.Color(222, 253, 249));
        outsideRB.setText("خارج الهيئة");
        outsideRB.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                outsideRBActionPerformed(evt);
            }
        });

        jComboBox1.setBackground(new java.awt.Color(50, 213, 131));
        jComboBox1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "اضافة", "تعديل", "حذف" }));
        jComboBox1.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                jComboBox1ItemStateChanged(evt);
            }
        });
        jComboBox1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jComboBox1MouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                jComboBox1MouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                jComboBox1MouseExited(evt);
            }
            public void mouseReleased(java.awt.event.MouseEvent evt) {
                jComboBox1MouseReleased(evt);
            }
        });

        jButton1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Image/icons8-schedule-30.png"))); // NOI18N
        jButton1.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });

        jComboBox2.setBackground(new java.awt.Color(50, 213, 131));
        jComboBox2.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                jComboBox2ItemStateChanged(evt);
            }
        });
        jComboBox2.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jComboBox2MouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                jComboBox2MouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                jComboBox2MouseExited(evt);
            }
            public void mouseReleased(java.awt.event.MouseEvent evt) {
                jComboBox2MouseReleased(evt);
            }
        });

        selectedF.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        selectedF.setFocusable(false);
        selectedF.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                selectedFMouseClicked(evt);
            }
        });
        selectedF.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                selectedFActionPerformed(evt);
            }
        });

        Tagify.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Image/office.png"))); // NOI18N
        Tagify.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        Tagify.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                TagifyActionPerformed(evt);
            }
        });

        jButton4.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Image/deleting.png"))); // NOI18N
        jButton4.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        jButton4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton4ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jScrollPane1))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(47, 47, 47)
                        .addComponent(jComboBox2, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                                .addComponent(meetingdate, javax.swing.GroupLayout.DEFAULT_SIZE, 295, Short.MAX_VALUE)
                                .addGap(38, 38, 38)
                                .addComponent(meetingtime, javax.swing.GroupLayout.DEFAULT_SIZE, 295, Short.MAX_VALUE))
                            .addComponent(comments, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(eorp, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(meetingtopic, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(address, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGap(85, 85, 85)
                                .addComponent(button1, javax.swing.GroupLayout.DEFAULT_SIZE, 415, Short.MAX_VALUE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(44, 44, 44))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGap(6, 6, 6)
                                .addComponent(insideRB)
                                .addGap(18, 18, 18)
                                .addComponent(outsideRB)
                                .addGap(18, 18, 18)
                                .addComponent(selectedF, javax.swing.GroupLayout.PREFERRED_SIZE, 158, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 45, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(Tagify, javax.swing.GroupLayout.PREFERRED_SIZE, 45, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jButton4, javax.swing.GroupLayout.PREFERRED_SIZE, 45, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(52, 52, 52)))
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel2, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addGap(47, 47, 47)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(meetingtime, javax.swing.GroupLayout.PREFERRED_SIZE, 49, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(meetingdate, javax.swing.GroupLayout.PREFERRED_SIZE, 49, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jButton1))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(eorp, javax.swing.GroupLayout.PREFERRED_SIZE, 49, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(Tagify))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(meetingtopic, javax.swing.GroupLayout.PREFERRED_SIZE, 49, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton4))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(address, javax.swing.GroupLayout.PREFERRED_SIZE, 49, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(comments, javax.swing.GroupLayout.PREFERRED_SIZE, 136, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(20, 20, 20)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(insideRB)
                    .addComponent(outsideRB)
                    .addComponent(jComboBox2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(selectedF, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(button1, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 117, Short.MAX_VALUE)
                .addGap(19, 19, 19))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void meetingdateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_meetingdateActionPerformed
    }//GEN-LAST:event_meetingdateActionPerformed

    private void meetingtopicActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_meetingtopicActionPerformed
    }//GEN-LAST:event_meetingtopicActionPerformed

    private void addressActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_addressActionPerformed
    }//GEN-LAST:event_addressActionPerformed

    private void commentsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_commentsActionPerformed
    }//GEN-LAST:event_commentsActionPerformed

    private void button1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_button1ActionPerformed
        new btnaction().start();
    }//GEN-LAST:event_button1ActionPerformed

    private void insideRBActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_insideRBActionPerformed
        if (outsideRB.isSelected()) {
            outsideRB.setSelected(false);
        }
    }//GEN-LAST:event_insideRBActionPerformed

    private void outsideRBActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_outsideRBActionPerformed
        if (insideRB.isSelected()) {
            insideRB.setSelected(false);
        }
    }//GEN-LAST:event_outsideRBActionPerformed

    private void jComboBox1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jComboBox1MouseClicked
    }//GEN-LAST:event_jComboBox1MouseClicked

    private void jComboBox1MouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jComboBox1MouseEntered
    }//GEN-LAST:event_jComboBox1MouseEntered

    private void jComboBox1MouseReleased(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jComboBox1MouseReleased
    }//GEN-LAST:event_jComboBox1MouseReleased

    private void jComboBox1MouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jComboBox1MouseExited
    }//GEN-LAST:event_jComboBox1MouseExited

    private void jComboBox1ItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_jComboBox1ItemStateChanged
        Notifications.getInstance().setJFrame(this);
        setButtonText();
    }//GEN-LAST:event_jComboBox1ItemStateChanged

    private void formWindowOpened(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_formWindowOpened
        if (isLight() == true) {
            FlatMacLightLaf.setup();
            FlatLaf.updateUI();
            button1.setBorderColor(Color.decode("#DEFDF9"));
            insideRB.setForeground(Color.BLACK);
            outsideRB.setForeground(Color.BLACK);
            jPanel1.setBackground(Color.decode("#DEFDF9"));
            jPanel2.setBackground(Color.decode("#28aa68"));
            meetingdate.setBackground(Color.WHITE);
            meetingtime.setBackground(Color.WHITE);
            eorp.setBackground(Color.WHITE);
            meetingtopic.setBackground(Color.WHITE);
            address.setBackground(Color.WHITE);
            comments.setBackground(Color.WHITE);
            themainpage.setForeground(Color.decode("#DEFDF9"));
            mgrctrllist.setForeground(Color.decode("#DEFDF9"));
            mgrcreate.setForeground(Color.decode("#DEFDF9"));
            jSeparator1.setForeground(Color.decode("#DEFDF9"));
            jSeparator2.setForeground(Color.decode("#DEFDF9"));
            jSeparator3.setForeground(Color.decode("#DEFDF9"));
            table.setBackground(Color.decode("#DEFDF9"));
            table.setForeground(Color.BLACK);
        }

        table.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    int selectedRow = table.getSelectedRow();
                    if (selectedRow != -1) {
                        // Get the data from the selected row and populate the text fields
                        String manager = table.getValueAt(selectedRow, 0).toString();
                        String time = table.getValueAt(selectedRow, 1).toString();
                        String date = table.getValueAt(selectedRow, 2).toString();
                        String about = table.getValueAt(selectedRow, 3).toString();
                        String inorout = table.getValueAt(selectedRow, 4).toString();
                        String addresss = table.getValueAt(selectedRow, 5).toString();
                        String notes = table.getValueAt(selectedRow, 6).toString();
                        String person = table.getValueAt(selectedRow, 7).toString();
                        String FileName = table.getValueAt(selectedRow, 8).toString();

                        jComboBox2.setSelectedItem(manager);
                        meetingdate.setText(date);
                        meetingtime.setText(time);
                        eorp.setText(person);
                        meetingtopic.setText(about);
                        address.setText(addresss);
                        comments.setText(notes);
                        if (!FileName.equals("لا يوجد ملف")) {
                            selectedF.setText(FileName);
                        } else {
                            selectedF.setText("");
                        }
                        if (inorout.equals("بالداخل")) {
                            insideRB.setSelected(true);
                            outsideRB.setSelected(false);
                        } else {
                            outsideRB.setSelected(true);
                            insideRB.setSelected(false);
                        }
                    }
                }
            }
        });

    }//GEN-LAST:event_formWindowOpened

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

    private void settingsMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_settingsMouseClicked
        Notifications.getInstance().setJFrame(this);
        new Agriculture_AR().save_dimenstions(this);
        if (!Setting_AR.isOpen) {
            if (isLight() == true) {
                Setting_AR s = new Setting_AR();
                s.langB.setOn(true);
                s.setLight(true);
                s.setVisible(true);
            } else {
                Setting_AR s = new Setting_AR();
                s.langB.setOn(true);
                s.setLight(false);
                s.setVisible(true);
            }
        } else {
            Notifications.getInstance().show(Notifications.Type.WARNING, "مفتوح بالفعل");
        }
    }//GEN-LAST:event_settingsMouseClicked

    private void settingsMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_settingsMouseEntered
    }//GEN-LAST:event_settingsMouseEntered

    private void settingsMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_settingsMouseExited
    }//GEN-LAST:event_settingsMouseExited

    private void themainpageMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_themainpageMouseClicked
        new Agriculture_AR().save_dimenstions(this);
        if (isLight()) {
            TheMainPage_AR m = new TheMainPage_AR();
            m.setLight(true);
            dispose();
            m.setVisible(true);
        } else {
            TheMainPage_AR m = new TheMainPage_AR();
            dispose();
            m.setLight(false);
            m.setVisible(true);
        }
    }//GEN-LAST:event_themainpageMouseClicked

    private void themainpageMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_themainpageMouseEntered
        if (!isLight()) {
            if (themainpage.getForeground().equals(Color.decode("#32D583"))) {
                themainpage.setForeground(Color.decode("#29AA68"));
            } else {
                themainpage.setForeground(Color.decode("#DEFDF9"));
            }
        } else {
            if (themainpage.getForeground().equals(Color.WHITE)) {
                themainpage.setForeground(Color.decode("#DEFDF9"));
            } else {
                themainpage.setForeground(Color.WHITE);
            }
        }
    }//GEN-LAST:event_themainpageMouseEntered

    private void themainpageMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_themainpageMouseExited
        if (!isLight()) {
            if (themainpage.getForeground().equals(Color.decode("#29AA68"))) {
                themainpage.setForeground(Color.decode("#32D583"));
            } else {
                themainpage.setForeground(Color.decode("#29AA68"));
            }
        } else {
            if (themainpage.getForeground().equals(Color.decode("#DEFDF9"))) {
                themainpage.setForeground(Color.WHITE);
            } else {
                themainpage.setForeground(Color.decode("#DEFDF9"));
            }
        }
    }//GEN-LAST:event_themainpageMouseExited

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        Notifications.getInstance().setJFrame(this);
        if (!Date_time_picker_DARK_AR.isOpen && !Date_time_picker_LIGHT_AR.isOpen) {
            jButton1.setEnabled(false);
            countdown(jButton1, 5);
            if (isLight()) {
                Date_time_picker_LIGHT_AR m = new Date_time_picker_LIGHT_AR();
                m.setVisible(true);
                FlatMacLightLaf.setup();
                FlatLaf.updateUI();
            } else {
                Date_time_picker_DARK_AR m = new Date_time_picker_DARK_AR();
                m.setVisible(true);
                FlatMacDarkLaf.setup();
                FlatLaf.updateUI();
            }
        } else {
            Notifications.getInstance().show(Notifications.Type.WARNING, "مفتوح بالفعل");
        }
    }//GEN-LAST:event_jButton1ActionPerformed

    private void formPropertyChange(java.beans.PropertyChangeEvent evt) {//GEN-FIRST:event_formPropertyChange
    }//GEN-LAST:event_formPropertyChange

    private void meetingtimeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_meetingtimeActionPerformed
    }//GEN-LAST:event_meetingtimeActionPerformed

    private void mgrctrllistMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_mgrctrllistMouseClicked
        new Agriculture_AR().save_dimenstions(this);
        if (isLight()) {
            ManagersControllList_AR m = new ManagersControllList_AR();
            m.setLight(true);
            dispose();
            m.setVisible(true);
        } else {
            ManagersControllList_AR m = new ManagersControllList_AR();
            dispose();
            m.setLight(false);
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
        new Agriculture_AR().save_dimenstions(this);
        if (isLight()) {
            ManagerCreating_AR m = new ManagerCreating_AR();
            m.setLight(true);
            dispose();
            m.setVisible(true);
        } else {
            ManagerCreating_AR m = new ManagerCreating_AR();
            dispose();
            m.setLight(false);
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
        }    }//GEN-LAST:event_mgrcreateMouseEntered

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

    private void jComboBox2ItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_jComboBox2ItemStateChanged
        // TODO add your handling code here:
    }//GEN-LAST:event_jComboBox2ItemStateChanged

    private void jComboBox2MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jComboBox2MouseClicked
        // TODO add your handling code here:
    }//GEN-LAST:event_jComboBox2MouseClicked

    private void jComboBox2MouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jComboBox2MouseEntered
        // TODO add your handling code here:
    }//GEN-LAST:event_jComboBox2MouseEntered

    private void jComboBox2MouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jComboBox2MouseExited
        // TODO add your handling code here:
    }//GEN-LAST:event_jComboBox2MouseExited

    private void jComboBox2MouseReleased(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jComboBox2MouseReleased
        // TODO add your handling code here:
    }//GEN-LAST:event_jComboBox2MouseReleased

    private void formWindowGainedFocus(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_formWindowGainedFocus
//        this.requestFocus();
    }//GEN-LAST:event_formWindowGainedFocus

    private void formFocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_formFocusGained
//        this.requestFocus();
    }//GEN-LAST:event_formFocusGained

    private void formFocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_formFocusLost
//        this.requestFocus();
    }//GEN-LAST:event_formFocusLost

    private void formWindowLostFocus(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_formWindowLostFocus
//        this.requestFocus();
    }//GEN-LAST:event_formWindowLostFocus

    private void TagifyActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_TagifyActionPerformed
        Notifications.getInstance().setJFrame(this);
        if (!tagify_AR.isOpen) {
            Tagify.setEnabled(false);
            countdown(Tagify, 5);
            if (isLight()) {
                tagify_AR m = new tagify_AR();
                m.setLight(true);
                m.setVisible(true);
            } else {
                tagify_AR m = new tagify_AR();
                m.setLight(false);
                m.setVisible(true);
            }
        } else {
            Notifications.getInstance().show(Notifications.Type.ERROR, "مفتوح بالفعل");
        }
    }//GEN-LAST:event_TagifyActionPerformed

    private void selectedFActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_selectedFActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_selectedFActionPerformed

    private void selectedFMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_selectedFMouseClicked
        Notifications.getInstance().setJFrame(this);

        if (SwingUtilities.isLeftMouseButton(evt)) {
            String existingFile = selectedF.getText();
            JFileChooser fileChooser = new JFileChooser();
            int returnValue = fileChooser.showOpenDialog(null);
            if (returnValue == JFileChooser.APPROVE_OPTION) {
                // Add the selected file name to the existing list model
                File selectedFile = fileChooser.getSelectedFile();
                globalFile = selectedFile;
                System.out.println(globalFile);
                if (existingFile.equals(selectedFile.getName().substring(0, selectedFile.getName().length() - 4))) {
                    Notifications.getInstance().show(Notifications.Type.ERROR, "الملف مفتوح بالفعل");
                } else {
                    if (isPDFFile(selectedFile)) {
                        selectedF.setText(selectedFile.getName().substring(0, selectedFile.getName().length() - 4));
                    } else {
                        Notifications.getInstance().show(Notifications.Type.WARNING, "يمكنك اضافة ملف من نوع PDF فقط");
                    }
                }
            }
        }

    }//GEN-LAST:event_selectedFMouseClicked

    private void formWindowClosing(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_formWindowClosing
        save_language();
        if (isLight()) {
            saveMode("Light");
        } else {
            saveMode("Dark");
        }
    }//GEN-LAST:event_formWindowClosing

    private void jButton4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton4ActionPerformed
        delete();
    }//GEN-LAST:event_jButton4ActionPerformed

    private void tableMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tableMouseClicked
        theMainPageFileLink = null;
    }//GEN-LAST:event_tableMouseClicked

    public final void delete() {
        meetingdate.setText("");
        meetingtime.setText("");
        meetingtopic.setText("");
        address.setText("");
        comments.setText("");
        eorp.setText("");
        selectedF.setText("");
        GlobalManagerID = 0;
        GlobalManagerName = null;
        globalFile = null;
        GlobalMeetingID = 0;
        theMainPageFileLink = null;
        insideRB.setSelected(false);
        outsideRB.setSelected(false);
        for (int i = 0; i < managersIds.length; i++) {
            managersIds[i] = null;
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

    public static boolean isPDFFile(File file) {
        String fileName = file.getName();
        int lastIndex = fileName.lastIndexOf('.');
        if (lastIndex != -1) {
            String extension = fileName.substring(lastIndex + 1);
            return extension.equalsIgnoreCase("pdf");
        }
        return false;
    }

    private void enableFileDrop(Component component) {
        DropTarget dropTarget = new DropTarget(component, DnDConstants.ACTION_COPY_OR_MOVE, new DropTargetAdapter() {
            @Override
            public void drop(DropTargetDropEvent dtde) {
                dtde.acceptDrop(DnDConstants.ACTION_COPY_OR_MOVE);
                Transferable transferable = dtde.getTransferable();
                if (transferable.isDataFlavorSupported(DataFlavor.javaFileListFlavor)) {
                    try {
                        List<File> fileList = (List<File>) transferable.getTransferData(DataFlavor.javaFileListFlavor);
                        for (File file : fileList) {
                            if (file.equals(file.getName().substring(0, file.getName().length() - 4))) {
                                Notifications.getInstance().show(Notifications.Type.ERROR, "مضاف بالفعل");
                            } else {
                                if (isPDFFile(file)) {
                                    globalFile = file.getAbsoluteFile();
                                    selectedF.setText(file.getName().substring(0, file.getName().length() - 4));
                                } else {
                                    Notifications.getInstance().show(Notifications.Type.WARNING, "يمكنك فقط إضافة ملف PDF");
                                }
                            }
                        }
                    } catch (UnsupportedFlavorException | IOException e) {
                        e.printStackTrace();
                    }
                }
                glassPane.setVisible(false);
            }

            @Override
            public void dragEnter(DropTargetDragEvent dtde) {
                glassPane.setVisible(true);
            }

            @Override
            public void dragExit(DropTargetEvent dte) {
                glassPane.setVisible(false);
            }
        });

        component.setDropTarget(dropTarget);

        // If the component is a container, set drop target for all its children recursively
        if (component instanceof Container) {
            for (Component child : ((Container) component).getComponents()) {
                enableFileDrop(child);
            }
        }
    }

    private class GlassPane extends JPanel {

        private final String MESSAGE = "ضع الملف هنا";
        private final Font FONT = new Font(Font.SANS_SERIF, Font.BOLD, 22);

        public GlassPane() {
            setOpaque(false);
            setLayout(new BorderLayout());
            JLabel glassLabel = new JLabel(MESSAGE);
            glassLabel.setFont(FONT);
            glassLabel.setHorizontalAlignment(SwingConstants.CENTER);
            glassLabel.setVerticalAlignment(SwingConstants.CENTER);
            add(glassLabel, BorderLayout.CENTER);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            g.setColor(new Color(255, 255, 255, 100)); // Semi-transparent white
            g.fillRect(0, 0, getWidth(), getHeight());
        }
    }

    private void showPopupMenu(MouseEvent e) {
        JPopupMenu popupMenu = new JPopupMenu();
        // Create a "Delete" menu item
        JMenuItem deleteItem = new JMenuItem("حذف");
        JMenuItem open = new JMenuItem("فتح");

        deleteItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Clear the text field
                selectedF.setText("");
                globalFile = null;
                System.out.println("globalfile" + globalFile);
            }
        });
        open.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Clear the text field
                if (theMainPageFileLink == null) {
                    int selectedRow = table.getSelectedRow();
                    if (!selectedF.getText().equals("")) {
                        if (selectedRow >= 0) {
                            StringBuilder link = new StringBuilder();
                            link.append(getLink(selectedRow));
                            if (selectedF.getText().equals("لا يوجد ملف")) {
                                Notifications.getInstance().show(Notifications.Type.ERROR, "لا يوجد ملف");
                            } else {
                                openURL(link.toString());
                            }
                        }
                    } else {
                        Notifications.getInstance().show(Notifications.Type.ERROR, "لا يوجد ملف");
                    }
                } else {
                    System.out.println(theMainPageFileLink);
                    if (theMainPageFileLink.equals("لا يوجد ملف") || theMainPageFileLink.equals("")) {
                        Notifications.getInstance().show(Notifications.Type.ERROR, "لا يوجد ملف");
                    } else {
                        openURL(theMainPageFileLink);
                    }
                }
            }
        });

        // Add the "Delete" menu item to the popup menu
        popupMenu.add(deleteItem);
        popupMenu.add(open);

        // Display the popup menu at the location of the mouse event
        popupMenu.show(selectedF, e.getX(), e.getY());
    }

    public static void openURL(String url) {
        try {
            Desktop.getDesktop().browse(new URI(url));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static <T> T[] removeNulls(T[] array) {
        // Count non-null elements
        int count = 0;
        for (T element : array) {
            if (element != null) {
                count++;
            }
        }

        // Create a new array without nulls
        @SuppressWarnings("unchecked")
        T[] newArray = (T[]) new Object[count]; // Creating a new array of the same type

        // Copy non-null elements to the new array
        int index = 0;
        for (T element : array) {
            if (element != null) {
                newArray[index++] = element;
            }
        }

        return newArray;
    }

    public static boolean arrayNotEmpty(Object[] arr) {
        return arr != null && arr.length > 0;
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
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(MainPage_AR.class
                    .getName()).log(java.util.logging.Level.SEVERE, null, ex);

        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(MainPage_AR.class
                    .getName()).log(java.util.logging.Level.SEVERE, null, ex);

        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(MainPage_AR.class
                    .getName()).log(java.util.logging.Level.SEVERE, null, ex);

        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(MainPage_AR.class
                    .getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new MainPage_AR().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton Tagify;
    public static textfield.TextField address;
    public static button_bardo.button button1;
    private javax.swing.ButtonGroup buttonGroup1;
    public static textfield.TextField comments;
    public static textfield.TextField eorp;
    public static javax.swing.JRadioButton insideRB;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton4;
    private javax.swing.JCheckBox jCheckBox1;
    public static javax.swing.JComboBox<String> jComboBox1;
    public static javax.swing.JComboBox<String> jComboBox2;
    public static javax.swing.JPanel jPanel1;
    public static javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane1;
    public static javax.swing.JSeparator jSeparator1;
    public static javax.swing.JSeparator jSeparator2;
    public static javax.swing.JSeparator jSeparator3;
    private javax.swing.JLabel ll;
    private javax.swing.JLabel logout;
    public static textfield.TextField meetingdate;
    public static textfield.TextField meetingtime;
    public static textfield.TextField meetingtopic;
    public static javax.swing.JLabel mgrcreate;
    public static javax.swing.JLabel mgrctrllist;
    public static javax.swing.JRadioButton outsideRB;
    public static javax.swing.JTextField selectedF;
    private javax.swing.JLabel settings;
    public static javax.swing.JTable table;
    public static javax.swing.JLabel themainpage;
    // End of variables declaration//GEN-END:variables
}
