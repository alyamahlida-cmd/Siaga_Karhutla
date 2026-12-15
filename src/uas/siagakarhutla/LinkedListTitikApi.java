package uas.siagakarhutla;

import java.util.ArrayList;

public class LinkedListTitikApi {
    private static class Node {
        TitikApi data;
        Node next;
        Node(TitikApi data) { this.data = data; }
    }

    private Node head, tail;
    int jumlah;

    public void insertDepan(TitikApi data) {
        Node baru = new Node(data);
        if (head == null) head = tail = baru;
        else { baru.next = head; head = baru; }
        jumlah++;
    }

    public void insertBelakang(TitikApi data) {
        Node baru = new Node(data);
        if (head == null) head = tail = baru;
        else { tail.next = baru; tail = baru; }
        jumlah++;
    }

    public TitikApi cari(String id) {
        for (Node curr = head; curr != null; curr = curr.next) {
            if (curr.data.id.equalsIgnoreCase(id)) return curr.data;
        }
        return null;
    }

    public boolean hapus(String id) {
        if (head == null) return false;
        if (head.data.id.equalsIgnoreCase(id)) {
            head = head.next;
            if (head == null) tail = null;
            jumlah--;
            return true;
        }
        Node prev = head, curr = head.next;
        while (curr != null) {
            if (curr.data.id.equalsIgnoreCase(id)) {
                prev.next = curr.next;
                if (curr == tail) tail = prev;
                jumlah--;
                return true;
            }
            prev = curr;
            curr = curr.next;
        }
        return false;
    }

    public void tampil() {
        if (head == null) { System.out.println("Data kosong."); return; }
        int no = 1;
        for (Node curr = head; curr != null; curr = curr.next) {
            System.out.println(no++ + ". " + curr.data);
        }
    }

    public ArrayList<TitikApi> ambilSemua() {
        ArrayList<TitikApi> list = new ArrayList<>();
        for (Node curr = head; curr != null; curr = curr.next) list.add(curr.data);
        return list;
    }
}
