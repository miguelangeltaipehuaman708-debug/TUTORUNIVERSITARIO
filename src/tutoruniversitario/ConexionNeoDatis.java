package tutoruniversitario;

import org.neodatis.odb.ODB;
import org.neodatis.odb.ODBFactory;

/**
 * Clase encargada de la conexión con la base
 * de datos orientada a objetos NeoDatis.
 */
public class ConexionNeoDatis {

    private static final String BD =
            "TutorUniversitario.neodatis";

    /**
     * Abre la conexión con la base de datos.
     *
     * @return conexión NeoDatis
     */
    public static ODB conectar() {

        String ruta = System.getProperty("tutorias.bd", BD);

        return ODBFactory.open(ruta);
    }

    /**
     * Prueba la conexión a la base de datos.
     *
     * @param args argumentos del programa
     */
    public static void main(String[] args) {

        ODB odb = null;

        try {
            odb = conectar();

            System.out.println(
                "Conexion exitosa a NeoDatis."
            );

        } catch (Exception e) {
            e.printStackTrace();

        } finally {
            if (odb != null) {
                odb.close();
            }
        }
    }
}