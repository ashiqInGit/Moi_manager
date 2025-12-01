package core.dbmigrations;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.File;
import java.util.List;

class Column {
    public String name;
    public String type;
    public boolean primaryKey = false;
    public boolean autoIncrement = false;
    public boolean nullable = true;
    public boolean unique = false;
    public Object defaultValue;
    public ForeignKey foreignKey;  // NEW FIELD
}

class Table {
    public String name;
    public List<Column> columns;
}

class Schema {
    public List<Table> tables;
}

class ForeignKey {
    public String references;
    public String onDelete;
    public String onUpdate;
}

public class SchemaLoader {
    public static Schema loadSchema() throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        return mapper.readValue(new File("/opt/smartmoi-web/web/assets/db/db-schema.json"), Schema.class);
    }
}