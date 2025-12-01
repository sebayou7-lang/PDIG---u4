package modelo;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class GestorContactos {

    private final personaDAO dao;

    public GestorContactos() {
        this.dao = new personaDAO();
    }

    /**
     * Agrega un nuevo contacto al archivo.
     *
     * @param p persona a agregar
     * @return true si se escribió correctamente, false en caso contrario
     */
    public boolean agregarContacto(persona p) {
        if (p == null) {
            return false;
        }
        // Usamos un DAO temporal asociado a esa persona
        personaDAO daoEscritura = new personaDAO(p);
        return daoEscritura.escribirArchivo();
    }

    /**
     * Obtiene todos los contactos almacenados.
     *
     * @return lista de personas (nunca null, como mínimo lista vacía)
     */
    public List<persona> obtenerContactos() {
        List<persona> contactos = dao.leerArchivo();
        return contactos != null ? contactos : new ArrayList<>();
    }

    /**
     * Busca contactos por nombre (contiene el texto, sin distinguir mayúsculas/minúsculas).
     *
     * @param nombre texto a buscar
     * @return lista de contactos cuyo nombre contiene el texto dado
     */
    public List<persona> buscarPorNombre(String nombre) {
        List<persona> contactos = obtenerContactos();
        if (contactos.isEmpty()) {
            return contactos;
        }

        if (nombre == null || nombre.trim().isEmpty()) {
            // Si no se pasa criterio, devolvemos todos
            return contactos;
        }

        String filtro = nombre.trim().toLowerCase();
        List<persona> resultado = new ArrayList<>();

        for (persona p : contactos) {
            String nom = Objects.toString(p.getNombre(), "").toLowerCase();
            if (nom.contains(filtro)) {
                resultado.add(p);
            }
        }

        return resultado;
    }

    /**
     * Sobrescribe el archivo de contactos con la lista dada.
     *
     * @param personas lista completa de contactos
     */
    public void actualizarContactos(List<persona> personas) {
        if (personas == null) {
            return;
        }
        dao.actualizarContactos(personas);
    }
}
