package org.example;

import java.io.Serializable;

public class Pelanggan {
    private String id;
    private String nama;
    private String golongan;
    private int pemakaian;
    private double totalTagihan;

    public Pelanggan(String id, String nama, String golongan, int pemakaian) {
        this.id = id;
        this.nama = nama;
        this.golongan = golongan;
        this.pemakaian = pemakaian;
        this.totalTagihan = hitungTagihan(golongan, pemakaian);
    }

    public static double hitungTagihan(String gol, int kwh) {
        double tarif = gol.equals("R1") ? 1352 : (gol.equals("R2") ? 1444 : 1699);
        return tarif * kwh;
    }

    // Getter & Setter
    public String getId() { return id; }
    public String getNama() { return nama; }
    public String getGolongan() { return golongan; }
    public int getPemakaian() { return pemakaian; }
    public double getTotalTagihan() { return totalTagihan; }

    public String toCSV() {
        return id + "," + nama + "," + golongan + "," + pemakaian + "," + totalTagihan;
    }
}