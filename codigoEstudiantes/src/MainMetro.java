import java.util.Iterator;
import java.util.List;
import java.util.Scanner;
import java.util.Set;

public class MainMetro {
    public static void printMenu() {
        System.out.println("Elige una opción:");
        System.out.println("1. Ver la información del metro ");
        System.out.println("2. Imprimir el listado de estaciones");
        System.out.println("3. Imprimir el recorrido de una línea ");
        System.out.println("4. Ver las líneas que hay en una estación");
        System.out.println("5. Calcular la ruta entre 2 estaciones");
        System.out.println("6. Calcular una ruta alternativa con una estación cerrada");
        System.out.println("0. Salir");
        System.out.println("Opcion?: ");
    }

    // Escribe una ruta como: origen -> L1 -> estación -> L3 -> ... -> destino
    public static String rutaToString(List<Edge<String, String>> ruta) {
        if (ruta == null) return "Alguna de las estaciones no existe";
        if (ruta.isEmpty()) return "No hay ruta posible";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < ruta.size() - 1; i++)
            sb.append(ruta.get(i).getTarget()).append(" -> ").append(ruta.get(i).getWeight()).append(" -> ");
        sb.append(ruta.get(ruta.size() - 1).getTarget());
        sb.append("   (").append(ruta.size() - 1).append(" paradas)");
        return sb.toString();
    }

    public static void main(String[] args) {
        // Fichero de datos: primer argumento del programa o, por defecto, el metro de Madrid
        String fichero = args.length > 0 ? args[0] : "metroValencia2026.txt";
        Metro metro = new Metro(fichero);
        Scanner teclado = new Scanner(System.in);
        int opcion = 1;
        while (opcion != 0) {
            do {
                printMenu();
                opcion = teclado.nextInt();
                teclado.nextLine();
            } while (opcion < 0 || opcion > 6);
            if (opcion == 1) {
                metro.printMetro();
            } else if (opcion == 2) {
                Set<String> estaciones = metro.getEstaciones();
                int i = 0;
                Iterator<String> it = estaciones.iterator();
                while (it.hasNext()) {
                    int j = 0;
                    while (i < estaciones.size() && j < 8) {//8 estaciones por linea para visualización
                        System.out.print(it.next() + " - ");
                        j++;
                        i++;
                    }
                    System.out.println();
                }

            } else if (opcion == 3) {
                System.out.println("De qué línea de metro quieres el recorrido?");
                String linea = teclado.next();
                System.out.println("Teclea 'f' para ver las estaciones en sentido normal o 'r' para verlas en sentido contrario");
                String sentido = teclado.next();
                char dir = sentido.charAt(0);
                if (dir != 'f' && dir != 'r') {
                    System.out.println("Error en la introducción de datos");
                    dir = 'f';
                }
                List<String> estaciones = metro.getRecorridoLinea(linea, dir);
                if (estaciones != null)
                    System.out.println("Estaciones de la linea " + linea + ": " + estaciones.toString());
                else
                    System.out.println("La línea " + linea + " no existe");
            } else if (opcion == 4) {
                System.out.println("De qué estación quieres saber las líneas?");
                String estacion = teclado.nextLine();
                Set<String> lineas = metro.getLineasEstacion(estacion.trim().toLowerCase());
                if (lineas != null)
                    System.out.println("Las lineas que se pueden coger en " + estacion + " son: " + lineas.toString());
                else
                    System.out.println("La estación " + estacion + " no existe");
            } else if (opcion == 5) {
                System.out.println("Estación origen del recorrido: ");
                String estacionOrigen = teclado.nextLine().trim().toLowerCase();
                System.out.println("Estación destino del recorrido: ");
                String estacionDestino = teclado.nextLine().trim().toLowerCase();
                System.out.println(rutaToString(metro.ruta(estacionOrigen, estacionDestino)));
            } else if (opcion == 6) {
                System.out.println("Estación origen del recorrido: ");
                String estacionOrigen = teclado.nextLine().trim().toLowerCase();
                System.out.println("Estación destino del recorrido: ");
                String estacionDestino = teclado.nextLine().trim().toLowerCase();
                System.out.println("Estación cerrada: ");
                String cerrada = teclado.nextLine().trim().toLowerCase();
                System.out.println(rutaToString(metro.rutaAlternativa(estacionOrigen, estacionDestino, cerrada)));
            }
        }
    }
}
