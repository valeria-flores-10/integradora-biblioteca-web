package bot;

import org.json.JSONArray;
import org.json.JSONObject;

public class LogicaBot {

    private final ClienteApi api = new ClienteApi();

    public String responder(String mensaje) {
        String texto = mensaje.trim();
        String minusculas = texto.toLowerCase();

        try {
            if (minusculas.equals("hola") || minusculas.equals("menu") || minusculas.equals("/start")) {
                return menu();
            }
            if (minusculas.equals("listar")) {
                return listar();
            }
            if (minusculas.startsWith("buscar")) {
                return buscar(texto);
            }
            if (minusculas.equals("autores")) {
                return autores();
            }
            if (minusculas.startsWith("agregar")) {
                return agregar(texto);
            }
            return "No entendi. Escribe menu para ver lo que puedo hacer.";
        } catch (Exception e) {
            return "No pude conectar con la API. Revisa que este en linea e intentalo de nuevo.";
        }
    }

    private String menu() {
        return "Hola, soy el bot de la Biblioteca. Esto puedo hacer:\n"
                + "- listar: ver todos los libros\n"
                + "- buscar <id>: ver un libro por su id (ej. buscar 1)\n"
                + "- autores: ver los autores con sus libros\n"
                + "- agregar Titulo, Seccion, AutorId (ej. agregar El Principito, Infantil, 2)";
    }

    // 1. COMANDO: listar
    private String listar() throws Exception {
        String json = api.get("/api/libros");
        if (json == null) {
            return "La API no encontro la ruta de libros.";
        }
        JSONArray libros = new JSONArray(json);
        if (libros.isEmpty()) {
            return "No hay libros registrados todavia.";
        }

        StringBuilder sb = new StringBuilder("Libros en la biblioteca:\n");
        for (int i = 0; i < libros.length(); i++) {
            JSONObject l = libros.getJSONObject(i);
            sb.append(l.getInt("id")).append(". ")
                    .append(l.getString("titulo"))
                    .append(" [").append(l.getString("seccion")).append("]")
                    .append(" - Autor: ").append(l.optString("autorNombre", "Sin autor"));

            if (!l.isNull("multaPorDia")) {
                sb.append(" (Multa/dia: $").append(l.getDouble("multaPorDia")).append(")");
            }
            sb.append("\n");
        }
        return sb.toString();
    }

    // 2. COMANDO: buscar <id>
    private String buscar(String texto) throws Exception {
        String[] partes = texto.split(" ");
        if (partes.length < 2) {
            return "Escribe el ID del libro. Ejemplo: buscar 1";
        }
        String id = partes[1].trim();
        String json = api.get("/api/libros/" + id);

        if (json == null) {
            return "No encontre ningun libro con el ID " + id + ".";
        }

        JSONObject l = new JSONObject(json);
        StringBuilder sb = new StringBuilder("Libro encontrado:\n");
        sb.append("ID: ").append(l.getInt("id")).append("\n")
                .append("Titulo: ").append(l.getString("titulo")).append("\n")
                .append("Seccion: ").append(l.getString("seccion")).append("\n")
                .append("Autor: ").append(l.optString("autorNombre", "Sin autor")).append("\n");

        if (!l.isNull("multaPorDia")) {
            sb.append("Multa por dia: $").append(l.getDouble("multaPorDia"));
        } else {
            sb.append("Multa por dia: No disponible");
        }
        return sb.toString();
    }

    // 3. COMANDO: autores (vista de la relacion 1 a muchos)
    private String autores() throws Exception {
        String json = api.get("/api/autores");
        if (json == null) {
            return "No se pudieron obtener los autores.";
        }
        JSONArray listaAutores = new JSONArray(json);
        if (listaAutores.isEmpty()) {
            return "No hay autores registrados.";
        }

        StringBuilder sb = new StringBuilder("Autores y sus libros:\n\n");
        for (int i = 0; i < listaAutores.length(); i++) {
            JSONObject a = listaAutores.getJSONObject(i);
            int autorId = a.getInt("id");
            sb.append(autorId).append(". ").append(a.getString("nombre"))
                    .append(" (").append(a.optString("nacionalidad", "")).append(")\n");

            // Consultamos los libros de este autor
            String jsonLibros = api.get("/api/autores/" + autorId + "/libros");
            if (jsonLibros != null) {
                JSONArray librosAutor = new JSONArray(jsonLibros);
                if (librosAutor.isEmpty()) {
                    sb.append("   - Sin libros registrados\n");
                } else {
                    for (int j = 0; j < librosAutor.length(); j++) {
                        JSONObject l = librosAutor.getJSONObject(j);
                        sb.append("   - ").append(l.getString("titulo"))
                                .append(" (").append(l.getString("seccion")).append(")\n");
                    }
                }
            }
        }
        return sb.toString();
    }

    // 4. COMANDO: agregar Titulo, Seccion, AutorId
    private String agregar(String texto) throws Exception {
        String sinComando = texto.substring("agregar".length()).trim();
        String[] datos = sinComando.split(",");

        if (datos.length < 3) {
            return "Formato incorrecto. Usa:\nagregar Titulo, Seccion, AutorId\nEjemplo: agregar El Principito, Infantil, 2";
        }

        String titulo = datos[0].trim();
        String seccion = datos[1].trim();
        Long autorId;
        try {
            autorId = Long.parseLong(datos[2].trim());
        } catch (NumberFormatException e) {
            return "El ID del autor debe ser un numero. Ejemplo: agregar El Principito, Infantil, 2";
        }

        JSONObject nuevoLibro = new JSONObject();
        nuevoLibro.put("titulo", titulo);
        nuevoLibro.put("seccion", seccion);
        nuevoLibro.put("autorId", autorId);

        int codigo = api.post("/api/libros", nuevoLibro.toString());

        if (codigo == 201) {
            return "Libro '" + titulo + "' agregado correctamente.";
        } else if (codigo == 401) {
            return "Error 401: Credenciales incorrectas en credenciales.txt.";
        } else if (codigo == 400 || codigo == 404) {
            return "No se pudo crear el libro (error " + codigo + "). Revisa que los datos y el ID del autor existan.";
        } else {
            return "Error inesperado de la API (codigo " + codigo + ").";
        }
    }
}
