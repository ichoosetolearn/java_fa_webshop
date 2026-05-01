package student101812.dao;

import java.sql.Connection;
import java.sql.SQLException;
import javax.sql.DataSource;
import javax.naming.InitialContext;
import javax.naming.NamingException;

public class DBConnection2 {
    private static DataSource dataSource;
    private static final String jndiName = "webshopdb";

    public static Connection getConnection() throws SQLException {
        try {
            dataSource = (DataSource) new InitialContext().lookup("java:comp/env/" + jndiName);
        } catch (NamingException e) {
            // Handle error that it's not configured in JNDI.
            throw new IllegalStateException(jndiName + " is missing in JNDI!", e);
        }

        return dataSource.getConnection();
    }
}
