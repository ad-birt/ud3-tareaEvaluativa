package ejercicios;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Scanner;

public class Ud3TareaEvaluativaEjercicio22 {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.print("Introduce el nombre de la ubicación: ");
        String nombreUbicacion = sc.nextLine();

        String url = "jdbc:mysql://localhost:3306/dbeventos";
        String user = "root";
        String password = "txoni007"; // Cambia por tu contraseña

        // Consulta para obtener la capacidad actual de la ubicación
        String consultaCapacidad = "SELECT capacidad FROM ubicaciones WHERE nombre = ?";
        // Consulta para actualizar la capacidad
        String actualizarCapacidad = "UPDATE ubicaciones SET capacidad = ? WHERE nombre = ?";

        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            
            // Mostrar la capacidad actual
            try (PreparedStatement stmtConsulta = conn.prepareStatement(consultaCapacidad)) {
                stmtConsulta.setString(1, nombreUbicacion);
                ResultSet rs = stmtConsulta.executeQuery();

                if (rs.next()) {
                    int capacidadActual = rs.getInt("capacidad");
                    System.out.println("La capacidad actual de la ubicación '" + nombreUbicacion + "' es: " + capacidadActual);

                    // Solicitar la nueva capacidad
                    System.out.print("Introduce la nueva capacidad máxima: ");
                    int nuevaCapacidad = sc.nextInt();

                    // Actualizar la capacidad
                    try (PreparedStatement stmtActualizacion = conn.prepareStatement(actualizarCapacidad)) {
                        stmtActualizacion.setInt(1, nuevaCapacidad);
                        stmtActualizacion.setString(2, nombreUbicacion);

                        int rowsUpdated = stmtActualizacion.executeUpdate();
                        if (rowsUpdated > 0) {
                            System.out.println("Capacidad actualizada correctamente.");
                        }
                    }

                } else {
                    System.out.println("Ubicación no encontrada.");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}