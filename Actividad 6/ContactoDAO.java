package ejercicioactividad6;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class ContactoDAO {
    private final Path archivo;

    public ContactoDAO(String nombreArchivo) {
        this.archivo = Paths.get(System.getProperty("user.dir"), nombreArchivo);
    }

    public Path getArchivo() {
        return archivo;
    }

    public List<Contacto> leerTodos() throws IOException {
        List<Contacto> lista = new ArrayList<>();
        if (!Files.exists(archivo)) {
            Files.createFile(archivo);
            return lista;
        }

        try (BufferedReader lector =
                 Files.newBufferedReader(archivo, StandardCharsets.UTF_8)) {
            String linea;
            while ((linea = lector.readLine()) != null) {
                if (linea.trim().isEmpty()) {
                    continue;
                }
                Contacto contacto = Contacto.desdeLinea(linea);
                if (contacto != null) {
                    lista.add(contacto);
                }
            }
        }
        return lista;
    }

    private void guardarTodos(List<Contacto> lista) throws IOException {
        try (BufferedWriter escritor =
                 Files.newBufferedWriter(archivo, StandardCharsets.UTF_8)) {
            for (Contacto contacto : lista) {
                escritor.write(contacto.toLinea());
                escritor.newLine();
            }
        }
    }

    public Contacto buscar(int id) throws IOException {
        for (Contacto contacto : leerTodos()) {
            if (contacto.getId() == id) {
                return contacto;
            }
        }
        return null;
    }

    public boolean crear(Contacto nuevo) throws IOException {
        List<Contacto> lista = leerTodos();
        for (Contacto contacto : lista) {
            if (contacto.getId() == nuevo.getId()) {
                return false;
            }
        }
        lista.add(nuevo);
        guardarTodos(lista);
        return true;
    }

    public boolean actualizar(Contacto modificado) throws IOException {
        List<Contacto> lista = leerTodos();
        for (Contacto contacto : lista) {
            if (contacto.getId() == modificado.getId()) {
                contacto.setNombre(modificado.getNombre());
                contacto.setTelefono(modificado.getTelefono());
                guardarTodos(lista);
                return true;
            }
        }
        return false;
    }

    public boolean eliminar(int id) throws IOException {
        List<Contacto> lista = leerTodos();
        boolean eliminado = lista.removeIf(contacto -> contacto.getId() == id);
        if (eliminado) {
            guardarTodos(lista);
        }
        return eliminado;
    }
}
