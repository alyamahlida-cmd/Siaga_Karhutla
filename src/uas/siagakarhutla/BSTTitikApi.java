package uas.siagakarhutla;

import java.util.ArrayList;

public class BSTTitikApi {
    private static class Node {
        TitikApi data;
        Node left, right;
        Node(TitikApi data) { this.data = data; }
    }

    private Node root;

    public void insert(TitikApi data) {
        root = insertRec(root, data);
    }

    private Node insertRec(Node curr, TitikApi data) {
        if (curr == null) return new Node(data);
        int cmp = data.id.compareToIgnoreCase(curr.data.id);
        if (cmp < 0) curr.left = insertRec(curr.left, data);
        else if (cmp > 0) curr.right = insertRec(curr.right, data);
        else curr.data = data;
        return curr;
    }

    public TitikApi search(String id) {
        Node curr = root;
        while (curr != null) {
            int cmp = id.compareToIgnoreCase(curr.data.id);
            if (cmp == 0) return curr.data;
            curr = cmp < 0 ? curr.left : curr.right;
        }
        return null;
    }

    public void delete(String id) {
        root = deleteRec(root, id);
    }

    private Node deleteRec(Node curr, String id) {
        if (curr == null) return null;
        int cmp = id.compareToIgnoreCase(curr.data.id);
        if (cmp < 0) curr.left = deleteRec(curr.left, id);
        else if (cmp > 0) curr.right = deleteRec(curr.right, id);
        else {
            if (curr.left == null) return curr.right;
            if (curr.right == null) return curr.left;
            // kasus 2 anak: ambil nilai terkecil di cabang kanan
            Node pengganti = minNode(curr.right);
            curr.data = pengganti.data;
            curr.right = deleteRec(curr.right, pengganti.data.id);
        }
        return curr;
    }

    private Node minNode(Node n) {
        while (n.left != null) n = n.left;
        return n;
    }

    public TitikApi min() {
        return root == null ? null : minNode(root).data;
    }

    public TitikApi max() {
        if (root == null) return null;
        Node curr = root;
        while (curr.right != null) curr = curr.right;
        return curr.data;
    }

    public ArrayList<TitikApi> getInorderList() {
        ArrayList<TitikApi> list = new ArrayList<>();
        kumpulInorder(root, list);
        return list;
    }

    private void kumpulInorder(Node n, ArrayList<TitikApi> list) {
        if (n == null) return;
        kumpulInorder(n.left, list);
        list.add(n.data);
        kumpulInorder(n.right, list);
    }

    public void inorder()   { traversal(root, 1); }
    public void preorder()  { traversal(root, 2); }
    public void postorder() { traversal(root, 3); }

    private void traversal(Node n, int mode) {
        if (n == null) return;
        if (mode == 2) System.out.println("- " + n.data);
        traversal(n.left, mode);
        if (mode == 1) System.out.println("- " + n.data);
        traversal(n.right, mode);
        if (mode == 3) System.out.println("- " + n.data);
    }
}
