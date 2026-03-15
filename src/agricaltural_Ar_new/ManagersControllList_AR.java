package agricaltural_Ar_new;

import agriculture.*;
import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.themes.FlatMacDarkLaf;
import com.formdev.flatlaf.themes.FlatMacLightLaf;
import java.awt.Color;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javaswingdev.message.MessageDialog;
import javaswingdev.message.MessageDialog1;
import javax.swing.JMenuItem;
import javax.swing.table.DefaultTableModel;
import org.json.JSONArray;
import org.json.JSONObject;
import raven.toast.Notifications;

public class ManagersControllList_AR extends javax.swing.JFrame {

    private static HttpURLConnection connection;
    public String password;
    private JMenuItem deleteuser;
    int frame_width, frame_height, position_x, position_y;
    public static boolean light = false;

    public boolean isLight() {
        return light;
    }

    public void setLight(boolean light) {
        this.light = light;
    }

    public ManagersControllList_AR() {
        initComponents();
        new Agriculture().frame_size(this, frame_width, frame_height, position_x, position_y);
        new Agriculture().flatlaf_setting(this);
        FlatMacDarkLaf.setup();
        FlatLaf.updateUI();
        gmail.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "البريد الالكتروني للمدير");
//        if (isLight() == true) {
//            FlatMacLightLaf.setup();
//            FlatLaf.updateUI();
//            button2.setForeground(Color.decode("#DEFDF9"));
//            button2.setBorderColor(Color.decode("#DEFDF9"));
//            jPanel1.setBackground(Color.decode("#DEFDF9"));
//            jPanel2.setBackground(Color.decode("#28aa68"));
//            un1.setBackground(Color.WHITE);
//            themainpage.setForeground(Color.decode("#DEFDF9"));
//            jSeparator1.setForeground(Color.decode("#DEFDF9"));
//            jTable1.setBackground(Color.decode("#DEFDF9"));
//            jTable1.setForeground(Color.BLACK);
//        }
    }

    class Tableinsert extends Thread {

        public void run() {
            //database code
            if (Agriculture.isConnected()) {
                try {
                    URL url = new URL(Agriculture.domain + "/secretary/getSecManagers");
                    HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                    connection.setRequestMethod("GET");
                    connection.setRequestProperty("token", Login_AR.getToken());

                    int responseCode = connection.getResponseCode();
                    System.out.println("Response Code: " + responseCode);

                    BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                    StringBuffer response = new StringBuffer();
                    String inputLine;
                    while ((inputLine = in.readLine()) != null) {
                        response.append(inputLine);
                    }
                    in.close();

                    System.out.println("Response: " + response.toString());
                    JSONObject jsonResponse = new JSONObject(response.toString());
                    JSONArray meetingsArray = jsonResponse.getJSONArray("managers");

                    DefaultTableModel dtm = (DefaultTableModel) jTable1.getModel();
                    dtm.setNumRows(0); // Clear existing rows
                    for (int i = 0; i < meetingsArray.length(); i++) {
                        JSONObject meetingObject = meetingsArray.getJSONObject(i);
                        Object[] rowData = {
                            meetingObject.getString("first_name"),
                            meetingObject.getString("last_name"),
                            meetingObject.getString("UserName"),
                            meetingObject.getString("E_mail")
                        };
                        dtm.addRow(rowData);
                    }
                    // Set the flag to true to indicate that data has been fetched
                } catch (Exception e) {
                    System.out.println(e);
                }
            } else {
                Notifications.getInstance().show(Notifications.Type.ERROR, "لا يوجد أتصال بالأنترنت");
            }
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        buttonGroup1 = new javax.swing.ButtonGroup();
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
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jPanel3 = new javax.swing.JPanel();
        button2 = new button_bardo.button();
        gmail = new textfield.TextField();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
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

        mainpage.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        mainpage.setForeground(new java.awt.Color(50, 213, 131));
        mainpage.setText("الصفحة الرئيسيه");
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
        mgrctrllist.setText("صفحة التعديل");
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
                    .addComponent(logout)
                    .addComponent(mainpage, javax.swing.GroupLayout.PREFERRED_SIZE, 139, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, 109, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addComponent(mgrcreate, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jSeparator4, javax.swing.GroupLayout.PREFERRED_SIZE, 139, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(mgrctrllist, javax.swing.GroupLayout.PREFERRED_SIZE, 139, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jSeparator5, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(ll))
                .addContainerGap(40, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(ll)
                .addGap(18, 18, 18)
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
                .addGap(28, 28, 28))
        );

        jTable1.setBackground(new java.awt.Color(39, 42, 55));
        jTable1.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jTable1.setForeground(new java.awt.Color(204, 204, 204));
        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "الاسم الاول", "الاسم الاخير", "اسم المستخدم", "البريد الالكتروني"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jTable1.setSelectionBackground(new java.awt.Color(102, 102, 102));
        jScrollPane1.setViewportView(jTable1);

        jPanel3.setBackground(new java.awt.Color(39, 42, 55));

        button2.setText("اضافة مدير");
        button2.setBorderColor(new java.awt.Color(39, 42, 55));
        button2.setBorderPainted(false);
        button2.setColor(new java.awt.Color(50, 213, 131));
        button2.setColorClick(new java.awt.Color(31, 128, 78));
        button2.setColorOver(new java.awt.Color(41, 170, 104));
        button2.setRadius(35);
        button2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                button2ActionPerformed(evt);
            }
        });

        gmail.setBackground(new java.awt.Color(50, 54, 68));
        gmail.setForeground(new java.awt.Color(126, 126, 190));
        gmail.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                gmailActionPerformed(evt);
            }
        });
        gmail.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                gmailKeyReleased(evt);
            }
        });

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap(91, Short.MAX_VALUE)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                        .addComponent(button2, javax.swing.GroupLayout.PREFERRED_SIZE, 258, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(164, 164, 164))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                        .addComponent(gmail, javax.swing.GroupLayout.PREFERRED_SIZE, 415, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap(89, Short.MAX_VALUE))))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(gmail, javax.swing.GroupLayout.PREFERRED_SIZE, 49, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 8, Short.MAX_VALUE)
                .addComponent(button2, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(0, 260, Short.MAX_VALUE)
                        .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 283, Short.MAX_VALUE)))
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap(185, Short.MAX_VALUE)
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(37, 37, 37)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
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
    }// </editor-fold>//GEN-END:initComponents

    private void formWindowOpened(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_formWindowOpened
        if (isLight() == true) {
            FlatMacLightLaf.setup();
            FlatLaf.updateUI();
            button2.setForeground(Color.decode("#DEFDF9"));
            button2.setBorderColor(Color.decode("#DEFDF9"));
            jPanel1.setBackground(Color.decode("#DEFDF9"));
            jPanel3.setBackground(Color.decode("#DEFDF9"));
            jPanel2.setBackground(Color.decode("#28aa68"));
            gmail.setBackground(Color.WHITE);
            jTable1.setForeground(Color.decode("#DEFDF9"));
            mainpage.setForeground(Color.decode("#DEFDF9"));
            mgrctrllist.setForeground(Color.decode("#DEFDF9"));
            mgrcreate.setForeground(Color.decode("#DEFDF9"));
            jSeparator1.setForeground(Color.decode("#DEFDF9"));
            jSeparator5.setForeground(Color.decode("#DEFDF9"));
            jSeparator4.setForeground(Color.decode("#DEFDF9"));
            jTable1.setBackground(Color.decode("#DEFDF9"));
            jTable1.setForeground(Color.BLACK);
        }
        Tableinsert t = new Tableinsert();
        t.start();
    }//GEN-LAST:event_formWindowOpened

    private void formPropertyChange(java.beans.PropertyChangeEvent evt) {//GEN-FIRST:event_formPropertyChange
    }//GEN-LAST:event_formPropertyChange

    class mgrCtrlListThread extends Thread {

        public void run() {
            if (Agriculture.isConnected()) {
                try {
                    // API endpoint URL
                    String endpointUrl = Agriculture.domain + "/secretary/addExistingManager";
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
                    requestBody.put("E_mail", gmail.getText().toString());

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
                        System.out.println("Success: " + success);
                        String message = jsonResponse.getString("message");
                        // Show notification based on response
                        String arr[] = message.split(",");
                        String word = arr[0];
                        if (success) {
                            if ("Manager Added Successfully To Your Account".equals(word)) {
                                Notifications.getInstance().show(Notifications.Type.SUCCESS, 3000, "برجاء انتظار حتي يتم قبول طلبك");
                                new Tableinsert().start();
                            } else {
                                Notifications.getInstance().show(Notifications.Type.SUCCESS, message);
                                new Tableinsert().start();
                            }
                        } else {
                            if ("Manager Not Found".equals(word)) {
                                Notifications.getInstance().show(Notifications.Type.ERROR, "الرجاء التاكد من صحة الحساب");
                            } else if ("You Are Already Secretary  For This Manager".equals(word)) {
                                Notifications.getInstance().show(Notifications.Type.ERROR, "أنت بالفعل سكرتير لهذا المدير");
                            } else {
                                Notifications.getInstance().show(Notifications.Type.ERROR, message);
                            }
                        }
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            } else {
                Notifications.getInstance().show(Notifications.Type.ERROR, "لا يوجد أتصال بالأنترنت");
            }
        }
    }

    private void button2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_button2ActionPerformed
        if (Agriculture.isConnected()) {
            if (gmail.getText().equals("")) {
                Notifications.getInstance().show(Notifications.Type.WARNING, "برجاء إدخال بريد إلكتروني");
            } else {
                if (gmail.getShadowColor() == Color.RED) {
                    Notifications.getInstance().show(Notifications.Type.ERROR, "برجاء إدخال بريد إلكتروني صحيح");
                } else {
                    new mgrCtrlListThread().start();
                }
            }
        } else {
            Notifications.getInstance().show(Notifications.Type.ERROR, "لا يوجد أتصال بالأنترنت");
        }
    }//GEN-LAST:event_button2ActionPerformed

    private void gmailActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_gmailActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_gmailActionPerformed

    private void mainpageMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_mainpageMouseClicked
        if (isLight()) {
            TheMainPage_AR m = new TheMainPage_AR();
            m.setLight(true);
            dispose();
            m.setVisible(true);
        } else {
            TheMainPage_AR m = new TheMainPage_AR();
            dispose();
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
            MainPage_AR m = new MainPage_AR();
            m.setLight(true);
            dispose();
            m.setVisible(true);
        } else {
            MainPage_AR m = new MainPage_AR();
            m.setLight(false);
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
            m.setLight(false);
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

    private void formWindowClosing(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_formWindowClosing
        save_language();
        if (isLight()) {
            saveMode("Light");
        } else {
            saveMode("Dark");
        }
    }//GEN-LAST:event_formWindowClosing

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

    private void gmailKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_gmailKeyReleased
        if (gmail.getText().equals("")) {
            gmail.setShadowColor(Color.decode("#32D583"));
        } else {
            String regex = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$";
            Pattern pattern = Pattern.compile(regex);
            Matcher matcher = pattern.matcher(gmail.getText());
            if (matcher.matches()) {
                gmail.setShadowColor(Color.decode("#32D583"));
            } else {
                gmail.setShadowColor(Color.red);
            }
        }
    }//GEN-LAST:event_gmailKeyReleased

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
            java.util.logging.Logger.getLogger(ManagersControllList_AR.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(ManagersControllList_AR.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(ManagersControllList_AR.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(ManagersControllList_AR.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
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
                new ManagersControllList_AR().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    public static button_bardo.button button2;
    private javax.swing.ButtonGroup buttonGroup1;
    public static textfield.TextField gmail;
    public static javax.swing.JPanel jPanel1;
    public static javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JSeparator jSeparator1;
    public static javax.swing.JSeparator jSeparator4;
    public static javax.swing.JSeparator jSeparator5;
    public static javax.swing.JTable jTable1;
    private javax.swing.JLabel ll;
    private javax.swing.JLabel logout;
    private javax.swing.JLabel mainpage;
    public static javax.swing.JLabel mgrcreate;
    public static javax.swing.JLabel mgrctrllist;
    // End of variables declaration//GEN-END:variables
}
