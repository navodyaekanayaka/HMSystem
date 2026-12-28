
package com.hostel.ui;



import javax.swing.JFrame;

public class AuthHelper {
    public static void logout(JFrame currentFrame) {
        if (currentFrame != null) {
            currentFrame.dispose();
        }
        LoginFrame loginFrame = new LoginFrame();
        loginFrame.setLocationRelativeTo(null);
        loginFrame.setVisible(true);
    }
}

