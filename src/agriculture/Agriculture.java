/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package agriculture;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.extras.FlatAnimatedLafChange;
import com.formdev.flatlaf.themes.FlatMacDarkLaf;
import java.awt.Dimension;
import java.awt.Insets;
import java.awt.Toolkit;
import java.awt.event.KeyEvent;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.net.URL;
import java.net.URLConnection;
import javax.swing.JFrame;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableModel;
import raven.popup.GlassPanePopup;
import raven.toast.Notifications;

/**
 *
 * @author MOHAMED NABIL
 */
public class Agriculture {

    public static final String JDBC_URL = "jdbc:mysql://localhost:3306/gradproject_grad";
    public static final String USERNAME = "root";
    public static final String PASSWORD = "";

    public static String domain = "https://meetingss.onrender.com";

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
//        String m ="mohamed nabil";
//        String x[]=m.split(" ");
//        System.out.println(x[0]);
//        System.out.println(x[1]);
//        for(int i=0;i<x.length;i++){
//            System.out.println(x[i]);
//        }
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();

        int screenWidth = screenSize.width;
        int screenHeight = screenSize.height;

        System.out.println("Screen Width: " + screenWidth + " pixels");
        System.out.println("Screen Height: " + screenHeight + " pixels");

    }
//    public void save_dimenstions(JFrame f){
//        String file      = "files\\dimenstions.txt";
//        try {
//            FileWriter     fw  = new FileWriter(file);
//            BufferedWriter bw  = new BufferedWriter(fw);
//            bw.write(f.getWidth()+" "+f.getHeight());
//            bw.close();
//            fw.close();
//        } catch (Exception ex) {
//            Notifications.getInstance().show(Notifications.Type.ERROR, ex.getMessage());
//        }
//    }

    public void frame_size(JFrame f, int frame_width, int frame_height, int position_x, int position_y) {
        String file = "files\\dimenstions.txt";
        String message;
        String line[];
        try {
            FileReader fr = new FileReader(file);
            BufferedReader br = new BufferedReader(fr);
            while ((message = br.readLine()) != null) {
                line = message.split(" ");
                frame_width = Integer.parseInt(line[0]);
                frame_height = Integer.parseInt(line[1]);
                position_x = Integer.parseInt(line[2]);
                position_y = Integer.parseInt(line[3]);
            }
            br.close();
            fr.close();
        } catch (Exception ex) {
            Notifications.getInstance().show(Notifications.Type.ERROR, ex.getMessage());
        }
        f.setSize(frame_width, frame_height);
        f.setLocation(position_x, position_y);
    }

    public void save_dimenstions(JFrame f) {
        String file = "files\\dimenstions.txt";
        try {
            FileWriter fw = new FileWriter(file);
            BufferedWriter bw = new BufferedWriter(fw);
            bw.write(f.getWidth() + " " + f.getHeight() + " " + f.getX() + " " + f.getY());
            bw.close();
            fw.close();
        } catch (Exception ex) {
            Notifications.getInstance().show(Notifications.Type.ERROR, ex.getMessage());
        }
    }

    public void reset_text(JTextField t1, JTextField t2, JTextField t3, JTextField t4, JTextField t5, JTextField t6, JTextField t7) {
        t1.setText(null);
        t2.setText(null);
        t3.setText(null);
        t4.setText(null);
        t5.setText(null);
        t6.setText(null);
        t7.setText(null);
    }
//    public void windows_screen_size(){
//        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
//        int screenWidth = screenSize.width;
//        int screenHeight = screenSize.height;
//        String file      = "files\\dimenstions.txt";
//        try {
//            FileWriter     fw  = new FileWriter(file);
//            BufferedWriter bw  = new BufferedWriter(fw);
//            bw.write(screenWidth+" "+screenHeight);
//            bw.close();
//            fw.close();
//        }catch (IOException ex) {
//            Notifications.getInstance().show(Notifications.Type.ERROR, ex.getMessage());
//        }
//    }

    public void tableEvent(JTable table, JTextField t1, JTextField t2, JTextField t3, JTextField t4, JTextField t5, JTextField t6, JTextField t7) {
        int i = table.getSelectedRow();
        DefaultTableModel dtm = (DefaultTableModel) table.getModel();
        t1.setText(dtm.getValueAt(i, 0).toString());
        t2.setText(dtm.getValueAt(i, 1).toString());
        t3.setText(dtm.getValueAt(i, 2).toString());
        t4.setText(dtm.getValueAt(i, 3).toString());
        t5.setText(dtm.getValueAt(i, 4).toString());
        t6.setText(dtm.getValueAt(i, 5).toString());
        t7.setText(dtm.getValueAt(i, 6).toString());
    }

    public void flatlaf_setting(JFrame f) {
        int frame_width, frame_height;
        GlassPanePopup.install(f);
        Notifications.getInstance().setJFrame(f);
        UIManager.put("Button.arc", 999);
        UIManager.put("Component.focusWidth", 1);
        UIManager.put("Component.arc", 999);
        UIManager.put("TextComponent.arc", 999);
        UIManager.put("ScrollBar.thumbArc", 999);
        UIManager.put("ScrollBar.thumbInsets", new Insets(2, 2, 2, 2));
        UIManager.put("Separator.stripeIndent", 10);
        FlatDarkLaf.registerCustomDefaultsSource("raven.theme");
        FlatAnimatedLafChange.showSnapshot();                       //this is delay between changing theme color 
        FlatDarkLaf.setup();                                    //to active it
        FlatDarkLaf.updateUI();
        FlatAnimatedLafChange.hideSnapshotWithAnimation();
    }
//    public void frame_size(JFrame f , int frame_width , int frame_height){
//        String file      = "files\\dimenstions.txt";
//        String message;
//        String line[];
//        try {
//            FileReader     fr  = new FileReader(file);
//            BufferedReader br  = new BufferedReader(fr);
//            while((message=br.readLine())!=null){
//            line=message.split(" ");
//            frame_width  = Integer.parseInt(line[0]);
//            frame_height = Integer.parseInt(line[1]);
//            }
//            br.close();
//            fr.close();
//        } catch (Exception ex) {
//            Notifications.getInstance().show(Notifications.Type.ERROR, ex.getMessage());
//        }
//        f.setSize(frame_width,frame_height);
//        f.setLocationRelativeTo(null);
//        
//    }

    public void only_number(KeyEvent evt) {
        char c = evt.getKeyChar();
        if (!(Character.isDigit(c)) || (c == KeyEvent.VK_BACK_SPACE) || (c == KeyEvent.VK_DELETE)) {
            evt.consume();
        }

    }

    public static FileReader fileReader(String file) throws IOException {
        File f = new File(file);
        FileReader fr = new FileReader(f);
        return fr;
    }

    public static BufferedReader bufferedReader(FileReader fr) throws IOException {
        BufferedReader br = new BufferedReader(fr);
        return br;
    }

    public static FileWriter fileWriter(String file) throws IOException {
        File f = new File(file);
        FileWriter fw = new FileWriter(f);
        return fw;
    }

    public static BufferedWriter bufferedWriter(FileWriter fw) throws IOException {
        BufferedWriter bw = new BufferedWriter(fw);
        return bw;
    }

    public static boolean isConnected() {
        try {
            // you can try to open a connection to a known URL
            URL url = new URL("https://www.google.com");
            URLConnection connection = url.openConnection();
            connection.connect();
            return true; // If successful, return true
        } catch (IOException e) {
            return false; // If an exception occurs, return false
        }
    }

    public static void isOpenedDateTimePicker() {//still one for the arabic version
        if (!Date_time_picker_DARK.isOpen && !Date_time_picker_LIGHT.isOpen) {
            if (new MainPage().isLight()) {
                Date_time_picker_LIGHT m = new Date_time_picker_LIGHT();
                m.show();
            } else {
                Date_time_picker_DARK m = new Date_time_picker_DARK();
                m.show();
                FlatMacDarkLaf.setup();
                FlatLaf.updateUI();
            }
        } else {
            Notifications.getInstance().show(Notifications.Type.WARNING, "ALREADY OPENED!");
        }
    }

    public static void MainPageSetting() {
        MainPage.meetingdate.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Meeting Date");
        MainPage.meetingtime.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Meeting Time");
        MainPage.eorp.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "The entity or the person");
        MainPage.meetingtopic.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, " Meeting topic");
        MainPage.address.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "addrees/place of meeting");
        MainPage.comments.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Comments");
    }
}
