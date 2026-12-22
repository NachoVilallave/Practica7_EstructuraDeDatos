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
		if (estacion == null) {
			return null;
		}

		String est = estacion.toLowerCase();
		Set<String> lineas = new HashSet<>();

		for (Map.Entry<String, InfoLineaMetro> entry : lineasMetro.entrySet()) {
			if (entry.getValue().stops.contains(est)) {
				lineas.add(entry.getKey());
			}
		}

		if (lineas.isEmpty()) {
			return null;
		}

		return lineas;
	}

	public List<String> getRecorridoLinea(String idlinea, char dir) {
		if (idlinea == null || !lineasMetro.containsKey(idlinea)) {
			return null;
		}

		List<String> recorrido = new ArrayList<>(lineasMetro.get(idlinea).stops);

		if (dir == 'f') {
			return recorrido;
		} else if (dir == 'r') {
			Collections.reverse(recorrido);
			return recorrido;
		}

		return null;
	}

	public String mismaLinea(String origen, String destino) {
		if (origen == null || destino == null) {
			return null;
		}

		String o = origen.toLowerCase();
		String d = destino.toLowerCase();

		for (Map.Entry<String, InfoLineaMetro> entry : lineasMetro.entrySet()) {
			List<String> paradas = entry.getValue().stops;
			if (paradas.contains(o) && paradas.contains(d)) {
				return entry.getKey();
			}
		}

		return null;
	}


	public List<Edge<String, String>> ruta(String origen, String destino) {
		if (origen == null || destino == null) {
			return null;
		}

		String o = origen.toLowerCase();
		String d = destino.toLowerCase();

		if (!grafoMetro.containsNode(o) || !grafoMetro.containsNode(d)) {
			return null;
		}

		List<Edge<String, String>> resultado = new ArrayList<>();
		String linea = mismaLinea(o, d);

		if (linea != null) {
			List<String> stops = lineasMetro.get(linea).stops;
			int idxO = stops.indexOf(o);
			int idxD = stops.indexOf(d);

			if (idxO <= idxD) {
				for (int i = idxO; i <= idxD; i++) {
					resultado.add(new Edge<>(stops.get(i), linea));
				}
			} else {
				for (int i = idxO; i >= idxD; i--) {
					resultado.add(new Edge<>(stops.get(i), linea));
				}
			}
			return resultado;
		}

		Map<String, String> parentNode = new HashMap<>();
		Map<String, String> parentLine = new HashMap<>();
		Queue<String> queue = new LinkedList<>();
		Set<String> visited = new HashSet<>();

		queue.add(o);
		visited.add(o);

		boolean found = false;
		while (!queue.isEmpty()) {
			String current = queue.poll();
			if (current.equals(d)) {
				found = true;
				break;
			}

			for (Edge<String, String> edge : grafoMetro.getAdjacentArcs(current)) {
				String neighbor = edge.getTarget();
				if (!visited.contains(neighbor)) {
					visited.add(neighbor);
					parentNode.put(neighbor, current);
					parentLine.put(neighbor, edge.getWeight());
					queue.add(neighbor);
				}
			}
		}

		if (!found) {
			return resultado;
		}

		String curr = d;
		String lastLine = parentLine.get(d);
		resultado.add(new Edge<>(d, lastLine));

		while (parentNode.containsKey(curr)) {
			String prev = parentNode.get(curr);
			String line = parentLine.get(curr);
			resultado.add(new Edge<>(prev, line));
			curr = prev;
		}

		Collections.reverse(resultado);
		return resultado;
	}


	public List<Edge<String, String>> rutaAlternativa(String origen, String destino, String estacionCerrada) {
		if (origen == null || destino == null) {
			return null;
		}

		String o = origen.toLowerCase();
		String d = destino.toLowerCase();
		String c = estacionCerrada != null ? estacionCerrada.toLowerCase() : null;

		if (!grafoMetro.containsNode(o) || !grafoMetro.containsNode(d)) {
			return null;
		}

		List<Edge<String, String>> resultado = new ArrayList<>();

		if (c != null && (o.equals(c) || d.equals(c))) {
			return resultado;
		}

		List<Edge<String, String>> rutaBase = ruta(o, d);
		boolean pasaPorCerrada = false;

		if (c != null) {
			for (Edge<String, String> edge : rutaBase) {
				if (edge.getTarget().equals(c)) {
					pasaPorCerrada = true;
					break;
				}
			}
		}

		if (!pasaPorCerrada) {
			return rutaBase;
		}

		Map<String, String> parentNode = new HashMap<>();
		Map<String, String> parentLine = new HashMap<>();
		Queue<String> queue = new LinkedList<>();
		Set<String> visited = new HashSet<>();

		queue.add(o);
		visited.add(o);
		if (c != null) {
			visited.add(c);
		}

		boolean found = false;
		while (!queue.isEmpty()) {
			String current = queue.poll();
			if (current.equals(d)) {
				found = true;
				break;
			}

			for (Edge<String, String> edge : grafoMetro.getAdjacentArcs(current)) {
				String neighbor = edge.getTarget();
				if (!visited.contains(neighbor)) {
					visited.add(neighbor);
					parentNode.put(neighbor, current);
					parentLine.put(neighbor, edge.getWeight());
					queue.add(neighbor);
				}
			}
		}

		if (!found) {
			return resultado;
		}

		String curr = d;
		String lastLine = parentLine.get(d);
		resultado.add(new Edge<>(d, lastLine));

		while (parentNode.containsKey(curr)) {
			String prev = parentNode.get(curr);
			String line = parentLine.get(curr);
			resultado.add(new Edge<>(prev, line));
			curr = prev;
		}

		Collections.reverse(resultado);
		return resultado;
	}

}
