import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;



public class InventarioFrutas {

    //Ruta
    private static final Path RUTA = Paths.get("data/frutas.txt");

    //Memoria de frutas
    private List<Fruta> frutas;
    private Scanner sc;

    public InventarioFrutas(){
        frutas = new ArrayList<>();
        sc = new Scanner(System.in);
    }

    // MENÚ
    //1. Añadir Fruta

    public void anadirFruta() {
        try {
            System.out.println("\n=== Añadir nueva fruta ===");

            System.out.print("ID: ");
            int id = Integer.parseInt(sc.nextLine());
            // Evitar que se repita el ID
            boolean existe = false;
            for (Fruta f : frutas) {
                if (f.getId() == id) {
                    existe = true;
                    break;
                }
            }
            if (existe) {
                System.out.println("Error: ya existe una fruta con el mismo ID.");
                return;
            }

            System.out.print("Nombre: ");
            String nombre = sc.nextLine().trim();
            if (nombre.length() < 2) {
                System.out.println("Error: el nombre debe tener al menos 2 caracteres.");
                return;
            }
            // Evitar que el nombre sea guardado solo con números
            long letras = nombre.chars().filter(Character::isLetter).count();
            if (letras < 2) {
                System.out.println("Error: el nombre debe contener al menos 2 letras.");
                return;
            }

            System.out.print("Precio por kg: ");
            double precioKg = Double.parseDouble(sc.nextLine());
            if (precioKg < 0) {
                System.out.println("Error: el precio no puede ser negativo.");
                return;
            }

            System.out.print("Stock (kg): ");
            int stockKg = Integer.parseInt(sc.nextLine());
            if (stockKg < 0) {
                System.out.println("Error: el stock no puede ser negativo.");
                return;
            }

            frutas.add(new Fruta(id, nombre, precioKg, stockKg));
            System.out.println("¡Fruta añadida correctamente!");

        } catch (NumberFormatException e) {
            System.out.println("Error: formato numérico incorrecto.");
        }
    }


    // 2.Listrar frutas en memoria

    public void listarFrutas() {
        System.out.println("\n=== Listado de frutas ===");
        if (frutas.isEmpty()) {
            System.out.println("No hay frutas que mostrar.");
        } else {
            for (Fruta f : frutas) {
                System.out.println(f.toString());
            }
        }
    }

    //3. Exportar a TXT

    public void exportarTxt() {
        try {
            // Crea una carpeta "data" si no existe para almacenar el TXT
            if (Files.notExists(RUTA.getParent())) {
                Files.createDirectories(RUTA.getParent());
            }

            try (BufferedWriter bw = Files.newBufferedWriter(RUTA, StandardCharsets.UTF_8)) {
                for (Fruta f : frutas) {
                    bw.write(f.toString());
                    bw.newLine();
                }
            }

            System.out.println("Exportación completada: " + RUTA.toAbsolutePath());

        } catch (IOException e) {
            System.out.println("Error al exportar el archivo: " + e.getMessage());
        }
    }

    //4. Importar datos desde TXT

    public void importarTxt() {
        if (Files.notExists(RUTA)) {
            System.out.println("No existe el archivo " + RUTA.toAbsolutePath());
            return;
        }

        try (BufferedReader br = Files.newBufferedReader(RUTA, StandardCharsets.UTF_8)) {
            frutas.clear();
            String linea;

            while ((linea = br.readLine()) != null) {
                if (linea.trim().isEmpty()) continue;

                String[] partes = linea.split(";", -1);
                if (partes.length != 4) {
                    System.err.println("Línea con formato inesperado: " + linea);
                    continue;
                }

                try {
                    int id = Integer.parseInt(partes[0]);
                    String nombre = partes[1];
                    double precioKg = Double.parseDouble(partes[2]);
                    int stockKg = Integer.parseInt(partes[3]);

                    frutas.add(new Fruta(id, nombre, precioKg, stockKg));

                } catch (NumberFormatException ex) {
                    System.err.println("Error en línea: " + linea);
                }
            }

            System.out.println("Importación completada. Se han cargado " + frutas.size() + " frutas.");

        } catch (IOException e) {
            System.out.println("Error al importar el archivo: " + e.getMessage());
        }
    }

    // Menú selección frutería

    public void menu() {
        int opcion = 0;
        do {
            System.out.println("\n=== MENÚ FRUTERÍA BONANA ===");
            System.out.println("1. Añadir fruta");
            System.out.println("2. Listar frutas");
            System.out.println("3. Exportar a TXT");
            System.out.println("4. Importar desde TXT");
            System.out.println("5. Salir");
            System.out.print("Opción: ");

            try {
                opcion = Integer.parseInt(sc.nextLine());
                switch (opcion) {
                    case 1 -> anadirFruta();
                    case 2 -> listarFrutas();
                    case 3 -> exportarTxt();
                    case 4 -> importarTxt();
                    case 5 -> System.out.println("Saliendo del programa...");
                    default -> System.out.println("Opción no válida.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Introduce un número válido.");
            }

        } while (opcion != 5);
    }

    public static void main(String[] args) {
        InventarioFrutas app = new InventarioFrutas();
        app.menu();
    }


}
