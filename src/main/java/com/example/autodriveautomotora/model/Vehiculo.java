package com.example.autodriveautomotora.model;

public abstract class Vehiculo implements Inspeccionable {
    public static final String ESTADO_INGRESADO = "Ingresado";
    public static final String ESTADO_RESERVADO = "Reservado";
    public static final String ESTADO_VENDIDO = "Vendido";

    // Identificador único inmutable (no posee setter)
    private final String patente;
    private String marca;
    private String modelo;
    private int anio;
    private double precioBase;
    private String estado;
    private Cliente cliente;

    protected Vehiculo(String patente, String marca, String modelo, int anio,
                       double precioBase, String estado, Cliente cliente) {
        this.patente = patente != null ? patente.toUpperCase().trim() : null;
        this.marca = marca;
        this.modelo = modelo;
        this.anio = anio;
        this.precioBase = precioBase;
        this.estado = estado;
        this.cliente = cliente;
    }

    public abstract double calcularPrecioVentaFinal();
    public abstract String getTipoVehiculo();

    public String getPatente() { return patente; }

    public String getMarca() { return marca; }
    public void setMarca(String marca) { this.marca = marca; }

    public String getModelo() { return modelo; }
    public void setModelo(String modelo) { this.modelo = modelo; }

    public int getAnio() { return anio; }
    public void setAnio(int anio) { this.anio = anio; }

    public double getPrecioBase() { return precioBase; }
    public void setPrecioBase(double precioBase) { this.precioBase = precioBase; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente cliente) { this.cliente = cliente; }

    public String getMarcaModelo() { return marca + " " + modelo; }
    public String getClienteNombre() { return cliente != null ? cliente.toString() : "Sin asignar"; }
    public String getClienteRut() { return cliente != null ? cliente.getRut() : ""; }
    public String getPrecioFinalFormateado() { return String.format("$%,.0f", calcularPrecioVentaFinal()); }
}
