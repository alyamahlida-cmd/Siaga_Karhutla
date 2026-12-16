package uas.siagakarhutla;

public class PetaLahanRekursif {
    int[][] grid; // 0 = aman, 1 = api, 2 = sudah dihitung
    double hektarPerSel;

    public PetaLahanRekursif(int[][] grid, double hektarPerSel) {
        this.grid = grid;
        this.hektarPerSel = hektarPerSel;
    }

    // flood fill 4 arah untuk hitung jumlah sel terbakar yang nyambung
    public int floodFillTerbakar(int r, int c, boolean[][] visited) {
        if (r < 0 || r >= grid.length || c < 0 || c >= grid[0].length) return 0;
        if (grid[r][c] == 0 || visited[r][c]) return 0;

        visited[r][c] = true;
        grid[r][c] = 2;

        return 1 + floodFillTerbakar(r - 1, c, visited)
                 + floodFillTerbakar(r + 1, c, visited)
                 + floodFillTerbakar(r, c - 1, visited)
                 + floodFillTerbakar(r, c + 1, visited);
    }

    // hitung total semua sel api di seluruh peta secara rekursif
    public int hitungTotalSelApi(int r, int c) {
        if (r >= grid.length) return 0;
        if (c >= grid[0].length) return hitungTotalSelApi(r + 1, 0);
        int ada = grid[r][c] >= 1 ? 1 : 0;
        return ada + hitungTotalSelApi(r, c + 1);
    }

    public double hitungLuasHektar(int r, int c) {
        boolean[][] visited = new boolean[grid.length][grid[0].length];
        return floodFillTerbakar(r, c, visited) * hektarPerSel;
    }
}
