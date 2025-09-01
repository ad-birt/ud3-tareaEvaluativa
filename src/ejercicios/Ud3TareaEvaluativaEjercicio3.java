package ejercicios;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;
import java.util.regex.Pattern;

public class Ud3TareaEvaluativaEjercicio3 {

    private static final String URL = "jdbc:mysql://localhost:3306/dbeventos";
    private static final String USER = "root";
    private static final String PASSWORD = "txoni007";
    private static final Pattern DNI_PATTERN = Pattern.compile("^\\d{8}[A-Za-z]$"); // 8 números y una letra al final.

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        
        // Solicitamos el DNI
        System.out.println("Introduce el DNI del asistente: ");
        String dni = scanner.nextLine();

        while (!DNI_PATTERN.matcher(dni).matches()) {
            System.out.println("DNI inválido. Por favor, introduce un DNI con 8 números seguidos de una letra:");
            dni = scanner.nextLine();
        }
        String nombreAsistente = "";

        try (Connection connection = DriverManager.getConnection(URL, USER, PASSWORD)) {
            // Obtenemos el nombre del asistente con ese DNI
            String query = "SELECT nombre FROM asistentes WHERE dni = ?";
            PreparedStatement ps = connection.prepareStatement(query);
            ps.setString(1, dni);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                nombreAsistente = rs.getString("nombre");
            } else {
                System.out.println("No se encontró un asistente con el DNI proporcionado.");
                System.out.println("Introduce el nombre del asistente: ");
                nombreAsistente = scanner.nextLine();

                // Guardamos el nuevo asistente en la base de datos
                query = "INSERT INTO asistentes (dni, nombre) VALUES (?, ?)";
                PreparedStatement insertPs = connection.prepareStatement(query);
                insertPs.setString(1, dni);
                insertPs.setString(2, nombreAsistente);
                insertPs.executeUpdate();
            }

            System.out.println("Estás realizando la reserva para: " + nombreAsistente);

            // Mostramos el listado de eventos
            query = "SELECT e.id_evento, e.nombre_evento, u.capacidad, (SELECT COUNT(*) FROM asistentes_eventos WHERE id_evento = e.id_evento) as registrados FROM eventos e JOIN ubicaciones u ON e.id_ubicacion = u.id_ubicacion";
            PreparedStatement statement = connection.prepareStatement(query);
            ResultSet resultSet = statement.executeQuery();
            
            Map<Integer, Integer> mapEventos = new HashMap<>();

            System.out.println("Lista de eventos:");
            while (resultSet.next()) {
                int idEvento = resultSet.getInt("id_evento");
                String nombreEvento = resultSet.getString("nombre_evento");
                int capacidad = resultSet.getInt("capacidad");
                int registrados = resultSet.getInt("registrados");
                
                mapEventos.put(idEvento, capacidad - registrados);

                System.out.println(idEvento + ". " + nombreEvento + " - Espacios disponibles: " + (capacidad - registrados));
            }
            
            // Solicitamos que elija un evento
            System.out.println("Elige el número del evento al que quiere asistir:");
            int eleccion = scanner.nextInt();

            if (mapEventos.containsKey(eleccion) && mapEventos.get(eleccion) > 0) {
                query = "INSERT INTO asistentes_eventos (dni, id_evento) VALUES (?, ?)";  // Modificado para usar asistentes_eventos
                PreparedStatement insertStatement = connection.prepareStatement(query);
                insertStatement.setString(1, dni);
                insertStatement.setInt(2, eleccion);
                insertStatement.executeUpdate();

                System.out.println(nombreAsistente + " ha sido registrado para el evento seleccionado.");
            } else {
                System.out.println("El evento seleccionado ha alcanzado su capacidad máxima o no existe.");
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            scanner.close();
        }
    }
}
