/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package finflow;

public class UserSession {
    private static int currentUserId;
    private static String currentUserName;

    // Setter
    public static void setUser(int id, String name) {
        currentUserId = id;
        currentUserName = name;
    }

    // Getter
    public static int getUserId() {
        return currentUserId;
    }

    public static String getUserName() {
        return currentUserName;
    }

    // Reset saat Logout
    public static void clear() {
        currentUserId = 0;
        currentUserName = null;
    }
}