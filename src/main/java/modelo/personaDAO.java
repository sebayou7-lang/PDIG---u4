package modelo;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class personaDAO {

    // Carpeta y archivo donde se guardan los contactos
    private static final String DIRECTORIO = "c:/gestionContactos";
    private static final String ARCHIVO_NOMBRE = "datosContactos.csv";
    private static final String ENCABEZADO = "NOMBRE;TELEFONO;EMAIL;CATEGORIA;FAVORITO";

    private File archivo;
    private persona persona;

    // Constructor sin persona (para leer / actualizar)
    public personaDAO() {
        prepararArchivo();
    }

    // Constructor con persona (para escribir una nueva persona)
    public personaDAO(persona persona) {
        this.persona = persona;
        prepararArchivo();
    }

    // ==========================
    //  PREPARAR ARCHIVO
    // ==========================
    private void prepararArchivo() {
        File directorio = new File(DIRECTORIO);

        if (!directorio.exists()) {
            boolean creado = directorio.mkdirs();
            if (!creado) {
                System.err.println("No se pudo crear el directorio: " + DIRECTORIO);
            }
        }

        archivo = new File(directorio, ARCHIVO_NOMBRE);

        if (!archivo.exists()) {
            try {
                if (archivo.createNewFile()) {
                    // Escribimos el encabezado la primera vez
                    escribirLinea(ENCABEZADO, false);
                }
            } catch (IOException e) {
                System.err.println("Error al crear archivo: " + e.getMessage());
            }
        }
    }

    // Devuelve la ruta completa del archivo (por si algún día quieres mostrarla)
    public String getRutaArchivo() {
        return archivo != null ? archivo.getAbsolutePath() : DIRECTORIO + File.separator + ARCHIVO_NOMBRE;
    }

    // ==========================
    //  ESCRITURA GENÉRICA
    // ==========================
    private void escribirLinea(String texto, boolean append) {
        try (BufferedWriter bw = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(archivo, append), StandardCharsets.UTF_8))) {

            bw.write(texto);
            bw.newLine();
        } catch (IOException e) {
            System.err.println("Error al escribir línea: " + e.getMessage());
        }
    }

    // Escribe la persona actual al final del archivo
    public boolean escribirArchivo() {
        if (persona != null) {
            escribirLinea(persona.datosContacto(), true);
            return true;
        }
        return false;
    }

    // ==========================
    //  LECTURA DE CONTACTOS
    // ==========================
    public List<persona> leerArchivo() {
        List<persona> personas = new ArrayList<>();

        if (archivo == null || !archivo.exists()) {
            // Si por alguna razón no existe, devolvemos lista vacía
            return personas;
        }

        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(archivo), StandardCharsets.UTF_8))) {

            String linea;
            boolean esEncabezado = true;

            while ((linea = br.readLine()) != null) {
                linea = linea.trim();
                if (linea.isEmpty()) {
                    continue; // saltar líneas vacías
                }

                if (esEncabezado) { // saltamos la primera línea (encabezado)
                    esEncabezado = false;
                    continue;
                }

                // Permite campos vacíos (split con -1)
                String[] datos = linea.split(";", -1);
                if (datos.length < 5) {
                    // Línea mal formada, la ignoramos
                    continue;
                }

                persona p = new persona(
                        datos[0],
                        datos[1],
                        datos[2],
                        datos[3],
                        Boolean.parseBoolean(datos[4])
                );
                personas.add(p);
            }
        } catch (IOException e) {
            System.err.println("Error al leer el archivo: " + e.getMessage());
        }

        return personas;
    }

    // ==========================
    //  ACTUALIZAR CONTACTOS
    // ==========================
    public void actualizarContactos(List<persona> personas) {
        if (personas == null) {
            return;
        }

        // Sobrescribimos COMPLETO el archivo
        try (BufferedWriter bw = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(archivo, false), StandardCharsets.UTF_8))) {

            // Escribimos encabezado
            bw.write(ENCABEZADO);
            bw.newLine();

            // Escribimos cada persona en una línea
            for (persona p : personas) {
                bw.write(p.datosContacto());
                bw.newLine();
            }

        } catch (IOException e) {
            System.err.println("Error al actualizar contactos: " + e.getMessage());
        }
    }
}
