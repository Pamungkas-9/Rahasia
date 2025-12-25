package org.example;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

public class AppListrikGUI extends JFrame {
    private JPanel mainPanel;
    private CardLayout cardLayout;
    private ArrayList<Pelanggan> daftarPelanggan;
    private DefaultTableModel tableModel;
    private JTable table;

    public AppListrikGUI() {
        setTitle("Sistem Tagihan Listrik Digital");
        setSize(800, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        daftarPelanggan = DataStorage.muatData();
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        // Menambahkan Halaman
        mainPanel.add(buatPanelDashboard(), "Dashboard");
        mainPanel.add(buatPanelInput(), "Input");
        mainPanel.add(buatPanelList(), "List");
        mainPanel.add(buatPanelLaporan(), "Laporan");

        add(mainPanel);
        cardLayout.show(mainPanel, "Dashboard");
    }

    // --- HALAMAN 1: DASHBOARD ---
    private JPanel buatPanelDashboard() {
        JPanel panel = new JPanel(new GridLayout(2, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 50));
        panel.setBackground(new Color(240, 248, 255));

        JButton btnInput = new JButton("Input Data");
        JButton btnList = new JButton("Lihat Data");
        JButton btnLaporan = new JButton("Laporan");
        JButton btnExit = new JButton("Keluar");

        btnInput.addActionListener(e -> cardLayout.show(mainPanel, "Input"));
        btnList.addActionListener(e -> {
            refreshTable();
            cardLayout.show(mainPanel, "List");
        });
        btnLaporan.addActionListener(e -> cardLayout.show(mainPanel, "Laporan"));
        btnExit.addActionListener(e -> System.exit(0));

        panel.add(btnInput); panel.add(btnList);
        panel.add(btnLaporan); panel.add(btnExit);
        return panel;
    }

    // --- HALAMAN 2: INPUT (CRUD - CREATE) ---
    private JPanel buatPanelInput() {
        JPanel panel = new JPanel(new GridLayout(6, 2, 10, 10));
        panel.setBorder(BorderFactory.createTitledBorder("Form Tambah Pelanggan"));

        JTextField txtID = new JTextField();
        JTextField txtNama = new JTextField();
        String[] gol = {"R1", "R2", "R3"};
        JComboBox<String> cbGol = new JComboBox<>(gol);
        JTextField txtKwh = new JTextField();

        JButton btnSimpan = new JButton("Simpan");
        JButton btnBack = new JButton("Kembali");

        btnSimpan.addActionListener(e -> {
            try {
                // EXCEPTION HANDLING
                if(txtID.getText().isEmpty() || txtNama.getText().isEmpty()) throw new Exception("Field tidak boleh kosong!");
                int kwh = Integer.parseInt(txtKwh.getText());

                PelManager.tambah(daftarPelanggan, new Pelanggan(txtID.getText(), txtNama.getText(), (String)cbGol.getSelectedItem(), kwh));
                JOptionPane.showMessageDialog(this, "Data Berhasil Disimpan!");

                // Clear Field
                txtID.setText(""); txtNama.setText(""); txtKwh.setText("");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "kWh harus angka!", "Error", JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        });

        btnBack.addActionListener(e -> cardLayout.show(mainPanel, "Dashboard"));

        panel.add(new JLabel("ID Pelanggan:")); panel.add(txtID);
        panel.add(new JLabel("Nama:")); panel.add(txtNama);
        panel.add(new JLabel("Golongan:")); panel.add(cbGol);
        panel.add(new JLabel("Pemakaian (kWh):")); panel.add(txtKwh);
        panel.add(btnSimpan); panel.add(btnBack);

        return panel;
    }

    // --- HALAMAN 3: LIST DATA (CRUD - READ/DELETE/SEARCH) ---
    private JPanel buatPanelList() {
        JPanel panel = new JPanel(new BorderLayout());
        String[] kolom = {"ID", "Nama", "Gol", "kWh", "Tagihan"};
        tableModel = new DefaultTableModel(kolom, 0);
        table = new JTable(tableModel);
        table.setAutoCreateRowSorter(true); // Fitur Sorting Otomatis

        JButton btnHapus = new JButton("Hapus Terpilih");
        btnHapus.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) {
                daftarPelanggan.remove(row);
                DataStorage.simpanData(daftarPelanggan);
                refreshTable();
            }
        });

        JButton btnBack = new JButton("Ke Dashboard");
        btnBack.addActionListener(e -> cardLayout.show(mainPanel, "Dashboard"));

        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        JPanel pnlBot = new JPanel();
        pnlBot.add(btnHapus); pnlBot.add(btnBack);
        panel.add(pnlBot, BorderLayout.SOUTH);

        return panel;
    }

    // --- HALAMAN 4: LAPORAN/HISTORY ---
    private JPanel buatPanelLaporan() {
        JPanel panel = new JPanel(new BorderLayout());
        JTextArea areaLaporan = new JTextArea();
        areaLaporan.setEditable(false);

        JButton btnGenerate = new JButton("Refresh Laporan");
        btnGenerate.addActionListener(e -> {
            double totalUang = 0;
            for(Pelanggan p : daftarPelanggan) totalUang += p.getTotalTagihan();
            areaLaporan.setText("=== RINGKASAN DATA ===\n" +
                    "Total Transaksi: " + daftarPelanggan.size() + "\n" +
                    "Total Pendapatan: Rp " + totalUang);
        });

        JButton btnBack = new JButton("Kembali");
        btnBack.addActionListener(e -> cardLayout.show(mainPanel, "Dashboard"));

        panel.add(new JScrollPane(areaLaporan), BorderLayout.CENTER);
        JPanel pnlBot = new JPanel();
        pnlBot.add(btnGenerate); pnlBot.add(btnBack);
        panel.add(pnlBot, BorderLayout.SOUTH);

        return panel;
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        for (Pelanggan p : daftarPelanggan) {
            tableModel.addRow(new Object[]{p.getId(), p.getNama(), p.getGolongan(), p.getPemakaian(), p.getTotalTagihan()});
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AppListrikGUI().setVisible(true));
    }
}

// Helper Class CRUD
class PelManager {
    public static void tambah(ArrayList<Pelanggan> list, Pelanggan p) {
        list.add(p);
        DataStorage.simpanData(list);
    }
}
