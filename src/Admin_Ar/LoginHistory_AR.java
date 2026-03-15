package Admin_Ar;

import Admin.*;
import agricaltural_Ar_new.Login_AR;
import agriculture.*;
import com.formdev.flatlaf.FlatClientProperties;
import java.awt.Color;
import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.themes.FlatMacDarkLaf;
import com.formdev.flatlaf.themes.FlatMacLightLaf;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import javax.swing.table.DefaultTableModel;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import javaswingdev.message.MessageDialog;
import javaswingdev.message.MessageDialog1;
import javax.swing.RowFilter;
import javax.swing.table.TableRowSorter;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 *
 * @author zeyad
 */
public class LoginHistory_AR extends javax.swing.JFrame {

    /**
     * Creates new form TheMainPage_AD
     */
    private static HttpURLConnection connection;

    int frame_width, frame_height, position_x, position_y;
    public boolean light = false;

    public boolean isLight() {
        return light;
    }

    public void setLight(boolean light) {
        this.light = light;
    }

    public LoginHistory_AR() {
        initComponents();
        //make table color like the background 
        ManagersTable.setBackground(Color.decode("#272A37"));
        SecretaryTable.setBackground(Color.decode("#272A37"));
        //flatlaf settings and maximized screen 
        new Agriculture().frame_size(this, frame_width, frame_height, position_x, position_y);
        new Agriculture().flatlaf_setting(this);
        FlatMacDarkLaf.setup();
        FlatLaf.updateUI();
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
        eorp.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "ابحث بأسم المستخدم");
        eorp2.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "ابحث بأسم المستخدم");
    }

    public void searchAndDisplayResults(String searchText) {
        DefaultTableModel model = (DefaultTableModel) ManagersTable.getModel();
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        ManagersTable.setRowSorter(sorter);

        RowFilter<DefaultTableModel, Object> rf = null;
        try {
            // Apply the search filter only to the first column
            rf = RowFilter.regexFilter("(?i)" + searchText, 3); // 0 represents the first column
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
            rf = RowFilter.regexFilter("(?i)" + searchText, 3); // 0 represents the first column
        } catch (java.util.regex.PatternSyntaxException e) {
            return;
        }
        sorter.setRowFilter(rf);
    }

    class Tableinsert extends Thread {

        public void run() {
            if (Agriculture.isConnected()) {
                try {
                    URL url = new URL(Agriculture.domain + "/dashboard/getLoginHistory");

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
                    JSONArray jsonArray = jsonResponse.getJSONArray("history");

                    DefaultTableModel dtm = (DefaultTableModel) ManagersTable.getModel();
                    DefaultTableModel dtm2 = (DefaultTableModel) SecretaryTable.getModel();
                    // Iterate over the JSON array
                    dtm.setNumRows(0);
                    dtm2.setNumRows(0);
                    for (int i = 0; i < jsonArray.length(); i++) {
                        JSONObject jsonObject = jsonArray.getJSONObject(i);

                        try {
                            // Extracting data
                            int id = jsonObject.getInt("id");
                            boolean isValid = jsonObject.getBoolean("isValid");
                            String agent = jsonObject.getString("agent");
                            String role = jsonObject.getString("role");
                            String createdAt;
                            if (jsonObject.has("createdAt") && !jsonObject.isNull("createdAt")) {
                                Object createdAtValue = jsonObject.get("createdAt");
                                if (createdAtValue instanceof String) {
                                    createdAt = (String) createdAtValue;
                                } else {
                                    createdAt = ""; // Set to empty string if not a string
                                }
                            } else {
                                createdAt = ""; // Set to empty string if not present or null
                            }
                            String updatedAt = jsonObject.has("updatedAt") ? jsonObject.getString("updatedAt") : "";
                            if (role.equals("Manager")) {
                                JSONObject secretaryObject = jsonObject.optJSONObject("Manager");
                                String email = secretaryObject != null ? secretaryObject.getString("E_mail") : "";
                                String secretaryFirstName = secretaryObject != null ? secretaryObject.getString("first_name") : "";
                                String secretaryLastName = secretaryObject != null ? secretaryObject.getString("last_name") : "";
                                String userName = secretaryObject != null ? secretaryObject.getString("UserName") : "";
                                String secretaryCreatedAt = secretaryObject != null ? secretaryObject.getString("createdAt") : "";
                                String secretaryUpdatedAt = secretaryObject != null ? secretaryObject.getString("updatedAt") : "";
                                // Add data to table
                                secretaryCreatedAt = secretaryCreatedAt.replace('T', ' ');
                                secretaryUpdatedAt = secretaryUpdatedAt.replace('T', ' ');
                                Object[] rowData = {
                                    role,
                                    secretaryFirstName,
                                    secretaryLastName,
                                    userName,
                                    email,
                                    secretaryCreatedAt,
                                    secretaryUpdatedAt,
                                    agent,};
                                dtm.addRow(rowData);
                            } else if (role.equals("Secertary")) {
                                JSONObject secretaryObject = jsonObject.optJSONObject("Secretary");
                                int secretaryIdFromObject = secretaryObject != null ? secretaryObject.getInt("secretary_id") : -1;
                                boolean acceptedAcc = secretaryObject != null ? secretaryObject.getBoolean("Accepted_Acc") : false;
                                String email = secretaryObject != null ? secretaryObject.getString("E_mail") : "";
                                String secretaryFirstName = secretaryObject != null ? secretaryObject.getString("first_name") : "";
                                String secretaryLastName = secretaryObject != null ? secretaryObject.getString("last_name") : "";
                                String userName = secretaryObject != null ? secretaryObject.getString("UserName") : "";
                                String secretaryCreatedAt = secretaryObject != null ? secretaryObject.getString("createdAt") : "";
                                String secretaryUpdatedAt = secretaryObject != null ? secretaryObject.getString("updatedAt") : "";
                                // Add data to table
                                secretaryCreatedAt = secretaryCreatedAt.replace('T', ' ');
                                secretaryUpdatedAt = secretaryUpdatedAt.replace('T', ' ');
                                Object[] rowData = {
                                    role,
                                    secretaryFirstName,
                                    secretaryLastName,
                                    userName,
                                    email,
                                    secretaryCreatedAt,
                                    secretaryUpdatedAt,
                                    agent,};
                                dtm2.addRow(rowData);
                            }
                        } catch (JSONException e) {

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
        RecoveryPage = new javax.swing.JLabel();
        jSeparator5 = new javax.swing.JSeparator();
        jSeparator2 = new javax.swing.JSeparator();
        AcceptSecForMgr = new javax.swing.JLabel();
        jTabbedPane1 = new javax.swing.JTabbedPane();
        jPanel4 = new javax.swing.JPanel();
        eorp = new textfield.TextField();
        scroll2 = new javax.swing.JScrollPane();
        ManagersTable = new javax.swing.JTable();
        jPanel3 = new javax.swing.JPanel();
        eorp2 = new textfield.TextField();
        scroll3 = new javax.swing.JScrollPane();
        SecretaryTable = new javax.swing.JTable();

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
        meetings.setText("المواعيد و المعلقين");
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
        MainPage.setText("الصفحة الرئيسة");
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
        logout.setText("تسجيل الخروج");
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
                .addGap(20, 20, 20)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(AcceptSecForMgr, javax.swing.GroupLayout.PREFERRED_SIZE, 153, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addComponent(MainPage, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jSeparator4, javax.swing.GroupLayout.PREFERRED_SIZE, 121, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jSeparator5, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(RecoveryPage)
                    .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                        .addComponent(jSeparator1, javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(meetings, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jSeparator2, javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(logout, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel2Layout.createSequentialGroup()
                                .addComponent(ll)
                                .addGap(0, 0, Short.MAX_VALUE)))
                        .addGap(35, 35, 35))))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(ll)
                .addGap(44, 44, 44)
                .addComponent(meetings)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, 11, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(MainPage)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator4, javax.swing.GroupLayout.PREFERRED_SIZE, 11, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(RecoveryPage)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jSeparator5, javax.swing.GroupLayout.PREFERRED_SIZE, 11, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(AcceptSecForMgr)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jSeparator2, javax.swing.GroupLayout.PREFERRED_SIZE, 11, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(logout)
                .addGap(35, 35, 35))
        );

        jPanel4.setBackground(new java.awt.Color(39, 42, 55));

        eorp.setBackground(new java.awt.Color(50, 54, 68));
        eorp.setForeground(new java.awt.Color(126, 126, 190));
        eorp.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                eorpActionPerformed(evt);
            }
        });

        ManagersTable.setBackground(new java.awt.Color(39, 42, 55));
        ManagersTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "المسمى الوظيفى", "الاسم الأول", "الأسم الاخير", "أسم المستخدم", "البريد الإلكتروني", "تاريخ الإنشاء", "تاريخ التعديل", "أسم الجهاز"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false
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

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap(121, Short.MAX_VALUE)
                .addComponent(eorp, javax.swing.GroupLayout.PREFERRED_SIZE, 1112, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(107, Short.MAX_VALUE))
            .addComponent(scroll2, javax.swing.GroupLayout.DEFAULT_SIZE, 1340, Short.MAX_VALUE)
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(eorp, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(scroll2, javax.swing.GroupLayout.PREFERRED_SIZE, 712, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(14, Short.MAX_VALUE))
        );

        jTabbedPane1.addTab("المديرين", jPanel4);

        jPanel3.setBackground(new java.awt.Color(39, 42, 55));

        eorp2.setBackground(new java.awt.Color(50, 54, 68));
        eorp2.setForeground(new java.awt.Color(126, 126, 190));
        eorp2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                eorp2ActionPerformed(evt);
            }
        });

        SecretaryTable.setBackground(new java.awt.Color(39, 42, 55));
        SecretaryTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "المسمى الوظيفى", "الاسم الأول", "الأسم الاخير", "أسم المستخدم", "البريد الإلكتروني", "تاريخ الإنشاء", "تاريخ التعديل", "أسم الجهاز"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false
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
        scroll3.setViewportView(SecretaryTable);

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                .addContainerGap(131, Short.MAX_VALUE)
                .addComponent(eorp2, javax.swing.GroupLayout.PREFERRED_SIZE, 1112, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(97, 97, 97))
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(scroll3, javax.swing.GroupLayout.DEFAULT_SIZE, 1328, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(eorp2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(32, 32, 32)
                .addComponent(scroll3, javax.swing.GroupLayout.PREFERRED_SIZE, 712, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        jTabbedPane1.addTab("السكرتارية ", jPanel3);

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

    private void formWindowOpened(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_formWindowOpened

        if (isLight()) {
            FlatMacLightLaf.setup();
            FlatLaf.updateUI();
            jPanel1.setBackground(Color.decode("#DEFDF9"));
            jPanel3.setBackground(Color.decode("#DEFDF9"));
            jPanel4.setBackground(Color.decode("#DEFDF9"));
            jPanel2.setBackground(Color.decode("#28aa68"));
            eorp.setBackground(Color.WHITE);
            eorp2.setBackground(Color.WHITE);
            meetings.setForeground(Color.decode("#DEFDF9"));
            MainPage.setForeground(Color.decode("#DEFDF9"));
            RecoveryPage.setForeground(Color.decode("#DEFDF9"));
            AcceptSecForMgr.setForeground(Color.decode("#DEFDF9"));
            jSeparator1.setForeground(Color.decode("#DEFDF9"));
            jSeparator4.setForeground(Color.decode("#DEFDF9"));
            jSeparator5.setForeground(Color.decode("#DEFDF9"));
            ManagersTable.setBackground(jPanel1.getBackground());
            SecretaryTable.setBackground(jPanel1.getBackground());
        }
//
        new Tableinsert().start();
//
//        getUniqueData gu = new getUniqueData();
//        gu.start();
//
    }//GEN-LAST:event_formWindowOpened

    private void meetingsMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_meetingsMouseClicked
        dispose();
        if (isLight()) {
            show_AR s = new show_AR();
            s.setVisible(true);
            s.setLight(true);
        } else {
            show_AR s = new show_AR();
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
            TheMainPage_AD_AR s = new TheMainPage_AD_AR();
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
            obj.showMessage("تسجيل خروج ؟", "هل أنت متأكد من أنك تريد المغادرة ؟،\n ستفقد كل أعمالك؟");
            if (obj.getMessageType() == MessageDialog1.MessageType.OK) {
                this.dispose();
                Login l = new Login();
                l.setLight(true);
                l.setVisible(true);
            } else {
            }
        } else {
            MessageDialog obj = new MessageDialog(this);
            obj.showMessage("تسجيل خروج ؟", "هل أنت متأكد من أنك تريد المغادرة ؟،\n ستفقد كل أعمالك؟");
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

    private void SecretaryTableMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_SecretaryTableMouseClicked
        // TODO add your handling code here:
    }//GEN-LAST:event_SecretaryTableMouseClicked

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
                new LoginHistory_AR().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel AcceptSecForMgr;
    public static javax.swing.JLabel MainPage;
    private javax.swing.JTable ManagersTable;
    public static javax.swing.JLabel RecoveryPage;
    private javax.swing.JTable SecretaryTable;
    private textfield.TextField eorp;
    private textfield.TextField eorp2;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JSeparator jSeparator2;
    public static javax.swing.JSeparator jSeparator4;
    public static javax.swing.JSeparator jSeparator5;
    private javax.swing.JTabbedPane jTabbedPane1;
    private javax.swing.JLabel ll;
    private javax.swing.JLabel logout;
    private javax.swing.JLabel meetings;
    private javax.swing.JScrollPane scroll2;
    private javax.swing.JScrollPane scroll3;
    // End of variables declaration//GEN-END:variables
}
