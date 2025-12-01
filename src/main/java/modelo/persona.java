package modelo;

import java.util.Objects;

public class persona {

    private String nombre;
    private String telefono;
    private String email;
    private String categoria;
    private boolean favorito;

    // Constructor por defecto
    public persona() {
        this.nombre = "";
        this.telefono = "";
        this.email = "";
        this.categoria = "Otro";
        this.favorito = false;
    }

    // Constructor con parámetros
    public persona(String nombre, String telefono, String email, String categoria, boolean favorito) {
        setNombre(nombre);
        setTelefono(telefono);
        setEmail(email);
        setCategoria(categoria);
        this.favorito = favorito;
    }

    // ========== GETTERS Y SETTERS ==========

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        // Si viene null, lo dejamos en cadena vacía pero siempre recortado
        this.nombre = nombre != null ? nombre.trim() : "";
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        // Podrías agregar más validaciones (solo dígitos, etc.)
        this.telefono = telefono != null ? telefono.trim() : "";
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        // Validación sencilla: no null, contiene @ y algo antes/después
        if (email != null) {
            String limpio = email.trim();
            if (esEmailValido(limpio)) {
                this.email = limpio;
            } else {
                this.email = "";
            }
        } else {
            this.email = "";
        }
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        // No lo paso a minúsculas para que coincida con "Familia", "Amigos", "Trabajo"
        if (categoria != null && !categoria.trim().isEmpty() && !categoria.equalsIgnoreCase("Elija una Categoria")) {
            this.categoria = categoria.trim();
        } else {
            this.categoria = "Otro";
        }
    }

    public boolean isFavorito() {
        return favorito;
    }

    public void setFavorito(boolean favorito) {
        this.favorito = favorito;
    }

    // ========== MÉTODOS DE APOYO ==========

    private boolean esEmailValido(String email) {
        // Validación muy sencilla para no complicar demasiado
        int arroba = email.indexOf('@');
        int punto = email.lastIndexOf('.');

        return arroba > 0 && punto > arroba + 1 && punto < email.length() - 1;
    }

    // Formato para guardar en archivo
    public String datosContacto() {
        // Usamos los valores ya limpios
        return String.format("%s;%s;%s;%s;%s",
                nombre,
                telefono,
                email,
                categoria,
                favorito);
    }

    // Formato para mostrar en lista (por consola, si lo usas)
    public String formatoLista() {
        return String.format("%-30s%-20s%-30s%-15s",
                nombre, telefono, email, categoria);
    }

    // toString para depuración rápida
    @Override
    public String toString() {
        return String.format(
                "Nombre: %s | Teléfono: %s | Email: %s | Categoría: %s | Favorito: %s",
                nombre,
                telefono,
                email,
                categoria,
                favorito ? "Sí" : "No"
        );
    }

    // ========== equals y hashCode ==========
    // Consideramos igual si tiene mismo email o mismo teléfono

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof persona)) return false;
        persona that = (persona) o;

        // Si hay email, se compara por email; si no, por teléfono
        if (!this.email.isEmpty() && !that.email.isEmpty()) {
            return this.email.equalsIgnoreCase(that.email);
        }
        return !this.telefono.isEmpty()
                && !that.telefono.isEmpty()
                && this.telefono.equals(that.telefono);
    }

    @Override
    public int hashCode() {
        // Usamos email si existe, si no teléfono
        if (!email.isEmpty()) {
            return Objects.hash(email.toLowerCase());
        }
        return Objects.hash(telefono);
    }
}
