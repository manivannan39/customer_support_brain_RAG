import java.util.*;

class TreeNode {
    int val;
    TreeNode left;
    TreeNode right;
    
    TreeNode(int val) {
        this.val = val;
    }
}

public class TreeProblems {
    
    // Problem 1: Maximum Depth of Binary Tree (DFS - Recursive)
    // Time: O(n), Space: O(h) where h is height (recursion stack)
    public int maxDepth(TreeNode root) {
        if (root == null) {
            return 0;
        }
        
        int leftDepth = maxDepth(root.left);
        int rightDepth = maxDepth(root.right);
        
        return 1 + Math.max(leftDepth, rightDepth);
    }
    
    
    // Problem 2: Binary Tree Level Order Traversal (BFS)
    // Time: O(n), Space: O(w) where w is max width
    public List<List<Integer>> levelOrder(TreeNode root) {
        List<List<Integer>> result = new ArrayList<>();
        
        if (root == null) {
            return result;
        }
        
        Queue<TreeNode> queue = new LinkedList<>();
        queue.add(root);
        
        while (!queue.isEmpty()) {
            // Queue visualization for each level:
            // Iteration 1: [3]        → levelSize = 1
            // Iteration 2: [9, 20]    → levelSize = 2
            // Iteration 3: [15, 7]    → levelSize = 2
            int levelSize = queue.size();
            List<Integer> currentLevel = new ArrayList<>();
            
            // Process all nodes at current level
            for (int i = 0; i < levelSize; i++) {
                TreeNode node = queue.poll();
                currentLevel.add(node.val);
                
                if (node.left != null) {
                    queue.add(node.left);
                }
                if (node.right != null) {
                    queue.add(node.right);
                }
            }
            
            result.add(currentLevel);
        }
        
        return result;
    }
    
    
    public static void main(String[] args) {
        TreeProblems tp = new TreeProblems();
        
        // Create test tree:
        //       3
        //      / \
        //     9  20
        //       /  \
        //      15   7
        
        TreeNode root = new TreeNode(3);
        root.left = new TreeNode(9);
        root.right = new TreeNode(20);
        root.right.left = new TreeNode(15);
        root.right.right = new TreeNode(7);
        
        // Test maxDepth (DFS)
        System.out.println("Maximum Depth (DFS): " + tp.maxDepth(root)); // Output: 3
        
        // Test levelOrder (BFS)
        System.out.println("Level Order Traversal (BFS): " + tp.levelOrder(root));
        // Output: [[3], [9, 20], [15, 7]]
    }
}
