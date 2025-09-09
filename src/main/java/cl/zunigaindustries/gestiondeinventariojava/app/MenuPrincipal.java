package cl.zunigaindustries.gestiondeinventariojava.app;

import cl.zunigaindustries.gestiondeinventariojava.dominio.Inventario;
import cl.zunigaindustries.gestiondeinventariojava.dominio.Producto;
import java.io.IOException;
import java.util.Scanner;
import java.util.List;

public class MenuPrincipal {

    private Inventario inventario;
    private Scanner scanner;

    public MenuPrincipal() {
        inventario = new Inventario();
        scanner = new Scanner(System.in);
    }

    public void mostrarMenu() {
        int opcion;
        do {
            System.out.println("\n=== SISTEMA DE GESTIÓN DE INVENTARIO ===");
            System.out.println("1. Agregar producto");
            System.out.println("2. Eliminar producto");
            System.out.println("3. Buscar producto por código");
            System.out.println("4. Buscar productos por nombre");
            System.out.println("5. Listar todos los productos");
            System.out.println("6. Generar informe de inventario");
            System.out.println("7. Actualizar producto (precio / stock / nombre / descripcion)");
            System.out.println("8. Exportar a CSV");
            System.out.println("9. Importar desde CSV");
            System.out.println("0. Salir");
            System.out.print("Seleccione una opción: ");

            if (scanner.hasNextInt()) {
                opcion = scanner.nextInt();
                scanner.nextLine(); // limpiar buffer
            } else {
                scanner.nextLine(); // descartar entrada no numérica
                opcion = -1;
            }

            switch (opcion) {
                case 1:
                    agregarProducto();
                    break;
                case 2:
                    eliminarProducto();
                    break;
                case 3:
                    buscarPorCodigo();
                    break;
                case 4:
                    buscarPorNombre();
                    break;
                case 5:
                    listarProductos();
                    break;
                case 6:
                    generarInforme();
                    break;
                case 7:
                    actualizarProducto();
                    break;
                case 8: {
                    String ruta = leerNoVacio("Ruta destino CSV (p.ej. inventario.csv): ");
                    try {
                        inventario.exportarCSV(java.nio.file.Path.of(ruta));
                        System.out.println("Exportado correctamente a " + ruta);
                    } catch (IOException e) {
                        System.out.println("Error exportando CSV: " + e.getMessage());
                    }
                    break;
                }
                case 9: {
                    String ruta = leerNoVacio("Ruta origen CSV (p.ej. inventario.csv): ");
                    try {
                        Inventario.ResultadoImportacion respuesta = inventario.importarCSV(java.nio.file.Path.of(ruta));
                        System.out.printf(
                                "Importación finalizada. Leídas: %d | Nuevas: %d | Actualizadas: %d | Fallidas: %d%n",
                                respuesta.leidas, respuesta.nuevas, respuesta.actualizadas, respuesta.fallidas
                        );
                    } catch (IOException e) {
                        System.out.println("Error importando CSV: " + e.getMessage());
                    }
                    break;
                }
                case 0:
                    System.out.println("Saliendo del sistema...");
                    break;
                default:
                    System.out.println("Opción inválida. Ingrese un número.");
            }
        } while (opcion != 0);
    }

    private void agregarProducto() {
        System.out.println("\n--- AGREGAR NUEVO PRODUCTO ---");
        System.out.print("Código: ");
        String codigo = scanner.nextLine();

        System.out.print("Nombre: ");
        String nombre = scanner.nextLine();

        System.out.print("Descripción: ");
        String descripcion = scanner.nextLine();

        double precio = leerDouble("Precio: ");

        int stock = leerEntero("Cantidad en stock: ");
        
        try {
        Producto nuevoProducto = new Producto(codigo, nombre, descripcion, precio, stock);
        inventario.agregarProducto(nuevoProducto);
        } catch (IllegalArgumentException e){
            System.out.println("Error al crear el producto: " + e.getMessage());            
        }
    }

    private void eliminarProducto() {
        System.out.println("\n--- ELIMINAR PRODUCTO ---");
        System.out.print("Ingrese el código del producto a eliminar: ");
        String codigo = scanner.nextLine();
        inventario.eliminarProducto(codigo);
    }

    private void buscarPorCodigo() {
        System.out.println("\n--- BUSCAR PRODUCTO POR CÓDIGO ---");
        System.out.print("Ingrese el código: ");
        String codigo = scanner.nextLine();

        Producto producto = inventario.buscarProductoPorCodigo(codigo);
        if (producto != null) {
            System.out.println("\nProducto encontrado:");
            System.out.println(producto.obtenerDescripcionDetallada());
        } else {
            System.out.println("Producto no encontrado.");
        }
    }

    private void buscarPorNombre() {
        System.out.println("\n--- BUSCAR PRODUCTOS POR NOMBRE ---");
        System.out.print("Ingrese el nombre a buscar: ");
        String nombre = scanner.nextLine();

        List<Producto> resultados = inventario.buscarProductosPorNombre(nombre);
        if (resultados.isEmpty()) {
            System.out.println("No se encontraron productos.");
        } else {
            System.out.println("\nProductos encontrados (" + resultados.size() + "):");
            for (Producto producto : resultados) {
                System.out.println(producto.obtenerDescripcionDetallada());
                System.out.println("--------------------------------");
            }
        }
    }

    private void listarProductos() {
        List<Producto> productos = inventario.listarProductos();
        if (productos.isEmpty()) {
            System.out.println("\nNo hay productos en el inventario.");
        } else {
            System.out.println("\n--- LISTA DE PRODUCTOS ---");
            for (Producto producto : productos) {
                System.out.println(producto.obtenerDescripcionDetallada());
                System.out.println("--------------------------------");
            }
        }
    }

    private void generarInforme() {
        inventario.generarInformeInventario();
    }

    private void actualizarProducto() {
        System.out.println("\n--- ACTUALIZAR PRODUCTO ---");
        String codigo = leerNoVacio("Código del producto a actualizar: ");

        Producto existente = inventario.buscarProductoPorCodigo(codigo);
        if (existente == null) {
            System.out.println("No existe un producto con código " + codigo);
            return;
        }

        System.out.println("\nEstado actual:");
        System.out.println(existente.obtenerDescripcionDetallada());

        int op;
        do {
            System.out.println("\n¿Qué desea actualizar?");
            System.out.println("1. Precio");
            System.out.println("2. Stock");
            System.out.println("3. Nombre");
            System.out.println("4. Descripcion");
            System.out.println("0. Volver");
            op = leerEntero("Opción: ");

            try {
                switch (op) {
                    case 1: {
                        double nuevoPrecio = leerDouble("Nuevo precio: ");
                        boolean ok = inventario.actualizarPrecio(codigo, nuevoPrecio);
                        System.out.println(ok ? "Precio actualizado correctamente."
                                : "No se pudo actualizar el precio.");
                        break;
                    }
                    case 2: {
                        int nuevoStock = leerEntero("Nuevo stock: ");
                        boolean ok = inventario.actualizarStock(codigo, nuevoStock);
                        System.out.println(ok ? "Stock actualizado correctamente."
                                : "No se pudo actualizar el stock.");
                        break;
                    }
                    case 3: {
                        String nuevoNombre = leerNoVacio("Nuevo nombre: ");
                        boolean ok = inventario.actualizarNombre(codigo, nuevoNombre);
                        System.out.println(ok ? "Nombre actualizado correctamente."
                                : "No se pudo actualizar el nombre.");
                        break;
                    }
                    case 4: {
                        String nuevaDescripcion = leerNoVacio("Nueva descripcion: ");
                        boolean ok = inventario.actualizarDescripcion(codigo, nuevaDescripcion);
                        System.out.println(ok ? "Descripcion actualizada correctamente."
                                : "No se pudo actualizar la descripcion.");
                        break;
                    }
                    case 0:
                        System.out.println("Volviendo al menú principal...");
                        break;
                    default:
                        System.out.println("Opción no válida.");
                }
            } catch (IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            }
        } while (op != 0);
    }

    private int leerEntero(String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = scanner.nextLine().trim();
            try {
                return Integer.parseInt(s);
            } catch (NumberFormatException e) {
                System.out.println("Ingrese un entero válido.");
            }
        }
    }

    private double leerDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = scanner.nextLine().trim();
            try {
                return Double.parseDouble(s);
            } catch (NumberFormatException e) {
                System.out.println("Ingrese un número válido.");
            }
        }
    }

    private String leerNoVacio(String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = scanner.nextLine();
             if (s != null && !s.isBlank()) {
                return s.trim();
            }
            System.out.println("El valor no puede estar vacío.");
        }
    }

}
