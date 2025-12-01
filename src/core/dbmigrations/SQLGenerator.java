package core.dbmigrations;

import java.util.ArrayList;
import java.util.List;

public class SQLGenerator {

    public static String generateCreateTableSQL(Table table) {
        StringBuilder sb = new StringBuilder();
        sb.append("CREATE TABLE IF NOT EXISTS ").append(table.name).append(" (\n");

        for (int i = 0; i < table.columns.size(); i++) {
            Column col = table.columns.get(i);

            sb.append("  ").append(col.name).append(" ").append(col.type);

            if (col.autoIncrement) sb.append(" AUTO_INCREMENT");
            if (!col.nullable) sb.append(" NOT NULL");
            if (col.unique) sb.append(" UNIQUE");
            if (col.defaultValue != null) sb.append(" DEFAULT ").append(col.defaultValue);

            sb.append(",\n");
        }

        // PRIMARY KEYS (composite or single)
        List<String> pk = new ArrayList<>();
        for (Column col : table.columns) {
            if (col.primaryKey) pk.add(col.name);
        }

        if (!pk.isEmpty()) {
            sb.append("  PRIMARY KEY (").append(String.join(", ", pk)).append("),\n");
        }

        // FOREIGN KEYS
        for (Column col : table.columns) {
            if (col.foreignKey != null) {

                String[] ref = col.foreignKey.references.replace(")", "").split("\\(");
                String refTable = ref[0];
                String refColumn = ref[1];

                sb.append("  FOREIGN KEY (").append(col.name).append(") ")
                        .append("REFERENCES ").append(refTable)
                        .append("(").append(refColumn).append(")");

                if (col.foreignKey.onDelete != null)
                    sb.append(" ON DELETE ").append(col.foreignKey.onDelete);

                if (col.foreignKey.onUpdate != null)
                    sb.append(" ON UPDATE ").append(col.foreignKey.onUpdate);

                sb.append(",\n");
            }
        }
        sb.setLength(sb.length() - 2);
        sb.append("\n);");
        return sb.toString();
    }
}
