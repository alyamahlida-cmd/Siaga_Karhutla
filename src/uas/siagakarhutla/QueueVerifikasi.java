package uas.siagakarhutla;

import java.util.ArrayList;

public class QueueVerifikasi {
    private TitikApi[] antrean;
    private int front = 0, rear = -1, count = 0;

    public QueueVerifikasi(int kapasitas) {
        antrean = new TitikApi[kapasitas];
    }

    public boolean isEmpty() { return count == 0; }
    public boolean isFull()  { return count == antrean.length; }

    public boolean enqueue(TitikApi t) {
        if (isFull()) return false;
        rear = (rear + 1) % antrean.length;
        antrean[rear] = t;
        count++;
        return true;
    }

    public TitikApi dequeue() {
        if (isEmpty()) return null;
        TitikApi keluar = antrean[front];
        antrean[front] = null;
        front = (front + 1) % antrean.length;
        count--;
        return keluar;
    }

    public void clear() {
        for (int i = 0; i < antrean.length; i++) antrean[i] = null;
        front = 0; rear = -1; count = 0;
    }

    public void print() {
        if (isEmpty()) { System.out.println("Antrean kosong."); return; }
        for (int i = 0; i < count; i++) {
            System.out.println((i + 1) + ". " + antrean[(front + i) % antrean.length]);
        }
    }

    public ArrayList<TitikApi> ambilDaftar() {
        ArrayList<TitikApi> list = new ArrayList<>();
        for (int i = 0; i < count; i++) list.add(antrean[(front + i) % antrean.length]);
        return list;
    }
}
