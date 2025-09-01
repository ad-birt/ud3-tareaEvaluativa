package ejercicios;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Scanner;

public class Ud3TareaEvaluativaEjercicio2 {

    private static final String URL = "jdbc:mysql://localhost:3306/dbeventos";
    private static final String USER = "root";
    private static final String PASSWORD = "txoni007";

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Introduce el DNI del asistente: ");
        String dni = scanner.nextLine();

        try (Connection connection = DriverManager.getConnection(URL, USER, PASSWORD)) {
            String query = "SELECT nombre FROM asistentes WHERE dni = ?";
            PreparedStatement ps = connection.prepareStatement(query);
            ps.setString(1, dni);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                String nombreActual = rs.getString("nombre");
                System.out.println("Nombre actual: " + nombreActual);
                System.out.println("Introduce el nuevo nombre (deja en blanco para no modificar): ");
                String nuevoNombre = scanner.nextLine();

                if (!nuevoNombre.trim().isEmpty()) {
                    String updateQuery = "UPDATE asistentes SET nombre = ? WHERE dni = ?";
                    PreparedStatement updatePS = connection.prepareStatement(updateQuery);
                    updatePS.setString(1, nuevoNombre);
                    updatePS.setString(2, dni);

                    int rowsUpdated = updatePS.executeUpdate();
                    if (rowsUpdated > 0) {
                        System.out.println("Nombre actualizado con éxito.");
                    } else {
                        System.out.println("Hubo un error al actualizar el nombre.");
                    }
                } else {
                    System.out.println("No se ha realizado ninguna modificación.");
                }
            } else {
                System.out.println("No se encontró un asistente con el DNI proporcionado.");
            }
            scanner.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}