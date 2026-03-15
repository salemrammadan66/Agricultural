package Admin_Ar;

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
import java.util.HashMap;
import java.util.Map;
import javaswingdev.message.MessageDialog;
import javaswingdev.message.MessageDialog1;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableRowSorter;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import raven.toast.Notifications;

/**
 *
 * @author zeyad
 */
public class AccecptSecretaryManager_AR extends javax.swing.JFrame {

    /**
     * Creates new form TheMainPage
     */
    int frame_width, frame_height, position_x, position_y;
    public String password;
    private JMenuItem Accept;
    private JMenuItem Reject;
    private JMenuItem Delete;

    private final Map<Integer, Integer> requestId;

    public void addReqId(int rowNumber, int id) {
        if (requestId != null) {
            requestId.put(rowNumber, id);
        } else {
            // Handle the case when mgrId is null
            // For example, you can log an error message or throw an exception
            System.err.println("secId is null");
        }
    }

    // Method to get the link for a specific row number
    public int getReqId(int rowNumber) {
        return requestId.get(rowNumber);
    }

    public boolean light = false;

    public boolean isLight() {
        return light;
    }

    public void setLight(boolean light) {
        this.light = light;
    }

    public AccecptSecretaryManager_AR() {
        initComponents();
        //flatlaf settings and maximized screen
        new Agriculture().frame_size(this, frame_width, frame_height, position_x, position_y);
        new Agriculture().flatlaf_setting(this);
        FlatMacDarkLaf.setup();
        FlatLaf.updateUI();
        requestId = new HashMap<>();
        clickOnRowSetting();
        eorp.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                String searchText = eorp.getText().trim();
                searchAndDisplayResults(searchText);
                DefaultTableModel model = (DefaultTableModel) SECforMGR_Table.getModel();
                try {
                    if (model.getRowCount() > 0 && model.getColumnCount() > 0) {
                        String x = (String) SECforMGR_Table.getValueAt(0, 0);
                        String date = (String) SECforMGR_Table.getValueAt(0, 2);
                    } else {
                        // Handle case when no data is returned
                        eorp.setShadowColor(Color.red);
                    }
                } catch (Exception ex) {
                    System.out.println(ex);
                }
            }
        });
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        SECforMGR_Table.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        eorp.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "ابحث بالاسم");

    }

    public void searchAndDisplayResults(String searchText) {
        DefaultTableModel model = (DefaultTableModel) SECforMGR_Table.getModel();
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        SECforMGR_Table.setRowSorter(sorter);

        RowFilter<DefaultTableModel, Object> rf = null;
        try {
            // Apply the search filter only to the first column
            rf = RowFilter.regexFilter("(?i)" + searchText, 0); // 0 represents the first column
        } catch (java.util.regex.PatternSyntaxException e) {
            return;
        }
        sorter.setRowFilter(rf);
    }

    class test extends Thread {

        public void run() {
            if (Agriculture.isConnected()) {
                try {

                    URL url = new URL(Agriculture.domain + "/dashboard/getNotAcceptesSecToManager");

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
                    in.close();
                    System.out.println("Response not SEC TO MGR: " + response.toString()); // Debugging output

                    JSONObject jsonResponse = new JSONObject(response.toString());
                    JSONArray secertaryManagers = jsonResponse.getJSONArray("secertary_managers");
                    DefaultTableModel dtm = (DefaultTableModel) SECforMGR_Table.getModel();

                    // Iterate over the meetings array
                    int counter = -1;
                    dtm.setNumRows(0);
                    for (int i = 0; i < secertaryManagers.length(); i++) {
                        JSONObject secertaryManager = secertaryManagers.getJSONObject(i);
                        int id = secertaryManager.getInt("id");

                        JSONObject secretary = secertaryManager.getJSONObject("Secretary");
                        String secretaryFirstName = secretary.getString("first_name");
                        String secretaryLastName = secretary.getString("last_name");

                        JSONObject manager = secertaryManager.getJSONObject("Manager");
                        String managerFirstName = manager.getString("first_name");
                        String managerLastName = manager.getString("last_name");

                        String message = " " + managerFirstName + " " + managerLastName + " "
                                + " يريد أن يكون سكرتير للمدير "
                                + " " + secretaryFirstName + " " + secretaryLastName + " ";

                        counter++;
                        Object[] rowData = {
                            message.toUpperCase()
                        };
                        dtm.addRow(rowData);
                        addReqId(counter, id);
                    }

                    // Get values from JSON object
                    boolean success = jsonResponse.getBoolean("success");
                    int count = jsonResponse.getInt("count");

                    // Print values
                    if (success) {
//                        waitAccSec.setText(count + "");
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

        Accept = new JMenuItem("قبول");
        Reject = new JMenuItem("رفض");

        // Add ActionListener for the "Delete" option
        Accept.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (Agriculture.isConnected()) {
                    int selectedRow = SECforMGR_Table.getSelectedRow();
                    try {

                        if (selectedRow >= 0) {

                            // API endpoint URL for delete operation
                            URL url = new URL(Agriculture.domain + "/dashboard/acceptSecToManager/" + getReqId(selectedRow));

                            // Open a connection to the URL
                            HttpURLConnection connection = (HttpURLConnection) url.openConnection();

                            // Set request method to POST
                            connection.setRequestMethod("POST");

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

                            // Print the response
                            System.out.println("Response: " + response.toString());
                            JSONObject jsonObject = new JSONObject(response.toString());

                            boolean success = jsonObject.getBoolean("success");
                            String message = jsonObject.getString("message");

                            // Show notification based on response
                            String arr[] = message.split(",");
                            String word = arr[0];
                            if (success) {
                                if ("Secretary Manager Request Accepted Successfully".equals(message)) {
                                    Notifications.getInstance().show(Notifications.Type.SUCCESS, "تم قبول طلب السكرتير بنجاح");
                                } else {
                                    Notifications.getInstance().show(Notifications.Type.SUCCESS, message);

                                }
                                new test().start();

                            } else {
                                Notifications.getInstance().show(Notifications.Type.ERROR, message);
                            }
                        } else {
                            Notifications.getInstance().show(Notifications.Type.ERROR, "NO ROW SELECTED!");
                        }
                    } catch (IOException | JSONException ex) {
                        System.out.println(ex);
                    }
                } else {
                    Notifications.getInstance().show(Notifications.Type.ERROR, "NO INTERNET CONNECTION!");
                }
            }
        });
        Reject.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Get the selected row index
                if (Agriculture.isConnected()) {
                    int selectedRow = SECforMGR_Table.getSelectedRow();
                    try {

                        if (selectedRow >= 0) {

                            // API endpoint URL for delete operation
                            URL url = new URL(Agriculture.domain + "/dashboard/rejectSecToManager/" + getReqId(selectedRow));

                            // Open a connection to the URL
                            HttpURLConnection connection = (HttpURLConnection) url.openConnection();

                            // Set request method to POST
                            connection.setRequestMethod("POST");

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

                            // Print the response
//                            System.out.println("Response: " + response.toString());
                            JSONObject jsonObject = new JSONObject(response.toString());

                            boolean success = jsonObject.getBoolean("success");
                            String message = jsonObject.getString("message");

                            // Show notification based on response
                            String arr[] = message.split(",");
                            String word = arr[0];
                            if (success) {
                                if ("Secretary Manager Request Rejected Successfully".equals(word)) {
                                    Notifications.getInstance().show(Notifications.Type.SUCCESS, "تم رفض طلب السكرتير");
                                } else {
                                    Notifications.getInstance().show(Notifications.Type.SUCCESS, message);
                                }
                                new test().start();

                            } else {
                                Notifications.getInstance().show(Notifications.Type.ERROR, message);
                            }
                        } else {
                            Notifications.getInstance().show(Notifications.Type.ERROR, "NO ROW SELECTED!");
                        }
                    } catch (IOException | JSONException ex) {
                        System.out.println(ex);
                    }
                } else {
                    Notifications.getInstance().show(Notifications.Type.ERROR, "NO INTERNET CONNECTION!");
                }
            }
        });

        // Add menu items to the popup menu
        popupMenu.add(Accept);
        popupMenu.add(Reject);

        // Attach the popup menu to the JTable
        SECforMGR_Table.setComponentPopupMenu(popupMenu);

        // Add MouseListener to the table for right-click detection
        SECforMGR_Table.addMouseListener(new MouseAdapter() {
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
        RecoverPage = new javax.swing.JLabel();
        jSeparator5 = new javax.swing.JSeparator();
        meetings = new javax.swing.JLabel();
        jSeparator2 = new javax.swing.JSeparator();
        jPanel4 = new javax.swing.JPanel();
        AddPage3 = new javax.swing.JLabel();
        scroll = new javax.swing.JScrollPane();
        SECforMGR_Table = new javax.swing.JTable();
        eorp = new textfield.TextField();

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
        mainpage.setText("الصحفة الرئيسية");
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

        RecoverPage.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        RecoverPage.setForeground(new java.awt.Color(50, 213, 131));
        RecoverPage.setText("إستعادة المحذوفين");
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

        jSeparator2.setBackground(new java.awt.Color(50, 213, 131));
        jSeparator2.setForeground(new java.awt.Color(50, 213, 131));

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addGap(20, 20, 20)
                                .addComponent(ll))
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addGap(29, 29, 29)
                                .addComponent(logout, javax.swing.GroupLayout.PREFERRED_SIZE, 139, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(0, 25, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(meetings, javax.swing.GroupLayout.PREFERRED_SIZE, 178, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addComponent(LoginHistory, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(mainpage, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(RecoverPage, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(jSeparator5)
                                .addComponent(jSeparator4, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(jSeparator2, javax.swing.GroupLayout.PREFERRED_SIZE, 153, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addContainerGap())
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(ll)
                .addGap(52, 52, 52)
                .addComponent(mainpage)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, 11, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(LoginHistory)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator4, javax.swing.GroupLayout.PREFERRED_SIZE, 11, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(RecoverPage, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator5, javax.swing.GroupLayout.PREFERRED_SIZE, 11, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(meetings)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jSeparator2, javax.swing.GroupLayout.PREFERRED_SIZE, 11, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(logout)
                .addGap(49, 49, 49))
        );

        jPanel4.setBackground(new java.awt.Color(39, 42, 55));

        AddPage3.setFont(new java.awt.Font("Segoe UI", 1, 36)); // NOI18N
        AddPage3.setForeground(new java.awt.Color(244, 253, 255));
        AddPage3.setText("قبول مدير للسكرتير");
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

        SECforMGR_Table.setBackground(new java.awt.Color(39, 42, 55));
        SECforMGR_Table.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        SECforMGR_Table.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "الرسالة"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        SECforMGR_Table.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                SECforMGR_TableMouseClicked(evt);
            }
        });
        scroll.setViewportView(SECforMGR_Table);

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
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(scroll, javax.swing.GroupLayout.PREFERRED_SIZE, 1441, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel4Layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(eorp, javax.swing.GroupLayout.PREFERRED_SIZE, 719, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(AddPage3, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(eorp, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(scroll, javax.swing.GroupLayout.DEFAULT_SIZE, 720, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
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
            jPanel2.setBackground(Color.decode("#28aa68"));
            eorp.setBackground(Color.WHITE);
            mainpage.setForeground(Color.decode("#DEFDF9"));
            meetings.setForeground(Color.decode("#DEFDF9"));
            LoginHistory.setForeground(Color.decode("#DEFDF9"));
            RecoverPage.setForeground(Color.decode("#DEFDF9"));
            jSeparator1.setForeground(Color.decode("#DEFDF9"));
            jSeparator4.setForeground(Color.decode("#DEFDF9"));
            jSeparator5.setForeground(Color.decode("#DEFDF9"));
            jSeparator2.setForeground(Color.decode("#DEFDF9"));
            AddPage3.setForeground(Color.BLACK);

            SECforMGR_Table.setBackground(jPanel1.getBackground());
        }

        new test().start();

    }//GEN-LAST:event_formWindowOpened

    private void mainpageMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_mainpageMouseClicked
        if (isLight()) {
            dispose();
            TheMainPage_AD_AR m = new TheMainPage_AD_AR();
            m.setLight(true);
            m.setVisible(true);
        } else {
            dispose();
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
        if (isLight()) {
            dispose();
            LoginHistory_AR m = new LoginHistory_AR();
            m.setLight(true);
            m.setVisible(true);
        } else {
            dispose();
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

    private void SECforMGR_TableMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_SECforMGR_TableMouseClicked
        // TODO add your handling code here:
    }//GEN-LAST:event_SECforMGR_TableMouseClicked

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
            RecoverPage_AR s = new RecoverPage_AR();
            s.setLight(true);
            s.setVisible(true);
        } else {
            RecoverPage_AR s = new RecoverPage_AR();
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

    public void save_language() {
        String file = "files\\language.txt";
        try {
            FileWriter fw = new FileWriter(file);
            BufferedWriter bw = new BufferedWriter(fw);
            bw.write("English");
            bw.close();
            fw.close();
        } catch (IOException ex) {
            System.out.println(ex);
        }
    }

    private static final String MODE_FILE_PATH = "files\\mode.txt";

    public static void saveMode(String mode) {
        try {
            FileWriter writer = new FileWriter(MODE_FILE_PATH);
            writer.write(mode);
            writer.close();
        } catch (IOException e) {
            System.out.println(e);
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
                new AccecptSecretaryManager_AR().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel AddPage3;
    public static javax.swing.JLabel LoginHistory;
    public static javax.swing.JLabel RecoverPage;
    private javax.swing.JTable SECforMGR_Table;
    private textfield.TextField eorp;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JSeparator jSeparator2;
    public static javax.swing.JSeparator jSeparator4;
    public static javax.swing.JSeparator jSeparator5;
    private javax.swing.JLabel ll;
    private javax.swing.JLabel logout;
    private javax.swing.JLabel mainpage;
    private javax.swing.JLabel meetings;
    private javax.swing.JScrollPane scroll;
    // End of variables declaration//GEN-END:variables
}
