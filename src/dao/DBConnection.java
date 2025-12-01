package dao;

import java.sql.Connection;
import java.sql.DriverManager;

import utils.ConfigLoader;

import javax.swing.plaf.PanelUI;

public class DBConnection {
    public static Connection getConnection() throws Exception {
        Class.forName("com.mysql.cj.jdbc.Driver");
        String url = ConfigLoader.get("database.url");
        String user = ConfigLoader.get("database.user");
        String pass = ConfigLoader.get("database.password");
        return DriverManager.getConnection(url, user, pass);
    }
}
