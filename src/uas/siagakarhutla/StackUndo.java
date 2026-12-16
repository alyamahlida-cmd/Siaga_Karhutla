package uas.siagakarhutla;

public class StackUndo {
    public static class Aksi {
        TitikApi titik;
        String lama, baru;

        public Aksi(TitikApi titik, String lama, String baru) {
            this.titik = titik;
            this.lama = lama;
            this.baru = baru;
        }
    }

    private Aksi[] data;
    private int top = -1;

    public StackUndo(int kapasitas) {
        data = new Aksi[kapasitas];
    }

    public boolean isEmpty() { return top == -1; }
    public boolean isFull()  { return top == data.length - 1; }

    public void push(Aksi aksi) {
        if (isFull()) { // kalau penuh, buang yang paling lama
            for (int i = 0; i < top; i++) data[i] = data[i + 1];
            data[top] = aksi;
            return;
        }
        data[++top] = aksi;
    }

    public Aksi pop() {
        if (isEmpty()) return null;
        Aksi keluar = data[top];
        data[top--] = null;
        return keluar;
    }

    public Aksi peek() {
        return isEmpty() ? null : data[top];
    }

    public void clear() {
        for (int i = 0; i <= top; i++) data[i] = null;
        top = -1;
    }
}
