package com.example.autodriveautomotora.model;

public class VehiculoNuevo extends Vehiculo {
    private int mesesGarantia;
    private double bonoMarca;
    private boolean preEntregaAprobada;

    public VehiculoNuevo(String patente, String marca, String modelo, int anio,
                         double precioBase, String estado, Cliente cliente,
                         int mesesGarantia, double bonoMarca, boolean preEntregaAprobada) {
        super(patente, marca, modelo, anio, precioBase, estado, cliente);
        this.mesesGarantia = mesesGarantia;
        this.bonoMarca = bonoMarca;
        this.preEntregaAprobada = preEntregaAprobada;
    }

    @Override
    public double calcularPrecioVentaFinal() {
        double netoConBono = Math.max(0, getPrecioBase() - bonoMarca);
        return netoConBono * 1.19;
    }

    @Override
    public String evaluarEstadoTecnico() {
        if (preEntregaAprobada && mesesGarantia >= 12) {
            return "Apto para entrega inmediata (" + mesesGarantia + " meses garantía)";
        }
        return "Pendiente revisión PDI / garantía insuficiente";
    }

    @Override
    public String getTipoVehiculo() { return "Nuevo"; }

    public int getMesesGarantia() { return mesesGarantia; }
    public void setMesesGarantia(int mesesGarantia) { this.mesesGarantia = mesesGarantia; }

    public double getBonoMarca() { return bonoMarca; }
    public void setBonoMarca(double bonoMarca) { this.bonoMarca = bonoMarca; }

    public boolean isPreEntregaAprobada() { return preEntregaAprobada; }
    public void setPreEntregaAprobada(boolean preEntregaAprobada) { this.preEntregaAprobada = preEntregaAprobada; }
}
