package modelo;

/**
 * Clase que representa a un empleado de la empresa ABC.
 * Almacena el RUT y el sueldo base del empleado.
 * Se usa como dato en la tabla de la interfaz gráfica.
 */
public class Empleado {

    // El RUT identifica de forma única a cada empleado
    private int rut;

    // Sueldo actual del empleado (puede cambiar con bonificaciones o modificaciones)
    private double sueldo;

    // ¿Este empleado recibe la bonificación del 5%? (está entre los 30 de menor sueldo)
    private boolean esBeneficiado;

    // Constructor principal: crea un empleado con su rut y sueldo
    public Empleado(int rut, double sueldo) {
        this.rut       = rut;
        this.sueldo    = sueldo;
        this.esBeneficiado = false; // por defecto no es beneficiado aún
    }

    // ────────────────────────── Getters y Setters ──────────────────────────

    public int getRut() {
        return rut;
    }

    public void setRut(int rut) {
        this.rut = rut;
    }

    public double getSueldo() {
        return sueldo;
    }

    public void setSueldo(double sueldo) {
        this.sueldo = sueldo;
    }

    public boolean isEsBeneficiado() {
        return esBeneficiado;
    }

    public void setEsBeneficiado(boolean esBeneficiado) {
        this.esBeneficiado = esBeneficiado;
    }

    /**
     * Calcula el monto de la bonificación: 5% del sueldo.
     * Solo aplica si el empleado está marcado como beneficiado.
     */
    public double calcularBonificacion() {
        return sueldo * 0.05;
    }

    // Representación en texto para mostrar en mensajes o depuración
    @Override
    public String toString() {
        return "RUT: " + rut + " | Sueldo: $" + String.format("%.2f", sueldo);
    }
}
