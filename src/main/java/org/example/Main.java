import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.sql.*;

public class Main {
    public static void main(String[] args) {
        try {
            Connection conn = DBConnection.getInstance().getConnection();
            System.out.println("--- 1. Conexión establecida ---");
            createTables(conn);

            System.out.println("--- 2. Descargando JSON de dummyjson.com... ---");
            String json = getJsonFromUrl("https://dummyjson.com/products");
            insertProductsFromJson(conn, json);
            insertManualData(conn);
            System.out.println("\n--- 3. Muestra todos los productos (Limitado a 5) ---");

            printQuery(conn, "SELECT id, nombre, precio FROM Productos LIMIT 5");

            System.out.println("\n--- 4. Productos precio < 600€ (Limitado a 5) ---");
            printQuery(conn, "SELECT nombre, precio FROM Productos WHERE precio < 600 LIMIT 5");

            System.out.println("\n--- 5. Insertando productos caros (>1000) en Favoritos... ---");
            conn.createStatement().executeUpdate("INSERT IGNORE INTO Productos_Fav (id_producto) SELECT id FROM Productos WHERE precio > 1000");

            System.out.println("\n--- 6. Muestra favoritos con sus datos (JOIN) ---");
            printQuery(conn, "SELECT p.nombre, p.precio FROM Productos p JOIN Productos_Fav pf ON p.id = pf.id_producto");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void createTables(Connection conn) throws SQLException {
        Statement stmt = conn.createStatement();
        stmt.executeUpdate("DROP TABLE IF EXISTS Pedidos");
        stmt.executeUpdate("DROP TABLE IF EXISTS Empleados");
        stmt.executeUpdate("DROP TABLE IF EXISTS Productos_Fav");
        stmt.executeUpdate("DROP TABLE IF EXISTS Productos");
        stmt.executeUpdate("CREATE TABLE Productos (id INT PRIMARY KEY, nombre VARCHAR(255), descripcion TEXT, cantidad INT, precio DECIMAL(10,2))");
        stmt.executeUpdate("CREATE TABLE Productos_Fav (id INT AUTO_INCREMENT PRIMARY KEY, id_producto INT, FOREIGN KEY (id_producto) REFERENCES Productos(id))");
        stmt.executeUpdate("CREATE TABLE Empleados (id INT AUTO_INCREMENT PRIMARY KEY, nombre VARCHAR(100))");
        stmt.executeUpdate("CREATE TABLE Pedidos (id INT AUTO_INCREMENT PRIMARY KEY, id_producto INT, fecha DATE, FOREIGN KEY (id_producto) REFERENCES Productos(id))");
        System.out.println("Tablas creadas correctamente.");
    }

    private static String getJsonFromUrl(String urlStr) throws Exception {
        URL url = new URL(urlStr);
        HttpURLConnection con = (HttpURLConnection) url.openConnection();
        con.setRequestMethod("GET");
        BufferedReader in = new BufferedReader(new InputStreamReader(con.getInputStream()));
        StringBuilder content = new StringBuilder();
        String line;
        while ((line = in.readLine()) != null) content.append(line);
        in.close();
        return content.toString();
    }

    private static void insertProductsFromJson(Connection conn, String json) throws SQLException {
        Gson gson = new Gson();
        JsonArray products = gson.fromJson(json, JsonObject.class).getAsJsonArray("products");
        PreparedStatement ps = conn.prepareStatement("INSERT INTO Productos (id, nombre, descripcion, cantidad, precio) VALUES (?, ?, ?, ?, ?)");
        for (JsonElement e : products) {
            JsonObject p = e.getAsJsonObject();
            ps.setInt(1, p.get("id").getAsInt());
            ps.setString(2, p.get("title").getAsString());
            ps.setString(3, p.get("description").getAsString());
            ps.setInt(4, p.get("stock").getAsInt());
            ps.setDouble(5, p.get("price").getAsDouble());
            ps.executeUpdate();
        }
        System.out.println("Productos insertados desde JSON.");
    }

    private static void insertManualData(Connection conn) throws SQLException {
        Statement stmt = conn.createStatement();
        stmt.executeUpdate("INSERT INTO Empleados (nombre) VALUES ('Juan Alumno')");
        stmt.executeUpdate("INSERT INTO Pedidos (id_producto, fecha) VALUES (1, NOW())");
        System.out.println("Datos manuales insertados.");
    }

    private static void printQuery(Connection conn, String sql) throws SQLException {
        ResultSet rs = conn.createStatement().executeQuery(sql);
        int cols = rs.getMetaData().getColumnCount();
        while (rs.next()) {
            for (int i = 1; i <= cols; i++) System.out.print(rs.getString(i) + " | ");
            System.out.println();
        }
    }
}