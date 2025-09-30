import java.io.*;
import java.util.*;

public class Main {
    public static void main(String[] args) {
        String folderPath = "C:\\Users\\yenni\\OneDrive\\Documentos\\DatosPrimeraEntrega";
        String productosFile = folderPath + "\\productos.txt";
        String vendedoresInfoFile = folderPath + "\\vendedores_info.txt";

        Map<String, Producto> productos = new HashMap<>();
        Map<String, String> vendedores = new HashMap<>();
        Map<String, Double> ventasPorVendedor = new HashMap<>();
        Map<String, Integer> cantidadPorProducto = new HashMap<>();

        // 1️⃣ Leer archivo de productos
        try (BufferedReader reader = new BufferedReader(new FileReader(productosFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(";");
                if (parts.length == 3) {
                    String id = parts[0].trim();
                    String nombre = parts[1].trim();
                    double precio = Double.parseDouble(parts[2].trim());
                    productos.put(id, new Producto(nombre, precio));
                }
            }
        } catch (IOException e) {
            System.out.println("❌ Error leyendo productos: " + e.getMessage());
            return;
        }

        // 2️⃣ Leer archivo de información de vendedores
        try (BufferedReader reader = new BufferedReader(new FileReader(vendedoresInfoFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(";");
                if (parts.length == 4) {
                    String doc = parts[0].trim() + ";" + parts[1].trim();
                    String nombreCompleto = parts[2].trim() + " " + parts[3].trim();
                    vendedores.put(doc, nombreCompleto);
                }
            }
        } catch (IOException e) {
            System.out.println("❌ Error leyendo vendedores: " + e.getMessage());
            return;
        }

        // 3️⃣ Procesar archivos de ventas
        File folder = new File(folderPath);
        File[] files = folder.listFiles((dir, name) ->
            name.endsWith(".txt") &&
            !name.equals("productos.txt") &&
            !name.equals("vendedores_info.txt")
        );

        if (files != null) {
            for (File file : files) {
                try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                    String docLine = reader.readLine(); // primera línea: documento
                    if (docLine == null || !vendedores.containsKey(docLine.trim())) {
                        System.out.println("⚠️ Documento no reconocido en archivo: " + file.getName());
                        continue;
                    }

                    String nombreVendedor = vendedores.get(docLine.trim());
                    double totalVendedor = 0.0;

                    String line;
                    while ((line = reader.readLine()) != null) {
                        String[] parts = line.split(";");
                        if (parts.length >= 2) {
                            String idProducto = parts[0].trim();
                            String cantidadStr = parts[1].trim();

                            try {
                                int cantidad = Integer.parseInt(cantidadStr);
                                if (cantidad < 0) {
                                    System.out.println("⚠️ Cantidad negativa en archivo: " + file.getName() + " → " + line);
                                    continue;
                                }

                                if (productos.containsKey(idProducto)) {
                                    Producto p = productos.get(idProducto);
                                    totalVendedor += cantidad * p.precio;
                                    cantidadPorProducto.put(p.nombre, cantidadPorProducto.getOrDefault(p.nombre, 0) + cantidad);
                                } else {
                                    System.out.println("⚠️ Producto no encontrado: " + idProducto + " en archivo: " + file.getName());
                                }
                            } catch (NumberFormatException e) {
                                System.out.println("⚠️ Cantidad inválida en archivo: " + file.getName() + " → " + line);
                            }
                        }
                    }

                    ventasPorVendedor.put(nombreVendedor, ventasPorVendedor.getOrDefault(nombreVendedor, 0.0) + totalVendedor);
                } catch (IOException e) {
                    System.out.println("⚠️ Error procesando archivo " + file.getName() + ": " + e.getMessage());
                }
            }
        }

        // 4️⃣ Generar reporte de vendedores
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(folderPath + "\\reporte_vendedores.csv"))) {
            ventasPorVendedor.entrySet().stream()
                .sorted((a, b) -> Double.compare(b.getValue(), a.getValue()))
                .forEach(entry -> {
                    try {
                        writer.write(entry.getKey() + ";" + String.format("%.2f", entry.getValue()));
                        writer.newLine();
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                });
        } catch (IOException e) {
            System.out.println("❌ Error escribiendo reporte de vendedores: " + e.getMessage());
        }

        // 5️⃣ Generar reporte de productos
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(folderPath + "\\reporte_productos.csv"))) {
            cantidadPorProducto.entrySet().stream()
                .sorted((a, b) -> Integer.compare(b.getValue(), a.getValue()))
                .forEach(entry -> {
                    try {
                        writer.write(entry.getKey() + ";" + entry.getValue());
                        writer.newLine();
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                });
        } catch (IOException e) {
            System.out.println("❌ Error escribiendo reporte de productos: " + e.getMessage());
        }

        System.out.println("✅ Reportes generados exitosamente.");
    }

    // Clase auxiliar para productos
    static class Producto {
        String nombre;
        double precio;

        Producto(String nombre, double precio) {
            this.nombre = nombre;
            this.precio = precio;
        }
    }
}

