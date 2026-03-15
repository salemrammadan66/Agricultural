
import Admin.TheMainPage_AD;
import Admin_Ar.TheMainPage_AD_AR;
import agricaltural_Ar_new.Login_AR;
import agricaltural_Ar_new.TheMainPage_AR;
import agriculture.Agriculture;
import static agriculture.Agriculture.domain;
import agriculture.Login;
import agriculture.TheMainPage;
import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import org.json.JSONObject;
import raven.toast.Notifications;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
/**
 *
 * @author Salem
 */
public class forRun {


    public static void main(String[] args) {
        start_language();
    }

    public static void start_language() {
        try {
            String lastRegisteredUser = null;
            try (BufferedReader reader = new BufferedReader(new FileReader(FILE_PATH))) {
                String linee;
                while ((linee = reader.readLine()) != null) {
                    String[] parts = linee.split(DELIMITER);
                    if (parts.length == 4 && parts[2].equals("true")) {
                        lastRegisteredUser = linee;
                    }
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
            if (lastRegisteredUser != null) {
                String[] userData = lastRegisteredUser.split(DELIMITER);
                if (userData.length == 4) { // Assuming we have username, password, rememberMe, and role
                    String username = userData[0];
                    String password = userData[1];
                    String role = userData[3];
                    if (role.equals("Admin")) {
                        try {
                            if (loadMode().equals("Dark")) {
                                // API endpoint URL
                                URL url = new URL(Agriculture.domain + "/auth/login");

                                // Open a connection to the URL
                                HttpURLConnection connection = (HttpURLConnection) url.openConnection();

                                // Set the request method to POST
                                connection.setRequestMethod("POST");

                                // Enable output and input streams for reading and writing data
                                connection.setDoOutput(true);
                                connection.setDoInput(true);

                                // Set request headers
                                connection.setRequestProperty("Content-Type", "application/json");
                                connection.setRequestProperty("Authorization", "Bearer your_access_token");

                                // Data to send to the API
                                String data;
                                if (isValidEmail(username) == true) {
                                    data = "{\"E_mail\": \"" + username + "\",\"PassWord\": \"" + password + "\",\"role\": \"" + role + "\"}";
                                } else {
                                    data = "{\"UserName\": \"" + username + "\",\"PassWord\": \"" + password + "\",\"role\": \"" + role + "\"}";
                                }

                                // Write data to the connection
                                DataOutputStream outputStream = new DataOutputStream(connection.getOutputStream());
                                outputStream.writeBytes(data);
                                outputStream.flush();
                                outputStream.close();

                                // Get the response code
                                int responseCode = connection.getResponseCode();

                                // Read the response from the server
                                BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                                String inputLine;
                                StringBuffer response = new StringBuffer();
                                while ((inputLine = reader.readLine()) != null) {
                                    response.append(inputLine);
                                }
                                reader.close();

                                // Print the response
//                                System.out.println(response.toString());
                                //Split the response
                                JSONObject jsonObject = new JSONObject(response.toString());
                                boolean success = jsonObject.getBoolean("success");
                                String messages = jsonObject.getString("message");

                                System.out.println("Success: " + success);
                                if (success) {
                                    //transition to admin frames
                                    if (loadLang().equals("English")) {
                                        new TheMainPage_AD().setVisible(true);
                                        Login.setToken(jsonObject.getString("token"));
                                    } else if (loadLang().equals("Arabic")) {
                                        new TheMainPage_AD_AR().setVisible(true);
                                        Login_AR.setToken(jsonObject.getString("token"));
                                    }
                                }
                            } else if (loadMode().equals("Light")) {
                                // API endpoint URL
                                URL url = new URL(Agriculture.domain + "/auth/login");

                                // Open a connection to the URL
                                HttpURLConnection connection = (HttpURLConnection) url.openConnection();

                                // Set the request method to POST
                                connection.setRequestMethod("POST");

                                // Enable output and input streams for reading and writing data
                                connection.setDoOutput(true);
                                connection.setDoInput(true);

                                // Set request headers
                                connection.setRequestProperty("Content-Type", "application/json");
                                connection.setRequestProperty("Authorization", "Bearer your_access_token");

                                // Data to send to the API
                                String data;
                                if (isValidEmail(username) == true) {
                                    data = "{\"E_mail\": \"" + username + "\",\"PassWord\": \"" + password + "\",\"role\": \"" + role + "\"}";
                                } else {
                                    data = "{\"UserName\": \"" + username + "\",\"PassWord\": \"" + password + "\",\"role\": \"" + role + "\"}";
                                }

                                // Write data to the connection
                                DataOutputStream outputStream = new DataOutputStream(connection.getOutputStream());
                                outputStream.writeBytes(data);
                                outputStream.flush();
                                outputStream.close();

                                // Get the response code
                                int responseCode = connection.getResponseCode();

                                // Read the response from the server
                                BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                                String inputLine;
                                StringBuffer response = new StringBuffer();
                                while ((inputLine = reader.readLine()) != null) {
                                    response.append(inputLine);
                                }
                                reader.close();

                                // Print the response
//                                System.out.println(response.toString());
                                //Split the response
                                JSONObject jsonObject = new JSONObject(response.toString());
                                boolean success = jsonObject.getBoolean("success");
                                String messages = jsonObject.getString("message");

                                System.out.println("Success: " + success);
                                if (success) {
                                    //transition to admin frames
                                    if (loadLang().equals("English")) {
                                        TheMainPage_AD m = new TheMainPage_AD();
                                        m.setLight(true);
                                        m.setVisible(true);
                                        Login.setToken(jsonObject.getString("token"));
                                    } else if (loadLang().equals("Arabic")) {
                                        TheMainPage_AD_AR m = new TheMainPage_AD_AR();
                                        m.setLight(true);
                                        m.setVisible(true);
                                        Login_AR.setToken(jsonObject.getString("token"));
                                    }
                                }
                            }
                        } catch (Exception ex) {
                            System.out.println(ex);
                        }
                    } else if (role.equals("Secertary")) {
                        try {
                            if (loadMode().equals("Dark")) {
                                // API endpoint URL
                                URL url = new URL(Agriculture.domain + "/auth/login");

                                // Open a connection to the URL
                                HttpURLConnection connection = (HttpURLConnection) url.openConnection();

                                // Set the request method to POST
                                connection.setRequestMethod("POST");

                                // Enable output and input streams for reading and writing data
                                connection.setDoOutput(true);
                                connection.setDoInput(true);

                                // Set request headers
                                connection.setRequestProperty("Content-Type", "application/json");
                                connection.setRequestProperty("Authorization", "Bearer your_access_token");

                                // Data to send to the API
                                String data;
                                if (isValidEmail(username)) {
                                    data = "{\"E_mail\": \"" + username + "\",\"PassWord\": \"" + password + "\",\"role\": \"" + role + "\"}";
                                } else {
                                    data = "{\"UserName\": \"" + username + "\",\"PassWord\": \"" + password + "\",\"role\": \"" + role + "\"}";
                                }

                                // Write data to the connection
                                DataOutputStream outputStream = new DataOutputStream(connection.getOutputStream());
                                outputStream.writeBytes(data);
                                outputStream.flush();
                                outputStream.close();

                                // Get the response code
                                int responseCode = connection.getResponseCode();

                                // Read the response from the server
                                BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                                String inputLine;
                                StringBuffer response = new StringBuffer();
                                while ((inputLine = reader.readLine()) != null) {
                                    response.append(inputLine);
                                }
                                reader.close();

                                // Print the response
                                System.out.println(response.toString());
                                //Split the response
                                JSONObject jsonObject = new JSONObject(response.toString());
                                boolean success = jsonObject.getBoolean("success");
                                String messages = jsonObject.getString("message");

                                if (success) {
                                    if (loadLang().equals("English")) {
                                        Login.setToken(jsonObject.getString("token"));
                                        TheMainPage m = new TheMainPage();
                                        Notifications.getInstance().setJFrame(m);
                                        m.setVisible(true);
                                    } else if (loadLang().equals("Arabic")) {
                                        TheMainPage_AR m = new TheMainPage_AR();
                                        Login_AR.setToken(jsonObject.getString("token"));
                                        Notifications.getInstance().setJFrame(m);
                                        m.setVisible(true);
                                    }
                                }
                            } else if (loadMode().equals("Light")) {
                                // API endpoint URL
                                URL url = new URL(Agriculture.domain + "/auth/login");

                                // Open a connection to the URL
                                HttpURLConnection connection = (HttpURLConnection) url.openConnection();

                                // Set the request method to POST
                                connection.setRequestMethod("POST");

                                // Enable output and input streams for reading and writing data
                                connection.setDoOutput(true);
                                connection.setDoInput(true);

                                // Set request headers
                                connection.setRequestProperty("Content-Type", "application/json");
                                connection.setRequestProperty("Authorization", "Bearer your_access_token");

                                // Data to send to the API
                                String data;
                                if (isValidEmail(username)) {
                                    data = "{\"E_mail\": \"" + username + "\",\"PassWord\": \"" + password + "\",\"role\": \"" + role + "\"}";
                                } else {
                                    data = "{\"UserName\": \"" + username + "\",\"PassWord\": \"" + password + "\",\"role\": \"" + role + "\"}";
                                }

                                // Write data to the connection
                                DataOutputStream outputStream = new DataOutputStream(connection.getOutputStream());
                                outputStream.writeBytes(data);
                                outputStream.flush();
                                outputStream.close();

                                // Get the response code
                                int responseCode = connection.getResponseCode();

                                // Read the response from the server
                                BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                                String inputLine;
                                StringBuffer response = new StringBuffer();
                                while ((inputLine = reader.readLine()) != null) {
                                    response.append(inputLine);
                                }
                                reader.close();

                                // Print the response
                                System.out.println(response.toString());
                                //Split the response
                                JSONObject jsonObject = new JSONObject(response.toString());
                                boolean success = jsonObject.getBoolean("success");
                                String messages = jsonObject.getString("message");

                                if (success) {
                                    if (loadLang().equals("English")) {
                                        Login.setToken(jsonObject.getString("token"));
                                        TheMainPage m = new TheMainPage();
                                        m.setLight(true);
//                                        Notifications.getInstance().setJFrame(m);
                                        m.setVisible(true);
                                    } else if (loadLang().equals("Arabic")) {
                                        Login_AR.setToken(jsonObject.getString("token"));
                                        TheMainPage_AR m = new TheMainPage_AR();
                                        m.setLight(true);
                                        Notifications.getInstance().setJFrame(m);
                                        m.setVisible(true);
                                    }
                                }
                            }
                        } catch (Exception ex) {
                            ex.printStackTrace();
                        }
                    }
                }
            } else {
                if (loadLang() == null) {
                    LanguageChooser l = new LanguageChooser();
                    l.setVisible(true);
                } else if (loadLang().equals("Arabic")) {
                    if (loadMode().equals("Dark")) {
                        Login_AR l = new Login_AR();
                        l.setVisible(true);
                    } else if (loadMode().equals("Light")) {
                        Login_AR l = new Login_AR();
                        l.setLight(true);
                        l.setVisible(true);
                    }
                } else if (loadLang().equals("English")) {
                    if (loadMode().equals("Dark")) {
                        Login l = new Login();
                        l.setVisible(true);
                    } else if (loadMode().equals("Light")) {
                        Login l = new Login();
                        l.setLight(true);
                        l.setVisible(true);
                    }
                }
            }

        } catch (Exception ex) {
            System.out.println(ex);
            JOptionPane.showMessageDialog(new JFrame("ERROR"), "error parsing application files please contact us");
        }
    }

    private static final String MODE_FILE_PATH = "files\\mode.txt";

    public static String loadMode() {
        try {
            File file = new File(MODE_FILE_PATH);
            if (!file.exists()) {
                return ""; // Return an empty string if the file doesn't exist
            }
            BufferedReader reader = new BufferedReader(new FileReader(file));
            String mode = reader.readLine();
            reader.close();
            return mode;
        } catch (IOException e) {
            e.printStackTrace();
            return ""; // Return an empty string if an error occurs
        }
    }

    private static final String LANG_FILE_PATH = "files\\language.txt";

    public static String loadLang() {
        try {
            File file = new File(LANG_FILE_PATH);
            if (!file.exists()) {
                return ""; // Return an empty string if the file doesn't exist
            }
            BufferedReader reader = new BufferedReader(new FileReader(file));
            String mode = reader.readLine();
            reader.close();
            return mode;
        } catch (IOException e) {
            e.printStackTrace();
            return ""; // Return an empty string if an error occurs
        }
    }

    private static final String FILE_PATH = "files\\Users.txt";
    private static final String DELIMITER = ":";

    public static boolean isValidEmail(String email) {
        // Regular expression for validating email addresses
        String regex = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$";

        // Compile the regex pattern
        Pattern pattern = Pattern.compile(regex);

        // Match the email against the pattern
        Matcher matcher = pattern.matcher(email);

        // Return true if the email matches the pattern
        return matcher.matches();
    }
}
