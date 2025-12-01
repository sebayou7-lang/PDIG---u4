package modelo;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.*;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class JsonUtil {

    private static final Gson gson = new Gson();

    /**
     * Guarda la lista de contactos en un archivo JSON.
     *
     * @param contactos   lista de contactos a guardar
     * @param rutaArchivo ruta del archivo JSON de destino
     */
    public static void guardarContactos(List<persona> contactos, String rutaArchivo) {
        if (contactos == null || rutaArchivo == null || rutaArchivo.trim().isEmpty()) {
            return;
        }

        File archivo = new File(rutaArchivo);

        // Crear carpeta si no existe
        File carpeta = archivo.getParentFile();
        if (carpeta != null && !carpeta.exists()) {
            carpeta.mkdirs();
        }

        try (Writer writer = new OutputStreamWriter(
                new FileOutputStream(archivo), StandardCharsets.UTF_8)) {

            gson.toJson(contactos, writer);

        } catch (IOException e) {
            System.err.println("Error al guardar contactos en JSON: " + e.getMessage());
        }
    }

    /**
     * Carga una lista de contactos desde un archivo JSON.
     *
     * @param rutaArchivo ruta del archivo JSON de origen
     * @return lista de contactos, o null si hubo un error o el archivo no existe
     */
    public static List<persona> cargarContactos(String rutaArchivo) {
        if (rutaArchivo == null || rutaArchivo.trim().isEmpty()) {
            return null;
        }

        File archivo = new File(rutaArchivo);

        if (!archivo.exists() || !archivo.isFile() || archivo.length() == 0) {
            // No existe o está vacío ⇒ devolvemos null para que tu lógica muestre el mensaje de error
            System.err.println("El archivo JSON no existe o está vacío: " + rutaArchivo);
            return null;
        }

        try (Reader reader = new InputStreamReader(
                new FileInputStream(archivo), StandardCharsets.UTF_8)) {

            Type listType = new TypeToken<List<persona>>() {}.getType();
            List<persona> contactos = gson.fromJson(reader, listType);

            // gson.fromJson puede devolver null si el JSON está vacío o mal formado
            if (contactos == null) {
                System.err.println("El contenido del archivo JSON no es una lista válida de contactos.");
            }

            return contactos;

        } catch (IOException e) {
            System.err.println("Error al cargar contactos desde JSON: " + e.getMessage());
            return null;
        }
    }
}
