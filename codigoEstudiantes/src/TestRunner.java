import org.junit.runner.JUnitCore;
import org.junit.runner.Request;
import org.junit.runner.Result;
import org.junit.runner.notification.Failure;

/**
 * Ejecuta los tests de la práctica y muestra un resumen.
 *   java TestRunner                      -> todos los tests
 *   java TestRunner MetroValenciaTest    -> una clase
 *   java TestRunner MetroMadridTest testMetro07RutaAlternativaCasosConcretos -> un test
 */
public class TestRunner {
    private static final Class<?>[] TODAS = {EDTreeGraphTest.class,  MetroValenciaTest.class};

    public static void main(String[] args) throws ClassNotFoundException {
        Request request;
        if (args.length == 0) request = Request.classes(TODAS);
        else if (args.length == 1) request = Request.aClass(Class.forName(args[0]));
        else request = Request.method(Class.forName(args[0]), args[1]);

        Result r = new JUnitCore().run(request);
        for (Failure f : r.getFailures()) {
            System.out.println("FALLO en " + f.getDescription().getClassName() + "." + f.getDescription().getMethodName());
            System.out.println("   " + f.getMessage());
        }
        System.out.println();
        System.out.println("Tests ejecutados: " + r.getRunCount() + "   superados: "
                + (r.getRunCount() - r.getFailureCount()) + "   fallidos: " + r.getFailureCount());
        System.out.println(r.wasSuccessful() ? "PRÁCTICA APTA" : "Hay tests que fallan");
    }
}
