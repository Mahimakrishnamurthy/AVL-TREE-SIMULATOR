package j1f2;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.HashSet;
import java.util.Set;

// ------------------ NODE CLASS -------------------
class Node {
    int key, height, depth;
    Node left, right;

    double x, y; // current position
    double targetX, targetY; // target position

    Node(int key) {
        this.key = key;
        height = 1;
        depth = 0;
        x = y = targetX = targetY = 0;
    }
}

// ------------------ AVL TREE CLASS -------------------
class AVLTree {
    Node root;
    Set<Node> rotatedNodes = new HashSet<Node>();

    int height(Node n) { return (n == null) ? 0 : n.height; }
    int getBalance(Node n) { return (n == null) ? 0 : height(n.left) - height(n.right); }

    Node rightRotate(Node y) {
        Node x = y.left;
        Node T2 = x.right;

        x.right = y;
        y.left = T2;

        y.height = Math.max(height(y.left), height(y.right)) + 1;
        x.height = Math.max(height(x.left), height(x.right)) + 1;

        rotatedNodes.add(x);
        rotatedNodes.add(y);
        return x;
    }

    Node leftRotate(Node x) {
        Node y = x.right;
        Node T2 = y.left;

        y.left = x;
        x.right = T2;

        x.height = Math.max(height(x.left), height(x.right)) + 1;
        y.height = Math.max(height(y.left), height(y.right)) + 1;

        rotatedNodes.add(x);
        rotatedNodes.add(y);
        return y;
    }

    Node insert(Node node, int key) {
        if (node == null) return new Node(key);

        if (key < node.key)
            node.left = insert(node.left, key);
        else if (key > node.key)
            node.right = insert(node.right, key);
        else
            return node;

        node.height = 1 + Math.max(height(node.left), height(node.right));
        int balance = getBalance(node);

        // LL
        if (balance > 1 && key < node.left.key) return rightRotate(node);
        // RR
        if (balance < -1 && key > node.right.key) return leftRotate(node);
        // LR
        if (balance > 1 && key > node.left.key) {
            node.left = leftRotate(node.left);
            return rightRotate(node);
        }
        // RL
        if (balance < -1 && key < node.right.key) {
            node.right = rightRotate(node.right);
            return leftRotate(node);
        }

        return node;
    }

    Node minValueNode(Node node) {
        Node current = node;
        while (current.left != null) current = current.left;
        return current;
    }

    Node delete(Node root, int key) {
        if (root == null) return root;

        if (key < root.key) root.left = delete(root.left, key);
        else if (key > root.key) root.right = delete(root.right, key);
        else {
            if (root.left == null || root.right == null) {
                Node temp = (root.left != null) ? root.left : root.right;
                if (temp == null) root = null;
                else root = temp;
            } else {
                Node temp = minValueNode(root.right);
                root.key = temp.key;
                root.right = delete(root.right, temp.key);
            }
        }

        if (root == null) return root;

        root.height = 1 + Math.max(height(root.left), height(root.right));
        int balance = getBalance(root);

        // LL
        if (balance > 1 && getBalance(root.left) >= 0) return rightRotate(root);
        // LR
        if (balance > 1 && getBalance(root.left) < 0) {
            root.left = leftRotate(root.left);
            return rightRotate(root);
        }
        // RR
        if (balance < -1 && getBalance(root.right) <= 0) return leftRotate(root);
        // RL
        if (balance < -1 && getBalance(root.right) > 0) {
            root.right = rightRotate(root.right);
            return leftRotate(root);
        }

        return root;
    }
}

// ------------------ AVL DRAW PANEL -------------------
class AVLPanel extends JPanel {

    AVLTree tree;
    Timer animationTimer;

    AVLPanel(AVLTree tree) {
        this.tree = tree;

        animationTimer = new Timer(20, new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                boolean moving = updatePositions(tree.root);
                repaint();
                if (!moving) {
                    animationTimer.stop();
                }
            }
        });
        // Do not start here; start on operations
    }

    private int getSize(Node node) {
        if (node == null) return 0;
        return 1 + getSize(node.left) + getSize(node.right);
    }

    private void setDepths(Node node, int d) {
        if (node == null) return;
        node.depth = d;
        setDepths(node.left, d + 1);
        setDepths(node.right, d + 1);
    }

    private void setYs(Node node) {
        if (node == null) return;
        node.targetY = 60 + node.depth * 60;
        setYs(node.left);
        setYs(node.right);
    }

    private void inOrderAssignX(Node node, int[] counter, double spacing, double baseX) {
        if (node == null) return;
        inOrderAssignX(node.left, counter, spacing, baseX);
        node.targetX = baseX + counter[0] * spacing;
        counter[0]++;
        inOrderAssignX(node.right, counter, spacing, baseX);
    }

    boolean updatePositions(Node node) {
        if (node == null) return false;
        double dx = node.targetX - node.x;
        double dy = node.targetY - node.y;
        double EPS = 0.5;
        double speed = 0.2;
        boolean thisMoving = Math.abs(dx) > EPS || Math.abs(dy) > EPS;
        if (thisMoving) {
            node.x += dx * speed;
            node.y += dy * speed;
            if (Math.abs(node.x - node.targetX) < EPS && Math.abs(node.y - node.targetY) < EPS) {
                node.x = node.targetX;
                node.y = node.targetY;
            }
        }
        return thisMoving || updatePositions(node.left) || updatePositions(node.right);
    }

    void drawNode(Graphics2D g2, Node node) {
        int size = 40;

        // Shadow
        g2.setColor(Color.GRAY);
        g2.fillOval((int)node.x - size/2 + 3, (int)node.y - size/2 + 3, size, size);

        // Gradient 3D node
        GradientPaint gp = new GradientPaint((float)node.x, (float)node.y - size/2, Color.CYAN,
                                             (float)node.x, (float)node.y + size/2, Color.BLUE);
        g2.setPaint(gp);
        g2.fillOval((int)node.x - size/2, (int)node.y - size/2, size, size);

        // Border
        g2.setColor(Color.BLACK);
        g2.setStroke(new BasicStroke(3)); // thicker solid border
        g2.drawOval((int)node.x - size/2, (int)node.y - size/2, size, size);

        // Highlight rotated nodes
        if (tree.rotatedNodes.contains(node)) {
            g2.setColor(new Color(255, 0, 0, 150)); // semi-transparent red
            g2.setStroke(new BasicStroke(4));
            g2.drawOval((int)node.x - size/2 -2, (int)node.y - size/2 -2, size+4, size+4);
        }

        // Key text
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Arial", Font.BOLD, 14));
        String text = "" + node.key;
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(text, (int)(node.x - fm.stringWidth(text)/2), (int)(node.y + fm.getHeight()/4));
    }

    void drawTree(Graphics2D g2, Node node) {
        if (node == null) return;

        // Edges with thick solid black lines
        g2.setColor(Color.BLACK);
        g2.setStroke(new BasicStroke(3));
        if (node.left != null)
            g2.drawLine((int)node.x, (int)node.y, (int)node.left.x, (int)node.left.y);
        if (node.right != null)
            g2.drawLine((int)node.x, (int)node.y, (int)node.right.x, (int)node.right.y);

        drawNode(g2, node);
        drawTree(g2, node.left);
        drawTree(g2, node.right);
    }

    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        if (tree.root != null) {
            setDepths(tree.root, 0);
            setYs(tree.root);
            int size = getSize(tree.root);
            double spacing = Math.max(50.0, (double)getWidth() / (size + 1));
            double totalSpan = (size - 1) * spacing;
            double baseX = (getWidth() - totalSpan) / 2.0;
            int[] counter = {0};
            inOrderAssignX(tree.root, counter, spacing, baseX);
            drawTree(g2, tree.root);
        }
    }
}

// ------------------ MAIN FRAME -------------------
public class AVLSimulator extends JFrame implements ActionListener {

    AVLTree tree = new AVLTree();
    AVLPanel panel;
    JTextField field;
    JButton insertBtn, deleteBtn, searchBtn;

    public AVLSimulator() {
        setTitle("AVL Tree Simulator");
        setSize(1000, 800);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        panel = new AVLPanel(tree);
        add(panel, BorderLayout.CENTER);

        JPanel bottom = new JPanel();
        field = new JTextField(10);
        insertBtn = new JButton("Insert");
        deleteBtn = new JButton("Delete");
        searchBtn = new JButton("Search");

        insertBtn.addActionListener(this);
        deleteBtn.addActionListener(this);
        searchBtn.addActionListener(this);

        bottom.add(new JLabel("Key:"));
        bottom.add(field);
        bottom.add(insertBtn);
        bottom.add(deleteBtn);
        bottom.add(searchBtn);

        add(bottom, BorderLayout.SOUTH);
        setVisible(true);
    }

    public void actionPerformed(ActionEvent e) {
        try {
            int key = Integer.parseInt(field.getText());
            tree.rotatedNodes.clear();

            if (e.getSource() == insertBtn) {
                tree.root = tree.insert(tree.root, key);
                panel.animationTimer.start();
            } else if (e.getSource() == deleteBtn) {
                tree.root = tree.delete(tree.root, key);
                panel.animationTimer.start();
            } else if (e.getSource() == searchBtn) {
                if (search(tree.root, key))
                    JOptionPane.showMessageDialog(this, "Key found");
                else
                    JOptionPane.showMessageDialog(this, "Key NOT found");
                // No animation for search
            }

            panel.repaint();

            // Auto-clear input and focus
            field.setText("");
            field.requestFocus();

            Timer t = new Timer(1000, new ActionListener() {
                public void actionPerformed(ActionEvent ev) {
                    tree.rotatedNodes.clear();
                    panel.repaint();
                }
            });
            t.setRepeats(false);
            t.start();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Enter a valid integer!");
            field.setText("");
            field.requestFocus();
        }
    }

    boolean search(Node n, int key) {
        if (n == null) return false;
        if (n.key == key) return true;
        return (key < n.key) ? search(n.left, key) : search(n.right, key);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                new AVLSimulator();
            }
        });
    }
}