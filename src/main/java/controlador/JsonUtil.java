package controlador;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import modelo.persona;

import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.List;

public class JsonUtil {
    private static Gson gson = new Gson();

    // Guarda la lista de contactos en un archivo JSON
    public static void guardarContactos(List<persona> contactos, String rutaArchivo) {
        try (FileWriter writer = new FileWriter(rutaArchivo)) {
            gson.toJson(contactos, writer);
            System.out.println("Contactos guardados en JSON correctamente.");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Carga la lista de contactos desde un archivo JSON
    public static List<persona> cargarContactos(String rutaArchivo) {
        try (FileReader reader = new FileReader(rutaArchivo)) {
            Type tipoLista = new TypeToken<List<persona>>() {}.getType();
            List<persona> contactos = gson.fromJson(reader, tipoLista);
            System.out.println("Contactos cargados desde JSON correctamente.");
            return contactos;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }
}
