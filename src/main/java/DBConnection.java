import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    private static DBConnection instance;
    private Connection connection;

    // Configuración: Localhost, puerto 3306, usuario root
    private static final String URL_BASE = "jdbc:mysql://localhost:3306/";
    private static final String DB_NAME = "almacen"; // Nombre de la BD
    private static final String USER = "root";
    private static final String PASS = ""; // En XAMPP la contraseña suele ser vacía

    private DBConnection() throws SQLException {
        // 1. Conectar sin base de datos para crearla si no existe
        try (Connection initConn = DriverManager.getConnection(URL_BASE, USER, PASS)) {
            initConn.createStatement().executeUpdate("CREATE DATABASE IF NOT EXISTS " + DB_NAME);
        }
        // 2. Conectar a la base de datos 'almacen'
        this.connection = DriverManager.getConnection(URL_BASE + DB_NAME, USER, PASS);
    }

    public static DBConnection getInstance() throws SQLException {
        if (instance == null || instance.getConnection().isClosed()) {
            instance = new DBConnection();
        }
        return instance;
    }

    public Connection getConnection() {
        return connection;
    }
}