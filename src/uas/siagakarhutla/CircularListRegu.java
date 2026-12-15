package uas.siagakarhutla;

public class CircularListRegu {
    private static class Node {
        String nama;
        int tugas;
        Node next;
        Node(String nama) { this.nama = nama; }
    }

    private Node head, tail, giliran;

    public void insert(String nama) {
        Node baru = new Node(nama);
        if (head == null) {
            head = tail = giliran = baru;
            baru.next = head;
        } else {
            tail.next = baru;
            baru.next = head;
            tail = baru;
        }
    }

    public boolean hapus(String nama) {
        if (head == null) return false;
        Node curr = head, prev = tail;
        do {
            if (curr.nama.equalsIgnoreCase(nama)) {
                if (head == tail) {
                    head = tail = giliran = null;
                } else {
                    prev.next = curr.next;
                    if (curr == head) head = curr.next;
                    if (curr == tail) tail = prev;
                    if (curr == giliran) giliran = curr.next;
                }
                return true;
            }
            prev = curr;
            curr = curr.next;
        } while (curr != head);
        return false;
    }

    public String putarBerikutnya() {
        if (giliran == null) return null;
        String nama = giliran.nama;
        giliran.tugas++;
        giliran = giliran.next;
        return nama;
    }

    public String infoRegu() {
        if (head == null) return "Belum ada regu.";
        String teks = "";
        Node curr = head;
        do {
            teks += "- " + curr.nama + " (" + curr.tugas + " tugas)";
            if (curr == giliran) teks += "  <-- giliran";
            teks += "\n";
            curr = curr.next;
        } while (curr != head);
        return teks;
    }
}
