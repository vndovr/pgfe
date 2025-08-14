package io.pgfe;

import lombok.Data;

public class TEST {

    @Data
    static class Node {
        int data;
        Node left;
        Node right;
    }

    public static void main(String[] args) {

        Node node1 = new Node();
        node1.data = 1;

        Node node3 = new Node();
        node3.data = 3;

        Node node2 = new Node();
        node2.data = 2;
        node2.left = node1;
        node2.right = node3;


        Node node5 = new Node();
        node5.data = 5;

        Node node7 = new Node();
        node7.data = 7;

        Node node6 = new Node();
        node6.data = 6;
        node6.left = node5;
        node6.right = node7;


        Node node4 = new Node();
        node4.data = 4;
        node4.left = node2;
        node4.right = node6;


        System.out.println(checkBST(node4));
    }


    static  boolean checkBST(Node root) {
        return _checkBST(root) >= 0;
    }

    static  int  _checkBST(Node root) {
        int max = root.data;
        int lhs = root.left != null ?  _checkBST(root.left) : root.data - 1;
        if (lhs < 0) return lhs;
        int rhs = root.right != null ? max = _checkBST(root.right) : root.data + 1;
        if (rhs < 0 ) return rhs;
        if ((lhs < root.data) && (root.data < rhs)) return max;
        else return -1;
    }
}
