package ejercicioactividad6;

public class Contacto {
    private final int id;
    private String nombre;
    private String telefono;

    public Contacto(int id, String nombre, String telefono) {
        this.id = id;
        this.nombre = nombre;
        this.telefono = telefono;
    }

    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String toLinea() {
        return id + ";" + nombre + ";" + telefono;
    }

    public static Contacto desdeLinea(String linea) {
        String[] partes = linea.split(";", -1);
        if (partes.length != 3) {
            return null;
        }

        try {
            int id = Integer.parseInt(partes[0].trim());
            String nombre = partes[1].trim();
            String telefono = partes[2].trim();
            if (nombre.isEmpty() || telefono.isEmpty()) {
                return null;
            }
            return new Contacto(id, nombre, telefono);
        } catch (NumberFormatException excepcion) {
            return null;
        }
    }
}
