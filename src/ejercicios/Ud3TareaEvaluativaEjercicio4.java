package ejercicios;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Scanner;

public class Ud3TareaEvaluativaEjercicio4 {

    private static final String URL = "jdbc:mysql://localhost:3306/dbeventos";
    private static final String USER = "root";
    private static final String PASSWORD = "txoni007";

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        
        try (Connection connection = DriverManager.getConnection(URL, USER, PASSWORD)) {
            
            // Mostramos el listado de eventos
            String queryEventos = "SELECT id_evento, nombre_evento FROM eventos";
            PreparedStatement statement = connection.prepareStatement(queryEventos);
            ResultSet resultSet = statement.executeQuery();

            System.out.println("Lista de eventos:");
            while (resultSet.next()) {
                int idEvento = resultSet.getInt("id_evento");
                String nombreEvento = resultSet.getString("nombre_evento");
                System.out.println(idEvento + ". " + nombreEvento);
            }

            // Solicitamos el ID del evento
            System.out.println("\nIntroduce el ID del evento para consultar la cantidad de asistentes: ");
            int idEventoSeleccionado = scanner.nextInt();

            // Utilizamos la función almacenada
            String queryAsistentes = "SELECT obtener_numero_asistentes(?) AS num_asistentes";
            PreparedStatement ps = connection.prepareStatement(queryAsistentes);
            ps.setInt(1, idEventoSeleccionado);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                int numAsistentes = rs.getInt("num_asistentes");
                System.out.println("El número de asistentes para el evento seleccionado es: " + numAsistentes);
            } else {
                System.out.println("No se pudo obtener la información. Verifica el ID del evento.");
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            scanner.close();
        }
    }
}