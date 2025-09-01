package ejercicios;

	import java.sql.Connection;
	import java.sql.DriverManager;
	import java.sql.PreparedStatement;
	import java.sql.ResultSet;
	import java.sql.SQLException;

	public class Ud3TareaEvaluativaEjercicio1  {

	    // Cambiar estos valores con tus datos de conexión
	    private static final String JDBC_URL = "jdbc:mysql://localhost:3306/dbeventos";
	    private static final String JDBC_USER = "root";
	    private static final String JDBC_PASS = "txoni007";  // reemplazar con tu contraseña

	    public static void main(String[] args) {
	        try (Connection connection = DriverManager.getConnection(JDBC_URL, JDBC_USER, JDBC_PASS)) {
	            mostrarEventos(connection);
	        } catch (SQLException e) {
	            e.printStackTrace();
	        }
	    }

	    private static void mostrarEventos(Connection connection) {
	    	 String query = "SELECT e.nombre_evento, COUNT(ae.dni) AS cantidad_asistentes, u.nombre AS nombre_ubicacion, u.direccion " +
                     "FROM eventos e " +
                     "JOIN ubicaciones u ON e.id_ubicacion = u.id_ubicacion " +
                     "LEFT JOIN asistentes_eventos ae ON e.id_evento = ae.id_evento " +   // Usamos asistentes_eventos en lugar de asistentes
                     "GROUP BY e.id_evento, e.nombre_evento, u.nombre, u.direccion " +
                     "ORDER BY e.nombre_evento DESC";

	        try (PreparedStatement stmt = connection.prepareStatement(query);
	                ResultSet rs = stmt.executeQuery()) {

	               System.out.printf("%-30s | %-10s | %-35s | %-40s%n", "Evento", "Asistentes", "Ubicación", "Dirección");
	               System.out.println("-------------------------------------------------------------------------------------------------------------");

	               while (rs.next()) {
	                   String nombreEvento = rs.getString("nombre_evento");
	                   int cantidadAsistentes = rs.getInt("cantidad_asistentes");
	                   String nombreUbicacion = rs.getString("nombre_ubicacion");
	                   String direccion = rs.getString("direccion");

	                   System.out.printf("%-30s | %-10d | %-35s | %-40s%n", nombreEvento, cantidadAsistentes, nombreUbicacion, direccion);
	               }
	        } catch (SQLException e) {
	            e.printStackTrace();
	        }
	    }
	}
