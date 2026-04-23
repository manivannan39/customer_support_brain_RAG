import java.util.*;

class numberOfIslands {
    public int numIslands(char[][] grid) {
        int r = grid.length;
        if (r == 0) {
            return 0;
        }
        int c = grid[0].length;
        int[][] visited = new int[r][c];
        int count = 0;
        for (int i = 0; i < r; i++) {
            for (int j = 0; j < c; j++) {
                if (grid[i][j] == '1' && visited[i][j] == 0) {
                    count++;
                    bfs(grid, visited, i, j);
                }
            }
        }
        return count;
    }

    public void bfs(char[][] grid, int[][] visited, int i, int j) {
        int r = grid.length;
        int c = grid[0].length;
        visited[i][j] = 1;
        Queue<pair> q = new LinkedList<>();
        q.add(new pair(i, j));
        while (!q.isEmpty()) {
            pair p = q.poll();
            int x = p.first;
            int y = p.second;

            // Directions for 4-way adjacency: up, down, left, right
            int[] dr = {-1, 1, 0, 0};  // Row deltas: -1 (up), 1 (down), 0 (left/right)
            int[] dc = {0, 0, -1, 1};  // Column deltas: 0 (up/down), -1 (left), 1 (right)
            for (int d = 0; d < 4; d++) {  // Iterate through the 4 possible directions
                int nr = x + dr[d];
                int nc = y + dc[d];

                if (nr >= 0 && nr < r && nc >= 0 && nc < c && grid[nr][nc] == '1' && visited[nr][nc] == 0) {
                    visited[nr][nc] = 1;
                    q.add(new pair(nr, nc));
                }
            }
        }
    }
}