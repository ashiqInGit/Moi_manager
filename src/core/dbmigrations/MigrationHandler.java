package core.dbmigrations;

import dao.DBConnection;
import java.sql.Connection;
import java.sql.Statement;

public class MigrationHandler {

    public static boolean runMetaMigrations() {
        try{
            Schema schema = SchemaLoader.loadSchema();
            Connection conn = DBConnection.getConnection();
            Statement stmt = conn.createStatement();

            for (Table table : schema.tables) {
                String sql = SQLGenerator.generateCreateTableSQL(table);
                stmt.executeUpdate(sql);
            }
            stmt.close();
            conn.close();
            return true;
        }catch (Exception e){
            e.printStackTrace();
            System.err.println("[ERROR] Database connection failed: " + e.getMessage());
        }
        return false;
    }
}
