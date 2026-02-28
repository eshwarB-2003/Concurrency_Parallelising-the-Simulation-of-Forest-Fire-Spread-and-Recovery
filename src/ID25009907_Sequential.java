// ID 25009907
// Name : Vaitheeshwar Badrinarayanan

import java.util.Random;

public class ID25009907_Sequential {

    static final int EMPTY = 0;
    static final int TREE = 1;
    static final int BURNING = 2;

    private final int rows, cols;
    private int[][] grid;
    private final double growthProbability, burnProbability;
    private final Random rand;
 // Initialize the simulation with grid size and probabilities.
    public ID25009907_Sequential(int rows, int cols,
                                 double growthProbability,
                                 double burnProbability) {
        this.rows = rows;
        this.cols = cols;
        this.growthProbability = growthProbability;
        this.burnProbability = burnProbability;
        this.grid = new int[rows][cols];
        this.rand = new Random();  // Single random instance
        initializeGrid();
    }
//  Fill the grid with trees, ignite a tree in the center.
    public void initializeGrid() {
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                grid[i][j] = TREE;
            }
        }
        // Start center burning
        grid[rows / 2][cols / 2] = BURNING;
    }
//Perform one simulation step  update every cell's state.
    public void updateStep() {
        int[][] newGrid = new int[rows][cols];

        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                int state = grid[i][j];

                if (state == EMPTY) {
                    // empty cells can regrow into a tree
                    if (rand.nextDouble() < growthProbability) {
                        newGrid[i][j] = TREE;
                    } else {
                        newGrid[i][j] = EMPTY;
                    }
                } else if (state == TREE) {
                    boolean hasBurningNeighbors = false;
  // trees can catch fire from burning neighbors
                    for (int di = -1; di <= 1; di++) {
                        for (int dj = -1; dj <= 1; dj++) {
                            if (di == 0 && dj == 0) continue;

                            int ni = (i + di + rows) % rows;
                            int nj = (j + dj + cols) % cols;

                            if (grid[ni][nj] == BURNING) {
                                hasBurningNeighbors = true;
                                break;
                            }
                        }
                        if (hasBurningNeighbors) break;
                    }

                    if (hasBurningNeighbors && rand.nextDouble() < burnProbability) {
                        newGrid[i][j] = BURNING;
                    } else {
                        newGrid[i][j] = TREE;
                    }
                } else if (state == BURNING) {
                    newGrid[i][j] = EMPTY;
                }
            }
        }
        grid = newGrid; // update the forest state
    }

    public void printCellCounts(int step) {
        int empty = 0, tree = 0, burning = 0;

        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                if (grid[i][j] == EMPTY) empty++;
                else if (grid[i][j] == TREE) tree++;
                else if (grid[i][j] == BURNING) burning++;
            }
        }
//Show the current step number and states
        System.out.println("Step " + step + ": Empty=" + empty +
                " Tree=" + tree + " Burning=" + burning);
    }

    public void run(int steps) {
        long startTime = System.currentTimeMillis();

        for (int t = 0; t < steps; t++) {
            updateStep();
            printCellCounts(t);
        }

        long endTime = System.currentTimeMillis();
        System.out.println("Simulation finished in " + (endTime - startTime) + " ms.");
    }
    // run the simulation with chosen parameters.
    public static void main(String[] args) {
        ID25009907_Sequential sim =
                new ID25009907_Sequential(500, 500, 0.05, 0.20);
        sim.run(1000);
    }
}


