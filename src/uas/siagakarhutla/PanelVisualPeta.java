package uas.siagakarhutla;

import java.awt.*;
import java.util.ArrayList;
import javax.swing.JPanel;

public class PanelVisualPeta extends JPanel {
    private GrafWilayah graf;
    private PetaLahanRekursif peta;
    private ArrayList<Integer> jalurRegu = new ArrayList<>();
    private ArrayList<Integer> jalurAir = new ArrayList<>();
    private int targetApi = -1;

    public PanelVisualPeta(GrafWilayah graf, PetaLahanRekursif peta) {
        this.graf = graf;
        this.peta = peta;
        setPreferredSize(new Dimension(540, 420));
        setBackground(Color.WHITE);
    }

    public void setRute(ArrayList<Integer> ruteRegu, ArrayList<Integer> ruteAir, int targetApi) {
        this.jalurRegu = ruteRegu;
        this.jalurAir = ruteAir;
        this.targetApi = targetApi;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        // 1. Gambar graf wilayah
        g2.setColor(Color.BLACK);
        g2.drawString("Peta Jaringan Wilayah (Merah: Rute Regu, Biru: Sumber Air)", 15, 20);

        for (int i = 0; i < graf.nama.length; i++) {
            for (GrafWilayah.Sisi s : graf.adj.get(i)) {
                if (i >= s.tujuan) continue;
                int x1 = graf.posX[i], y1 = graf.posY[i];
                int x2 = graf.posX[s.tujuan], y2 = graf.posY[s.tujuan];

                if (diJalur(jalurRegu, i, s.tujuan)) {
                    g2.setColor(Color.RED);
                    g2.setStroke(new BasicStroke(3));
                } else if (diJalur(jalurAir, i, s.tujuan)) {
                    g2.setColor(Color.BLUE);
                    g2.setStroke(new BasicStroke(3));
                } else {
                    g2.setColor(Color.LIGHT_GRAY);
                    g2.setStroke(new BasicStroke(1.5f));
                }
                g2.drawLine(x1, y1, x2, y2);
                g2.setColor(Color.DARK_GRAY);
                g2.drawString(s.menit + "m", (x1 + x2) / 2, (y1 + y2) / 2 - 2);
            }
        }

        for (int i = 0; i < graf.nama.length; i++) {
            int x = graf.posX[i], y = graf.posY[i];
            if (i == targetApi)      g2.setColor(Color.RED);
            else if (graf.sumberAir[i]) g2.setColor(Color.CYAN.darker());
            else if (i <= 1)         g2.setColor(Color.GREEN.darker());
            else                     g2.setColor(Color.ORANGE);

            g2.fillOval(x - 12, y - 12, 24, 24);
            g2.setColor(Color.WHITE);
            g2.drawString(String.valueOf(i), x - 3, y + 4);
            g2.setColor(Color.BLACK);
            g2.drawString(graf.nama[i], x - 32, y + 24);
        }

        // 2. Gambar grid lahan 8x8
        int sx = 20, sy = 260, ukuran = 22;
        g2.setColor(Color.BLACK);
        g2.drawString("Grid Lahan Gambut 8x8 (Hijau: Aman, Merah: Api, Oranye: Terhitung)", sx, sy - 8);

        for (int r = 0; r < peta.grid.length; r++) {
            for (int c = 0; c < peta.grid[r].length; c++) {
                if (peta.grid[r][c] == 0)      g2.setColor(new Color(180, 235, 180));
                else if (peta.grid[r][c] == 1) g2.setColor(Color.RED);
                else                           g2.setColor(Color.ORANGE);

                g2.fillRect(sx + c * ukuran, sy + r * ukuran, ukuran - 2, ukuran - 2);
                g2.setColor(Color.GRAY);
                g2.drawRect(sx + c * ukuran, sy + r * ukuran, ukuran - 2, ukuran - 2);
            }
        }
    }

    private boolean diJalur(ArrayList<Integer> jalur, int a, int b) {
        for (int i = 0; i < jalur.size() - 1; i++) {
            int u = jalur.get(i), v = jalur.get(i + 1);
            if ((u == a && v == b) || (u == b && v == a)) return true;
        }
        return false;
    }
}
