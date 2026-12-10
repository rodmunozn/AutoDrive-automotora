package com.example.autodriveautomotora.model;

public class VehiculoUsado extends Vehiculo {
    private int kilometraje;
    private boolean revisionTecnicaAlDia;
    private boolean sinSiniestrosGraves;

    public VehiculoUsado(String patente, String marca, String modelo, int anio,
                         double precioBase, String estado, Cliente cliente,
                         int kilometraje, boolean revisionTecnicaAlDia, boolean sinSiniestrosGraves) {
        super(patente, marca, modelo, anio, precioBase, estado, cliente);
        this.kilometraje = kilometraje;
        this.revisionTecnicaAlDia = revisionTecnicaAlDia;
        this.sinSiniestrosGraves = sinSiniestrosGraves;
    }

    @Override
    public double calcularPrecioVentaFinal() {
        double factorDescuento = (kilometraje > 100000) ? 0.92 : 0.97;
        double precioAjustado = getPrecioBase() * factorDescuento;
        return precioAjustado * 1.03;
    }

    @Override
    public String evaluarEstadoTecnico() {
        if (revisionTecnicaAlDia && sinSiniestrosGraves && kilometraje <= 150000) {
            return "Certificado apto (" + kilometraje + " km)";
        }
        return "Requiere peritaje mecánico o regularizar revisión técnica";
    }

    @Override
    public String getTipoVehiculo() { return "Usado"; }

    public int getKilometraje() { return kilometraje; }
    public void setKilometraje(int kilometraje) { this.kilometraje = kilometraje; }

    public boolean isRevisionTecnicaAlDia() { return revisionTecnicaAlDia; }
    public void setRevisionTecnicaAlDia(boolean revisionTecnicaAlDia) { this.revisionTecnicaAlDia = revisionTecnicaAlDia; }

    public boolean isSinSiniestrosGraves() { return sinSiniestrosGraves; }
    public void setSinSiniestrosGraves(boolean sinSiniestrosGraves) { this.sinSiniestrosGraves = sinSiniestrosGraves; }
}
