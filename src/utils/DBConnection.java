package utils;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import view.Main;

public class DBConnection {

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("net.ucanaccess.jdbc.UcanaccessDriver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("UCanAccess driver not found.", e);
        }

        String dbPath;
        try {
            dbPath = findDatabasePath();
        } catch (RuntimeException e) {
            throw new SQLException(e.getMessage(), e);
        }

        String url = "jdbc:ucanaccess://" + dbPath;
        return DriverManager.getConnection(url);
    }
    
    private static String findDatabasePath() {
        try {
            File jarDir = new File(
                Main.class.getProtectionDomain().getCodeSource().getLocation().toURI()
            ).getParentFile();

            File dbNearJar = new File(jarDir, "COURT.accdb");
            System.out.println("Trying DB path: " + dbNearJar.getAbsolutePath());
            if (dbNearJar.exists()) {
                return dbNearJar.getAbsolutePath();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        File dbInProject = new File("COURT.accdb");
        System.out.println("Trying DB path: " + dbInProject.getAbsolutePath());
        if (dbInProject.exists()) {
            return dbInProject.getAbsolutePath();
        }

        File dbInWorkspace = new File("C:\\Users\\adam\\eclipse-workspace\\Court_managment\\COURT.accdb");
        System.out.println("Trying DB path: " + dbInWorkspace.getAbsolutePath());
        if (dbInWorkspace.exists()) {
            return dbInWorkspace.getAbsolutePath();
        }

        throw new RuntimeException("COURT.accdb not found.");
    }
}