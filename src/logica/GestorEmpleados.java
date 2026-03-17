package logica;

import modelo.Empleado;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * Clase que maneja toda la lógica de negocio de los empleados.
 *
 * ¿Por qué dos arreglos paralelos?
 * La guía pide almacenar los datos en:
 *   int[]    rut[n]    → guarda los RUT de los 100 empleados
 *   double[] sueldo[n] → guarda el sueldo de cada uno (mismo índice = mismo empleado)
 *
 * ¿Por qué usamos un HashMap además?
 * Para aplicar la BÚSQUEDA POR HASH: el HashMap asocia cada RUT
 * con el índice donde está almacenado en los arreglos.
 * Esto hace que la búsqueda por RUT sea O(1) en lugar de recorrer todo el arreglo.
 */
public class GestorEmpleados {

    // ──────────────────── Constantes ────────────────────
    private static final int CAPACIDAD      = 100; // máximo de empleados
    private static final int CANT_BENEFICIADOS = 30; // los 30 de menor sueldo

    // ──────────────────── Arreglos paralelos (estructura requerida por la guía) ────────────────────
    private int[]    rut;    // arreglo de RUTs
    private double[] sueldo; // arreglo de sueldos (mismo índice = mismo empleado)
    private int      cantidadActual; // cuántos empleados hay realmente en este momento

    /**
     * HashMap para la búsqueda HASH:
     * Clave   → RUT del empleado (int)
     * Valor   → índice en los arreglos paralelos (int)
     *
     * Así podemos encontrar un empleado por su RUT en tiempo constante (O(1))
     * sin tener que recorrer el arreglo completo uno por uno.
     */
    private HashMap<Integer, Integer> tablaHash;

    // ──────────────────── Constructor ────────────────────

    public GestorEmpleados() {
        rut            = new int[CAPACIDAD];
        sueldo         = new double[CAPACIDAD];
        cantidadActual = 0;
        tablaHash      = new HashMap<>();
    }

    // ═══════════════════════════════════════════════════════
    //               OPERACIONES CRUD
    // ═══════════════════════════════════════════════════════

    /**
     * Agrega un nuevo empleado al sistema.
     * Registra RUT y sueldo en los arreglos paralelos,
     * y actualiza la tabla HASH para búsquedas rápidas.
     *
     * @return true si se pudo agregar, false si ya está lleno o el RUT ya existe.
     */
    public boolean agregarEmpleado(int rutNuevo, double sueldoNuevo) {
        if (cantidadActual >= CAPACIDAD) {
            return false; // no hay espacio
        }
        if (tablaHash.containsKey(rutNuevo)) {
            return false; // el RUT ya existe
        }

        // Guardamos en la siguiente posición libre de los arreglos
        rut[cantidadActual]    = rutNuevo;
        sueldo[cantidadActual] = sueldoNuevo;

        // Registramos en la tabla HASH: RUT → índice en el arreglo
        tablaHash.put(rutNuevo, cantidadActual);

        cantidadActual++;
        return true;
    }

    /**
     * Busca un empleado por su RUT usando la función HASH.
     * En lugar de recorrer el arreglo uno por uno, consultamos
     * directamente el índice en O(1) gracias al HashMap.
     *
     * @return objeto Empleado si lo encuentra, null si no existe.
     */
    public Empleado buscarPorRut(int rutBuscado) {
        // Búsqueda HASH: pedimos el índice directamente
        Integer indice = tablaHash.get(rutBuscado);

        if (indice == null) {
            return null; // no encontrado
        }

        // Creamos el objeto Empleado con los datos de los arreglos
        return new Empleado(rut[indice], sueldo[indice]);
    }

    /**
     * Modifica el sueldo de un empleado buscándolo por RUT (usando HASH).
     *
     * @return true si se modificó, false si el RUT no existe.
     */
    public boolean modificarSueldo(int rutEmpleado, double nuevoSueldo) {
        Integer indice = tablaHash.get(rutEmpleado);

        if (indice == null) {
            return false; // empleado no encontrado
        }

        // Actualizamos directamente en el arreglo usando el índice recuperado
        sueldo[indice] = nuevoSueldo;
        return true;
    }

    /**
     * Elimina un empleado del sistema dado su RUT.
     * Para mantener los arreglos compactos, movemos el último elemento
     * a la posición del eliminado ("swap con el último").
     *
     * @return true si se eliminó, false si no existe.
     */
    public boolean eliminarEmpleado(int rutEmpleado) {
        Integer indice = tablaHash.get(rutEmpleado);

        if (indice == null) {
            return false;
        }

        // Para no dejar "huecos" en el arreglo, copiamos el último elemento
        // en la posición del eliminado
        int ultimoIndice = cantidadActual - 1;

        if (indice != ultimoIndice) {
            // Copiamos datos del último al lugar del eliminado
            rut[indice]    = rut[ultimoIndice];
            sueldo[indice] = sueldo[ultimoIndice];

            // Actualizamos el HashMap para el elemento que se movió
            tablaHash.put(rut[indice], indice);
        }

        // Eliminamos el último (ya fue copiado o era el mismo)
        cantidadActual--;
        tablaHash.remove(rutEmpleado);

        return true;
    }

    // ═══════════════════════════════════════════════════════
    //               LÓGICA DE BONIFICACIONES
    // ═══════════════════════════════════════════════════════

    /**
     * Identifica los 30 empleados con menor sueldo (los beneficiados).
     * Usa un algoritmo de selección parcial para encontrar los 30 mínimos
     * sin ordenar todo el arreglo.
     *
     * @return lista de Empleado con los 30 de menor sueldo, ya marcados como beneficiados.
     */
    public List<Empleado> obtenerBeneficiados() {
        List<Empleado> beneficiados = new ArrayList<>();

        if (cantidadActual == 0) return beneficiados;

        int cantidad = Math.min(CANT_BENEFICIADOS, cantidadActual);

        // Copiamos los arreglos originales para no modificar el orden real
        int[]    rutCopia    = new int[cantidadActual];
        double[] sueldoCopia = new double[cantidadActual];

        for (int i = 0; i < cantidadActual; i++) {
            rutCopia[i]    = rut[i];
            sueldoCopia[i] = sueldo[i];
        }

        // Selección de los 30 mínimos: buscamos el mínimo, lo agregamos, lo "eliminamos" del espacio de búsqueda
        for (int i = 0; i < cantidad; i++) {
            int    indiceMenor = i;
            double menorSueldo = sueldoCopia[i];

            for (int j = i + 1; j < cantidadActual; j++) {
                if (sueldoCopia[j] < menorSueldo) {
                    menorSueldo  = sueldoCopia[j];
                    indiceMenor  = j;
                }
            }

            // Intercambiamos para "separar" el mínimo encontrado
            double tempS = sueldoCopia[i]; sueldoCopia[i] = sueldoCopia[indiceMenor]; sueldoCopia[indiceMenor] = tempS;
            int    tempR = rutCopia[i];    rutCopia[i]    = rutCopia[indiceMenor];    rutCopia[indiceMenor]    = tempR;

            Empleado e = new Empleado(rutCopia[i], sueldoCopia[i]);
            e.setEsBeneficiado(true);
            beneficiados.add(e);
        }

        return beneficiados;
    }

    /**
     * Calcula el costo total de todas las bonificaciones (5% del sueldo
     * de los 30 empleados con menor remuneración).
     */
    public double calcularCostoTotalBonificaciones() {
        List<Empleado> beneficiados = obtenerBeneficiados();
        double total = 0;
        for (Empleado e : beneficiados) {
            total += e.calcularBonificacion();
        }
        return total;
    }

    /**
     * Devuelve el empleado beneficiado con mayor bonificación
     * (el que tiene mayor sueldo dentro de los 30 de menor remuneración).
     */
    public Empleado obtenerMayorBonificacion() {
        List<Empleado> beneficiados = obtenerBeneficiados();
        if (beneficiados.isEmpty()) return null;

        Empleado mayor = beneficiados.get(0);
        for (Empleado e : beneficiados) {
            if (e.getSueldo() > mayor.getSueldo()) {
                mayor = e;
            }
        }
        return mayor;
    }

    /**
     * Devuelve el empleado beneficiado con menor bonificación
     * (el que tiene menor sueldo de todos los empleados).
     */
    public Empleado obtenerMenorBonificacion() {
        List<Empleado> beneficiados = obtenerBeneficiados();
        if (beneficiados.isEmpty()) return null;

        Empleado menor = beneficiados.get(0);
        for (Empleado e : beneficiados) {
            if (e.getSueldo() < menor.getSueldo()) {
                menor = e;
            }
        }
        return menor;
    }

    // ═══════════════════════════════════════════════════════
    //               MÉTODOS DE CONSULTA GENERAL
    // ═══════════════════════════════════════════════════════

    /**
     * Retorna todos los empleados actuales como lista de objetos Empleado.
     * Se usa para rellenar la tabla en la interfaz gráfica.
     */
    public List<Empleado> obtenerTodos() {
        List<Empleado> lista = new ArrayList<>();
        for (int i = 0; i < cantidadActual; i++) {
            lista.add(new Empleado(rut[i], sueldo[i]));
        }
        return lista;
    }

    public int getCantidadActual() {
        return cantidadActual;
    }

    public int getCapacidad() {
        return CAPACIDAD;
    }

    public int getCantBeneficiados() {
        return CANT_BENEFICIADOS;
    }

    /**
     * Carga datos de prueba aleatorios para facilitar las pruebas del sistema.
     * Genera 50 empleados con RUTs y sueldos ficticios.
     */
    public void cargarDatosPrueba() {
        int[] ruts = {
            12345678, 23456789, 34567890, 45678901, 56789012,
            67890123, 78901234, 89012345, 90123456, 11223344,
            22334455, 33445566, 44556677, 55667788, 66778899,
            77889900, 88990011, 99001122, 10203040, 20304050,
            30405060, 40506070, 50607080, 60708090, 70809010,
            80910111, 91011121, 10111213, 11121314, 12131415,
            13141516, 14151617, 15161718, 16171819, 17181920,
            18192021, 19202122, 20212223, 21222324, 22232425,
            23242526, 24252627, 25262728, 26272829, 27282930,
            28293031, 29303132, 30313233, 31323334, 32333435
        };

        double[] sueldos = {
            850000, 1200000, 950000, 2100000, 750000,
            3200000, 680000, 1450000, 900000, 1800000,
            720000, 2500000, 810000, 1350000, 990000,
            1750000, 640000, 2900000, 870000, 1600000,
            700000, 1100000, 820000, 3500000, 760000,
            1250000, 930000, 2200000, 690000, 1400000,
            780000, 1950000, 860000, 2800000, 710000,
            1550000, 840000, 2400000, 670000, 1700000,
            890000, 3100000, 730000, 1300000, 960000,
            1850000, 650000, 2600000, 800000, 1450000
        };

        for (int i = 0; i < ruts.length; i++) {
            agregarEmpleado(ruts[i], sueldos[i]);
        }
    }
}
