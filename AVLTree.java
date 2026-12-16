//AVLTREE made to sort the flights based on stability then order number
import java.util.ArrayList;
import java.util.List;

public class AVLTree {
    private class Node {
        FlightData data;
        Node left, right;
        int height;

        Node(FlightData data) {
            this.data = data;
            this.height = 1;
        }
    }
    private Node root;

    //height of node
    private int height(Node N) {
        if (N == null) return 0;
        return N.height;
    }
    private int max(int a, int b) {
        return (a > b) ? a : b;
    }
    // Right Rotation
    private Node rightRotate(Node y) {
        Node x = y.left;
        Node T2 = x.right;
        x.right = y;
        y.left = T2;
        //update heights
        y.height = max(height(y.left), height(y.right)) + 1;
        x.height = max(height(x.left), height(x.right)) + 1;
        return x;
    }
    //left rotation
    private Node leftRotate(Node x) {
        Node y = x.right;
        Node T2 = y.left;
        y.left = x;
        x.right = T2;
        //update heights
        x.height = max(height(x.left), height(x.right)) + 1;
        y.height = max(height(y.left), height(y.right)) + 1;
        return y;
    }
    //get Balance factor of node
    private int getBalance(Node N) {
        if (N == null) return 0;
        return height(N.left) - height(N.right);
    }
    public void insert(FlightData data) {
        root = insertRec(root, data);
    }
    private Node insertRec(Node node, FlightData data) {
        //normal BST insertion
        if (node == null)
            return new Node(data);
        int cmp = compare(data, node.data);
        if (cmp < 0)
            node.left = insertRec(node.left, data);
        else if (cmp > 0)
            node.right = insertRec(node.right, data);
        else
            return node;
        //update height
        node.height = 1 + max(height(node.left), height(node.right));
        // 3. Get the balance factor of this ancestor node to check whether this node became unbalanced
        int balance = getBalance(node);

        //if this node becomes unbalanced, then there are 4 solutions
        // Left Left Case
        if (balance > 1 && compare(data, node.left.data) < 0)
            return rightRotate(node);
        //Right Right Case
        if (balance < -1 && compare(data, node.right.data) > 0)
            return leftRotate(node);
        //Left Right Case
        if (balance > 1 && compare(data, node.left.data) > 0) {
            node.left = leftRotate(node.left);
            return rightRotate(node);
        }
        //Right Left Case
        if (balance < -1 && compare(data, node.right.data) < 0) {
            node.right = rightRotate(node.right);
            return leftRotate(node);
        }
        return node;
    }
    private int compare(FlightData a, FlightData b) {
        // Primary: Stability
        if (a.getStability() > b.getStability()) return 1;
        if (a.getStability() < b.getStability()) return -1;

        // Secondary: Insert Order (Lower insert order = "Better/Larger" priority)
        if (a.getInsertOrder() < b.getInsertOrder()) return 1;
        if (a.getInsertOrder() > b.getInsertOrder()) return -1;

        return 0; // Should not happen if insertOrder is unique
    }
    // Returns the list of flights sorted from Best to Worst
    public List<FlightData> getSortedList() {
        List<FlightData> result = new ArrayList<>();
        // Because we put "Better" items to the "Right" (treated them as larger),
        // we use Reverse In-Order Traversal (Right -> Root -> Left) to get Descending Order.
        reverseInOrder(root, result);
        return result;
    }

    private void reverseInOrder(Node node, List<FlightData> list) {
        if (node != null) {
            reverseInOrder(node.right, list);
            list.add(node.data);
            reverseInOrder(node.left, list);
        }
    }
}