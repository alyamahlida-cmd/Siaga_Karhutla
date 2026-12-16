package uas.siagakarhutla;

import java.util.*;

public class GrafWilayah {
    public static class Sisi {
        int tujuan, menit;
        Sisi(int tujuan, int menit) {
            this.tujuan = tujuan;
            this.menit = menit;
        }
    }

    String[] nama;
    boolean[] sumberAir;
    int[] posX, posY;
    ArrayList<ArrayList<Sisi>> adj = new ArrayList<>();

    public GrafWilayah(String[] nama, boolean[] sumberAir, int[] posX, int[] posY) {
        this.nama = nama;
        this.sumberAir = sumberAir;
        this.posX = posX;
        this.posY = posY;
        for (int i = 0; i < nama.length; i++) adj.add(new ArrayList<>());
    }

    public void tambahJalur(int a, int b, int menit) {
        adj.get(a).add(new Sisi(b, menit));
        adj.get(b).add(new Sisi(a, menit));
    }

    public String bfsText(int mulai) {
        boolean[] visited = new boolean[nama.length];
        int[] q = new int[nama.length];
        int front = 0, rear = 0;

        visited[mulai] = true;
        q[rear++] = mulai;

        String hasil = "BFS dari " + nama[mulai] + ": ";
        while (front < rear) {
            int u = q[front++];
            hasil += nama[u] + (front < rear ? " -> " : "");
            for (Sisi s : adj.get(u)) {
                if (!visited[s.tujuan]) {
                    visited[s.tujuan] = true;
                    q[rear++] = s.tujuan;
                }
            }
        }
        return hasil;
    }

    private void dijkstra(int start, int[] dist, int[] prev) {
        Arrays.fill(dist, Integer.MAX_VALUE);
        Arrays.fill(prev, -1);
        dist[start] = 0;

        // simpan pasangan {simpul, jarak} di PriorityQueue
        PriorityQueue<int[]> pq = new PriorityQueue<>(Comparator.comparingInt(a -> a[1]));
        pq.add(new int[]{start, 0});

        while (!pq.isEmpty()) {
            int[] curr = pq.poll();
            int u = curr[0], d = curr[1];
            if (d > dist[u]) continue;

            for (Sisi s : adj.get(u)) {
                int baru = dist[u] + s.menit;
                if (baru < dist[s.tujuan]) {
                    dist[s.tujuan] = baru;
                    prev[s.tujuan] = u;
                    pq.add(new int[]{s.tujuan, baru});
                }
            }
        }
    }

    public ArrayList<Integer> jalurTerpendek(int start, int target) {
        int[] dist = new int[nama.length], prev = new int[nama.length];
        dijkstra(start, dist, prev);

        ArrayList<Integer> jalur = new ArrayList<>();
        if (dist[target] == Integer.MAX_VALUE) return jalur;

        for (int curr = target; curr != -1; curr = prev[curr]) {
            jalur.add(0, curr);
            if (curr == start) break;
        }
        return jalur;
    }

    public int sumberAirTerdekat(int lokasiApi) {
        int[] dist = new int[nama.length], prev = new int[nama.length];
        dijkstra(lokasiApi, dist, prev);
        return cariAir(dist);
    }

    public String infoRuteDanAir(int posRegu, int lokasiApi) {
        int[] dist = new int[nama.length], prev = new int[nama.length];
        dijkstra(posRegu, dist, prev);
        if (dist[lokasiApi] == Integer.MAX_VALUE) return "Rute tidak terhubung.";

        String teks = "Rute Regu : " + teksJalur(prev, posRegu, lokasiApi)
                + " (" + dist[lokasiApi] + " menit)\n";

        dijkstra(lokasiApi, dist, prev);
        int air = cariAir(dist);
        if (air != -1) {
            teks += "Sumber Air: " + nama[air] + " (" + dist[air]
                    + " menit via " + teksJalur(prev, lokasiApi, air) + ")";
        } else {
            teks += "Sumber Air: tidak terhubung.";
        }
        return teks;
    }

    private int cariAir(int[] dist) {
        int idx = -1, min = Integer.MAX_VALUE;
        for (int i = 0; i < nama.length; i++) {
            if (sumberAir[i] && dist[i] < min) { min = dist[i]; idx = i; }
        }
        return idx;
    }

    private String teksJalur(int[] prev, int start, int target) {
        String s = nama[target];
        for (int curr = target; curr != start && prev[curr] != -1; curr = prev[curr]) {
            s = nama[prev[curr]] + " -> " + s;
        }
        return s;
    }
}
