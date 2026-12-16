package uas.siagakarhutla;

import java.awt.*;
import java.io.*;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class MainApp extends JFrame {
    static LinkedListTitikApi daftarTitik = new LinkedListTitikApi();
    static CircularListRegu daftarRegu = new CircularListRegu();
    static QueueVerifikasi antrean = new QueueVerifikasi(50);
    static StackUndo stackUndo = new StackUndo(30);
    static BSTTitikApi bstTitik = new BSTTitikApi();
    static GrafWilayah graf;
    static PetaLahanRekursif peta;

    DefaultTableModel modelTabel;
    JTable tabel;
    JTextArea areaLog, areaInfo;
    PanelVisualPeta panelPeta;

    public MainApp() {
        setTitle("SiagaKarhutla - Penanganan Titik Api");
        setSize(1200, 720);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        // Panel kiri: tabel + tombol
        modelTabel = new DefaultTableModel(new String[]{"ID", "Lokasi", "Waktu", "Conf", "Status", "Luas (Ha)"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tabel = new JTable(modelTabel);
        tabel.setRowHeight(22);

        JPanel tombol = new JPanel(new GridLayout(2, 4, 5, 5));
        tombol.add(tombol("Tambah", this::aksiTambah));
        tombol.add(tombol("Hapus", this::aksiHapus));
        tombol.add(tombol("Masuk Antrean", this::aksiAntre));
        tombol.add(tombol("Verifikasi & Tugas", this::aksiVerifikasi));
        tombol.add(tombol("Hitung Luas", this::aksiHitungLuas));
        tombol.add(tombol("Menu BST", this::aksiBST));
        tombol.add(tombol("Undo Status", this::aksiUndo));
        tombol.add(tombol("Jalankan Demo", this::aksiDemo));

        JPanel kiri = new JPanel(new BorderLayout(5, 5));
        kiri.setBorder(BorderFactory.createTitledBorder("Daftar Titik Api"));
        kiri.add(new JScrollPane(tabel), BorderLayout.CENTER);
        kiri.add(tombol, BorderLayout.SOUTH);

        // Panel kanan: visual peta + info regu & antrean
        panelPeta = new PanelVisualPeta(graf, peta);
        areaInfo = new JTextArea(6, 40);
        areaInfo.setEditable(false);

        JPanel kanan = new JPanel(new BorderLayout(5, 5));
        kanan.add(panelPeta, BorderLayout.CENTER);
        kanan.add(new JScrollPane(areaInfo), BorderLayout.SOUTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, kiri, kanan);
        split.setDividerLocation(620);
        add(split, BorderLayout.CENTER);

        // Panel bawah: log + simpan CSV
        areaLog = new JTextArea(5, 80);
        areaLog.setEditable(false);
        JPanel bawah = new JPanel(new BorderLayout(5, 5));
        bawah.setBorder(BorderFactory.createTitledBorder("Log Aktivitas"));
        bawah.add(new JScrollPane(areaLog), BorderLayout.CENTER);
        bawah.add(tombol("Simpan CSV", () -> simpanCSV("laporan_karhutla_output.csv")), BorderLayout.EAST);
        add(bawah, BorderLayout.SOUTH);

        refresh(false);
        log("Data dimuat: " + daftarTitik.jumlah + " titik api.");
        log(graf.bfsText(0));
    }

    JButton tombol(String teks, Runnable aksi) {
        JButton b = new JButton(teks);
        b.addActionListener(e -> aksi.run());
        return b;
    }

    void log(String teks) {
        areaLog.append(teks + "\n");
    }

    void refresh(boolean urutBST) {
        modelTabel.setRowCount(0);
        ArrayList<TitikApi> data = urutBST ? bstTitik.getInorderList() : daftarTitik.ambilSemua();
        for (TitikApi t : data) {
            modelTabel.addRow(new Object[]{t.id, t.lokasi, t.waktu, t.kepercayaan + "%",
                    t.status, String.format("%.2f", t.luasTerbakar)});
        }

        String info = "Rotasi Regu:\n" + daftarRegu.infoRegu() + "\nAntrean Verifikasi:\n";
        ArrayList<TitikApi> listAntre = antrean.ambilDaftar();
        if (listAntre.isEmpty()) info += "(kosong)";
        else {
            for (int i = 0; i < listAntre.size(); i++) {
                info += (i + 1) + ". " + listAntre.get(i).id + " - " + listAntre.get(i).lokasi + "\n";
            }
        }
        areaInfo.setText(info);
        panelPeta.repaint();
    }

    String pilihId(String pesan) {
        int row = tabel.getSelectedRow();
        if (row != -1) return modelTabel.getValueAt(row, 0).toString();
        String s = JOptionPane.showInputDialog(this, pesan);
        return s == null ? "" : s.trim();
    }

    void aksiTambah() {
        JTextField fId = new JTextField("HS-021"), fLok = new JTextField("Gambut Banjarbaru");
        JTextField fConf = new JTextField("88"), fR = new JTextField("2"), fC = new JTextField("5");
        JComboBox<String> cbZona = new JComboBox<>(new String[]{"4 - Cempaka", "5 - Landasan Ulin", "7 - Sungai Tiung"});

        Object[] form = {"ID:", fId, "Lokasi:", fLok, "Kepercayaan (0-100):", fConf,
                "Zona:", cbZona, "Baris Grid (0-7):", fR, "Kolom Grid (0-7):", fC};
        if (JOptionPane.showConfirmDialog(this, form, "Tambah Laporan", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;

        try {
            String id = fId.getText().trim(), lok = fLok.getText().trim();
            int conf = Integer.parseInt(fConf.getText().trim());
            int r = Integer.parseInt(fR.getText().trim()), c = Integer.parseInt(fC.getText().trim());
            int simpul = Character.getNumericValue(cbZona.getSelectedItem().toString().charAt(0));

            if (id.isEmpty() || lok.isEmpty() || daftarTitik.cari(id) != null
                    || conf < 0 || conf > 100 || r < 0 || r > 7 || c < 0 || c > 7) {
                JOptionPane.showMessageDialog(this, "Input tidak valid atau ID sudah dipakai.");
                return;
            }
            TitikApi baru = new TitikApi(id, lok, -3.46, 114.83, "2026-10-12 16:00", conf, "Dilaporkan", simpul, r, c);
            daftarTitik.insertBelakang(baru);
            bstTitik.insert(baru);
            refresh(false);
            log("Tambah: " + baru);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Angka tidak valid.");
        }
    }

    void aksiHapus() {
        String id = pilihId("ID yang mau dihapus:");
        if (id.isEmpty()) return;
        if (daftarTitik.hapus(id)) {
            bstTitik.delete(id);
            refresh(false);
            log("Hapus: " + id);
        } else {
            JOptionPane.showMessageDialog(this, "ID tidak ketemu.");
        }
    }

    void aksiAntre() {
        String id = pilihId("ID untuk masuk antrean:");
        if (id.isEmpty()) return;
        TitikApi t = daftarTitik.cari(id);
        if (t == null) { JOptionPane.showMessageDialog(this, "ID tidak ketemu."); return; }
        if (antrean.enqueue(t)) { refresh(false); log("Masuk antrean: " + t.id); }
        else JOptionPane.showMessageDialog(this, "Antrean penuh.");
    }

    void aksiVerifikasi() {
        TitikApi t = antrean.dequeue();
        if (t == null) { JOptionPane.showMessageDialog(this, "Antrean masih kosong."); return; }
        String regu = daftarRegu.putarBerikutnya();
        if (regu == null) { JOptionPane.showMessageDialog(this, "Belum ada regu."); return; }

        stackUndo.push(new StackUndo.Aksi(t, t.status, "Terverifikasi"));
        t.status = "Terverifikasi";

        ArrayList<Integer> ruteRegu = graf.jalurTerpendek(1, t.indeksSimpul);
        int air = graf.sumberAirTerdekat(t.indeksSimpul);
        ArrayList<Integer> ruteAir = air != -1 ? graf.jalurTerpendek(t.indeksSimpul, air) : new ArrayList<>();

        panelPeta.setRute(ruteRegu, ruteAir, t.indeksSimpul);
        refresh(false);
        log("Verifikasi " + t.id + " -> " + regu);
        log(graf.infoRuteDanAir(1, t.indeksSimpul));
    }

    void aksiHitungLuas() {
        String id = pilihId("ID untuk hitung luas terbakar:");
        if (id.isEmpty()) return;
        TitikApi t = bstTitik.search(id);
        if (t == null) { JOptionPane.showMessageDialog(this, "ID tidak ketemu."); return; }

        t.luasTerbakar = peta.hitungLuasHektar(t.barisGrid, t.kolomGrid);
        int total = peta.hitungTotalSelApi(0, 0);
        refresh(false);
        log(t.id + " -> luas " + String.format("%.2f", t.luasTerbakar) + " ha (total sel api: " + total + ")");
    }

    void aksiBST() {
        String[] opsi = {"Cari ID", "Urutkan (Inorder)", "Min & Max"};
        int p = JOptionPane.showOptionDialog(this, "Operasi BST:", "BST", 0, JOptionPane.PLAIN_MESSAGE, null, opsi, opsi[0]);
        if (p == 0) {
            String id = JOptionPane.showInputDialog(this, "Masukkan ID:");
            if (id == null || id.trim().isEmpty()) return;
            TitikApi t = bstTitik.search(id.trim());
            JOptionPane.showMessageDialog(this, t != null ? t.toString() : "Tidak ditemukan.");
        } else if (p == 1) {
            refresh(true);
            log("Tabel diurutkan dengan inorder BST.");
        } else if (p == 2) {
            JOptionPane.showMessageDialog(this, "Min: " + bstTitik.min() + "\nMax: " + bstTitik.max());
        }
    }

    void aksiUndo() {
        StackUndo.Aksi aksi = stackUndo.pop();
        if (aksi == null) { JOptionPane.showMessageDialog(this, "Riwayat undo kosong."); return; }
        aksi.titik.status = aksi.lama;
        refresh(false);
        log("Undo " + aksi.titik.id + ": " + aksi.baru + " -> " + aksi.lama);
    }

    void aksiDemo() {
        log("--- Demo Mulai ---");
        for (String id : new String[]{"HS-001", "HS-002", "HS-003", "HS-004", "HS-005"}) {
            TitikApi t = daftarTitik.cari(id);
            if (t != null) antrean.enqueue(t);
        }
        for (int i = 0; i < 3; i++) aksiVerifikasi();
        TitikApi t = bstTitik.search("HS-001");
        if (t != null) {
            t.luasTerbakar = peta.hitungLuasHektar(t.barisGrid, t.kolomGrid);
            log("Luas HS-001: " + String.format("%.2f", t.luasTerbakar) + " ha");
        }
        aksiUndo();
        refresh(false);
    }

    static void simpanCSV(String file) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(file))) {
            pw.println("ID,Lokasi,Kepercayaan,Status,Luas_Ha");
            for (TitikApi t : daftarTitik.ambilSemua()) {
                pw.printf("%s,%s,%d,%s,%.2f%n", t.id, t.lokasi, t.kepercayaan, t.status, t.luasTerbakar);
            }
            JOptionPane.showMessageDialog(null, "Tersimpan ke " + file);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Gagal simpan: " + e.getMessage());
        }
    }

    static void muatCSV(String file) {
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            br.readLine();
            String baris;
            while ((baris = br.readLine()) != null) {
                if (baris.trim().isEmpty()) continue;
                String[] k = baris.split(",");
                TitikApi t = new TitikApi(k[0].trim(), k[1].trim(),
                        Double.parseDouble(k[2]), Double.parseDouble(k[3]), k[4].trim(),
                        Integer.parseInt(k[5].trim()), k[6].trim(),
                        Integer.parseInt(k[7].trim()), Integer.parseInt(k[8].trim()), Integer.parseInt(k[9].trim()));
                daftarTitik.insertBelakang(t);
                bstTitik.insert(t);
            }
        } catch (IOException e) {
            System.out.println("Gagal baca CSV: " + e.getMessage());
        }
    }

    static void initData() {
        String[] simpul = {"Posko BPBD", "Pos Manggala", "Embung G.Manggis", "Kanal L.Anggang",
                "Gambut Cempaka", "Semak L.Ulin", "Embung S.Noor", "Hutan Sg.Tiung"};
        boolean[] air = {false, false, true, true, false, false, true, false};
        int[] x = {60, 175, 175, 295, 315, 295, 425, 465};
        int[] y = {115, 60, 175, 60, 130, 205, 185, 95};
        graf = new GrafWilayah(simpul, air, x, y);

        int[][] jalur = {{0,1,8}, {0,2,10}, {0,5,14}, {1,2,6}, {1,3,12}, {2,4,9},
                         {2,5,7}, {3,4,5}, {3,6,11}, {4,7,10}, {5,6,6}, {6,7,13}};
        for (int[] j : jalur) graf.tambahJalur(j[0], j[1], j[2]);

        daftarRegu.insert("Regu Alpha (Manggala Agni)");
        daftarRegu.insert("Regu Bravo (BPBD)");
        daftarRegu.insert("Regu Charlie (MPA Desa)");

        int[][] grid = {
            {0,0,1,1,0,0,0,0}, {0,1,1,1,0,0,1,0}, {0,0,1,0,0,1,1,1}, {0,0,0,0,0,0,1,0},
            {1,1,0,0,0,0,0,0}, {1,1,1,0,0,1,1,0}, {0,1,0,0,1,1,1,0}, {0,0,0,0,0,1,0,0}
        };
        peta = new PetaLahanRekursif(grid, 1.5);
    }

    public static void main(String[] args) {
        initData();
        muatCSV("hotspot_kalsel.csv");
        SwingUtilities.invokeLater(() -> new MainApp().setVisible(true));
    }
}
