import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class Metro {

	protected class InfoLineaMetro {
		protected String name;
		protected String color;
		protected List<String> stops;
	}

	private HashMap<String, InfoLineaMetro> lineasMetro; //información de cada linea
	private EDTreeGraph<String, String> grafoMetro;


	public Metro(String filename) {
		lineasMetro = new HashMap<>();
		grafoMetro = new EDTreeGraph<>(false, true); //grafo no dirigido
		leerGrafo(filename);
	}

	//Lee el fichero con la información de las lineas de metro.
	//Se lee siempre en UTF-8 (en Windows con Java < 18 la codificación por defecto no lo es
	//y las tildes se leerían mal). Si el fichero no existe se lanza una excepción en lugar
	//de terminar el programa con System.exit, para que los tests puedan informar del error.
	private void leerGrafo(String nomfich) {
		Scanner inf;
		try {
			inf = new Scanner(new File(nomfich), StandardCharsets.UTF_8);
		} catch (FileNotFoundException e) {
			throw new UncheckedIOException("Error al abrir el fichero " + nomfich
					+ " (debe estar en el directorio raíz del proyecto)", e);
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
		int NLineasMetro = inf.nextInt(); //numero de lineas de metro

		for (int i = 0; i < NLineasMetro; i++) {  //Para cada linea
			String lineaId = inf.next();  //linea, etiqueta arcos
			InfoLineaMetro linea = new InfoLineaMetro();
			linea.color = inf.next();
			linea.name = inf.next();
			int nparadas = inf.nextInt(); //numero de paradas de esa linea
			inf.nextLine();
			linea.stops = new ArrayList<>();
			String origen = inf.nextLine().trim().toLowerCase();
			linea.stops.add(origen);  //se añade a la información de la línea
			if (!grafoMetro.containsNode(origen))  //Se añade al grafo si no está
				grafoMetro.insertNode(origen);

			String dest;
			for (int j = 1; j < nparadas; j++) {
				dest = inf.nextLine().trim().toLowerCase();
				linea.stops.add(dest);  //se añade a las paradas de la línea
				if (!grafoMetro.containsNode(dest))
					grafoMetro.insertNode(dest);  //Se añade al grafo si no está

				grafoMetro.insertEdge(origen, dest, lineaId); //Se añade el arco al grafo
				origen = dest;
			}
			this.lineasMetro.put(lineaId, linea);
		}
		inf.close();
	}

	public void printMetro() {
		for (String linea : this.lineasMetro.keySet()) {
			InfoLineaMetro infolinea = this.lineasMetro.get(linea);
			System.out.println(linea + " " + infolinea.color + " " + infolinea.name + " estaciones: ");
			System.out.println(infolinea.stops.toString());
		}
		System.out.println("Grafo del metro: ");
		this.grafoMetro.printGraphStructure();
		System.out.println("Numero de estaciones: " + this.grafoMetro.getKeys().size());
	}


	public int getNumeroEstaciones() {
		return grafoMetro.size();
	}


	public Set<String> getEstaciones() {
		return Collections.unmodifiableSet(grafoMetro.getKeys());
	}

	public void printListaEstaciones() {
		Set<String> estaciones = getEstaciones();
		for (String estacion : estaciones)
			System.out.print(estacion + ", ");
		System.out.println();
	}

	//Devuelve la linea que conecta directamente 2 estaciones y null si no están conectadas directamente
	public String estacionesConectadas(String origen, String destino) {
		return this.grafoMetro.getEdgeWeight(origen, destino);
	}

	public Set<String> getLineasEstacion(String estacion) {
		// TO DO EJERCICIO 3
		throw new UnsupportedOperationException("Ejercicio 3 (getLineasEstacion) sin implementar");
	}

	public List<String> getRecorridoLinea(String idlinea, char dir) {
		// TO DO EJERCICIO 4
		throw new UnsupportedOperationException("Ejercicio 4 (getRecorridoLinea) sin implementar");
	}

	public String mismaLinea(String origen, String destino) {
		// TO DO EJERCICIO 5
		throw new UnsupportedOperationException("Ejercicio 5 (mismaLinea) sin implementar");
	}


	public List<Edge<String, String>> ruta(String origen, String destino) {
		// TO DO EJERCICIO 6
		throw new UnsupportedOperationException("Ejercicio 6 (ruta) sin implementar");
	}


	public List<Edge<String, String>> rutaAlternativa(String origen, String destino, String estacionCerrada) {
		//TO DO EJERCICIO 7
		throw new UnsupportedOperationException("Ejercicio 7 (rutaAlternativa) sin implementar");
	}

}
