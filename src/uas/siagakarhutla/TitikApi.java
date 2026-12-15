package uas.siagakarhutla;

public class TitikApi {
    String id, lokasi, waktu, status;
    double lat, lon, luasTerbakar;
    int kepercayaan, indeksSimpul, barisGrid, kolomGrid;

    public TitikApi(String id, String lokasi, double lat, double lon, String waktu,
                    int kepercayaan, String status, int simpul, int baris, int kolom) {
        this.id = id;
        this.lokasi = lokasi;
        this.lat = lat;
        this.lon = lon;
        this.waktu = waktu;
        this.kepercayaan = kepercayaan;
        this.status = status;
        this.indeksSimpul = simpul;
        this.barisGrid = baris;
        this.kolomGrid = kolom;
    }

    @Override
    public String toString() {
        return id + " - " + lokasi + " (" + kepercayaan + "%, " + status + ", "
                + String.format("%.2f", luasTerbakar) + " ha)";
    }
}
