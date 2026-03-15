package agricaltural_Ar_new;

import agriculture.Agriculture;
import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.themes.FlatMacDarkLaf;
import com.formdev.flatlaf.themes.FlatMacLightLaf;
import java.awt.Color;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.DataOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.net.ssl.HttpsURLConnection;
import org.json.JSONObject;
import raven.toast.Notifications;

public class Forget_AR extends javax.swing.JFrame {

    int frame_width, frame_height, position_x, position_y;
    public boolean LabelsUnVisible = false;

    public boolean isLabelsUnVisible() {
        return LabelsUnVisible;
    }

    public void setLabelsUnVisible(boolean LabelsUnVisible) {
        this.LabelsUnVisible = LabelsUnVisible;
    }

    public boolean dark = false;
    public boolean light = false;

    public boolean isDark() {
        return dark;
    }

    public void setDark(boolean dark) {
        this.dark = dark;
    }

    public void setLight(boolean light) {
        this.light = light;
    }

    public boolean isLight() {
        return light;
    }

    public Forget_AR() {
        initComponents();
//        new Agriculture_AR().frame_size(this, frame_width, frame_height);
        new Agriculture_AR().frame_size(this, frame_width, frame_height, position_x, position_y);
        setting();
        new Agriculture_AR().flatlaf_setting(this);
        FlatMacDarkLaf.setup();
        FlatLaf.updateUI();
    }

    public void setting() {
        gmail.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "البريد الاليكترونى");
    }

    class sendCode extends Thread {

        public void run() {
            if (Agriculture_AR.isConnected()) {
                try {
                    // API endpoint URL
                    URL url = new URL(Agriculture.domain + "/auth/send-forget-code");

                    // Create connection
                    HttpsURLConnection connection = (HttpsURLConnection) url.openConnection();

                    // Set request method to PATCH
                    connection.setRequestMethod("POST");

                    // Set content type
                    connection.setRequestProperty("Content-Type", "application/json");

                    // Enable input and output streams
                    connection.setDoOutput(true);
                    connection.setDoInput(true);

                    // Set the data from variables
                    String email = gmail.getText();
                    verifyCode_AR.email = email;
                    String role = "Secertary";

                    // Create JSON data to send in the request body
                    String jsonData = "{\"E_mail\":\"" + email + "\", \"role\":\"" + role + "\"}";

                    // Write JSON data to the request body
                    try (DataOutputStream wr = new DataOutputStream(connection.getOutputStream())) {
                        wr.write(jsonData.getBytes(StandardCharsets.UTF_8));
                    }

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

                    JSONObject jsonObject = new JSONObject(response.toString());

                    boolean success = jsonObject.getBoolean("success");
                    String message = jsonObject.getString("message");

                    System.out.println("Success: " + success);
                    if (success) {
                        if (isLight() == true) {
                            dispose();
                            verifyCode_AR v = new verifyCode_AR();
                            v.setLight(true);
                            v.setVisible(true);
                        } else {
                            dispose();
                            verifyCode_AR v = new verifyCode_AR();
                            v.setVisible(true);
                        }
                    } else {
                        String arr[] = message.split(" ");
                        String word = arr[0];
                        if (word.equals("Incorrect") || word.equals("Incorrect Email")) {
                            Notifications.getInstance().show(Notifications.Type.ERROR, "الرجاء ادخال بريد الكتروني صالح");
                        } else {
                            Notifications.getInstance().show(Notifications.Type.ERROR, message);
                        }
                    }
                    in.close();

                    // Print response
                    System.out.println("Response: " + response.toString());
                } catch (Exception e) {
                    e.printStackTrace();
                }
            } else {
                Notifications.getInstance().show(Notifications.Type.ERROR, "لا يوجد اتصال بالإنترنت");
            }
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel3 = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();
        signup = new javax.swing.JLabel();
        SignIn = new javax.swing.JLabel();
        gmail = new textfield.TextField();
        button1 = new button_bardo.button();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowClosing(java.awt.event.WindowEvent evt) {
                formWindowClosing(evt);
            }
            public void windowOpened(java.awt.event.WindowEvent evt) {
                formWindowOpened(evt);
            }
        });

        jPanel3.setBackground(new java.awt.Color(39, 42, 55));
        jPanel3.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jPanel3MouseClicked(evt);
            }
        });

        jLabel5.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel5.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Image/Logo4.png"))); // NOI18N

        jLabel3.setFont(new java.awt.Font("SansSerif", 0, 14)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(204, 204, 204));
        jLabel3.setText("إذا لم يكن لديك أي حساب يرجى الضغط هنا");

        jLabel1.setFont(new java.awt.Font("SansSerif", 0, 14)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(204, 204, 204));
        jLabel1.setText("إذا كان لديك أي حساب الرجاء الضغط هنا");

        signup.setFont(new java.awt.Font("SansSerif", 0, 14)); // NOI18N
        signup.setForeground(new java.awt.Color(40, 170, 104));
        signup.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        signup.setText("انشاء حساب");
        signup.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                signupMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                signupMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                signupMouseExited(evt);
            }
        });

        SignIn.setFont(new java.awt.Font("SansSerif", 0, 14)); // NOI18N
        SignIn.setForeground(new java.awt.Color(40, 170, 104));
        SignIn.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        SignIn.setText("تسجيل الدخول");
        SignIn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                SignInMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                SignInMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                SignInMouseExited(evt);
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

        button1.setText("اعاده تعيين");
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

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addContainerGap(403, Short.MAX_VALUE)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(gmail, javax.swing.GroupLayout.PREFERRED_SIZE, 460, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 460, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 183, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(SignIn, javax.swing.GroupLayout.PREFERRED_SIZE, 71, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(signup, javax.swing.GroupLayout.PREFERRED_SIZE, 63, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)))
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel3)
                    .addComponent(jLabel1))
                .addGap(27, 27, 27))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(button1, javax.swing.GroupLayout.PREFERRED_SIZE, 199, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap(52, Short.MAX_VALUE)
                .addComponent(jLabel5)
                .addGap(103, 103, 103)
                .addComponent(gmail, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(button1, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 163, Short.MAX_VALUE)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(signup))
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(SignIn, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(29, 29, 29))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 1267, Short.MAX_VALUE)
            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 561, Short.MAX_VALUE)
            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void signupMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_signupMouseClicked
        new Agriculture_AR().save_dimenstions(this);
        if (isLight() == true) {
            this.dispose();
            SignUp_AR s = new SignUp_AR();
            s.setLight(true);
            s.show();
        } else {
            this.dispose();
            SignUp_AR s = new SignUp_AR();
            s.show();
        }
    }//GEN-LAST:event_signupMouseClicked

    private void signupMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_signupMouseEntered
        signup.setForeground(Color.decode("#32D583"));
    }//GEN-LAST:event_signupMouseEntered

    private void signupMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_signupMouseExited
        signup.setForeground(Color.decode("#28aa68"));
    }//GEN-LAST:event_signupMouseExited

    private void SignInMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_SignInMouseClicked
        new Agriculture_AR().save_dimenstions(this);
        if (isLight() == true) {
            this.dispose();
            Login_AR l = new Login_AR();
            l.setLight(true);
            l.show();
        } else {
            this.dispose();
            Login_AR l = new Login_AR();
            l.show();
        }
    }//GEN-LAST:event_SignInMouseClicked

    private void SignInMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_SignInMouseEntered
        SignIn.setForeground(Color.decode("#32D583"));
    }//GEN-LAST:event_SignInMouseEntered

    private void SignInMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_SignInMouseExited
        SignIn.setForeground(Color.decode("#28aa68"));
    }//GEN-LAST:event_SignInMouseExited

    private void jPanel3MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel3MouseClicked

    }//GEN-LAST:event_jPanel3MouseClicked

    private void button1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_button1ActionPerformed
        new Agriculture_AR().save_dimenstions(this);
        if (!gmail.getText().isEmpty()) {
            try {
                if (gmail.getShadowColor() == Color.RED) {
                    Notifications.getInstance().show(Notifications.Type.ERROR, "الرجاء ادخال بريد اليكترونى صالح");
                } else {
                    if (new Agriculture_AR().isConnected()) {
                        new sendCode().start();
                    } else {
                        Notifications.getInstance().show(Notifications.Type.ERROR, "يرجى التحقق من اتصالك بالإنترنت");
                    }
                }
            } catch (Exception ex) {
                System.out.println(ex);
            }
        } else {
            Notifications.getInstance().show(Notifications.Type.WARNING, "الرجاء ادخال البريد اليكترونى");
        }
    }//GEN-LAST:event_button1ActionPerformed

    private void formWindowOpened(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_formWindowOpened
        if (isLight() == true) {
            jPanel3.setBackground(Color.decode("#DEFDF9"));
            gmail.setBackground(Color.WHITE);
            FlatMacLightLaf.setup();
            FlatLaf.updateUI();
            button1.setBorderColor(jPanel3.getBackground());
            jLabel1.setForeground(Color.BLACK);
            jLabel3.setForeground(Color.BLACK);
        }
        if (isLabelsUnVisible() == true) {
            jLabel1.hide();
            jLabel3.hide();
            signup.hide();
            SignIn.hide();
        }
    }//GEN-LAST:event_formWindowOpened

    private void gmailActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_gmailActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_gmailActionPerformed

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

    private void formWindowClosing(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_formWindowClosing
        save_language();
        if (isLight()) {
            saveMode("Light");
        } else {
            saveMode("Dark");
        }
    }//GEN-LAST:event_formWindowClosing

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
            java.util.logging.Logger.getLogger(Forget_AR.class
                    .getName()).log(java.util.logging.Level.SEVERE, null, ex);

        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(Forget_AR.class
                    .getName()).log(java.util.logging.Level.SEVERE, null, ex);

        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(Forget_AR.class
                    .getName()).log(java.util.logging.Level.SEVERE, null, ex);

        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(Forget_AR.class
                    .getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new Forget_AR().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel SignIn;
    private button_bardo.button button1;
    private textfield.TextField gmail;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JLabel signup;
    // End of variables declaration//GEN-END:variables
}
