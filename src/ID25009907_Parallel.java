// StudentId 25009907
// Name Vaitheeshwar Badrinarayanan
import java.util.Random;
import java.util.concurrent.CyclicBarrier;

public class ID25009907_Parallel {

    // Cell states: empty,tree,or burning
    static final int EMPTY = 0;
    static final int TREE = 1;
    static final int BURNING = 2;

    int rows, cols, steps, numThreads;
    double growthProbability, burnProbability;

    int[][] currentGrid; //  Current state of the forest
    int[][] nextGrid;  // next state after this step

    CyclicBarrier barrier; // Synchronizes the threads after each step
    volatile int currentStep = 0;     //  to track and print the current simulation step

    public ID25009907_Parallel(int rows, int cols, int steps, int numThreads,
                               double growthProbability, double burnProbability) {

        this.rows = rows;
        this.cols = cols;
        this.steps = steps;
        this.numThreads = numThreads;
        this.growthProbability = growthProbability;
        this.burnProbability = burnProbability;

        currentGrid = new int[rows][cols];
        nextGrid = new int[rows][cols];

        initializeGrid(); // Set up the initial forest state

        // barrier action: swap grids and print statistics
        barrier = new CyclicBarrier(numThreads, () -> {
            // Swap current and next grid
            int[][] temp = currentGrid;
            currentGrid = nextGrid;
            nextGrid = temp;

            // Collect and print statistics for this step
            Thread stats = new Thread(() -> {
                int empty = 0, tree = 0, burning = 0;
                for (int i = 0; i < rows; i++) {
                    for (int j = 0; j < cols; j++) {
                        if (currentGrid[i][j] == EMPTY) empty++;
                        else if (currentGrid[i][j] == TREE) tree++;
                        else if (currentGrid[i][j] == BURNING) burning++;
                    }
                }
                 // Prints the current step number and cell counts
                System.out.println("Step=" + currentStep +
                        " Empty=" + empty + " Tree=" + tree + " Burning=" + burning);
            });

            stats.start();
            try { stats.join(); } catch (Exception ignored) {}
        });
    }

    //  fill grid with trees, and set the middle cell to burning
    public void initializeGrid() {
        for (int i = 0; i < rows; i++)
            for (int j = 0; j < cols; j++)
                currentGrid[i][j] = TREE;

        currentGrid[rows / 2][cols / 2] = BURNING;
    }


     // Worker class handles updating a chunk of rows in the grid.

    class Worker implements Runnable {
        int startRow, endRow;

        Worker(int startRow, int endRow) {
            this.startRow = startRow;
            this.endRow = endRow;
        }

        @Override
        public void run() {
            Random rand = new Random();

            for (int step = 0; step < steps; step++) {

                // Process assigned chunk of rows
                for (int i = startRow; i < endRow; i++) {
                    for (int j = 0; j < cols; j++) {

                        int state = currentGrid[i][j];

                        if (state == EMPTY) {
                            // Empty may regrow into a tree with a probability
                            nextGrid[i][j] = (rand.nextDouble() < growthProbability)
                                    ? TREE : EMPTY;
                        }

                        else if (state == TREE) {
                            // Check neighborhood for burning trees by default it is false
                            boolean burningNeighbor = false;

                            for (int di = -1; di <= 1; di++) {
                                for (int dj = -1; dj <= 1; dj++) {
                                    if (di == 0 && dj == 0) continue; // skip self
                                    int ni = (i + di + rows) % rows;
                                    int nj = (j + dj + cols) % cols;

                                    if (currentGrid[ni][nj] == BURNING) {
                                        burningNeighbor = true;
                                        break;
                                    }
                                }
                            }

                            // Burn if neighbor burning with given probability, else remain a tree
                            if (burningNeighbor && rand.nextDouble() < burnProbability)
                                nextGrid[i][j] = BURNING;
                            else
                                nextGrid[i][j] = TREE;
                        }

                        else if (state == BURNING) {
                            // A burning tree becomes empty
                            nextGrid[i][j] = EMPTY;
                        }
                    }
                }

                // Before waiting, update the shared step value
                currentStep = step;

                // Wait for all threads to finish this step before proceeding (barrier)
                try {
                    barrier.await();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
    }


     //  Launch threads and start the parallel simulation.

    public void runParallelSimulation() throws InterruptedException {
        Thread[] workers = new Thread[numThreads];
        int chunk = rows / numThreads;
        for (int t = 0; t < numThreads; t++)
        {
            int start = t * chunk;
             int end = (t == numThreads - 1) ? rows : (t + 1) * chunk;
            workers[t] = new Thread(new Worker(start, end));
             workers[t].start();
        }
        for (Thread worker : workers) worker.join();
    }


     //  Main method to run the simulation with example parameters.
    public static void main(String[] args) throws Exception {
        ID25009907_Parallel sim = new ID25009907_Parallel(500, 500, 1000,
                8, 0.05, 0.20);

        long start = System.currentTimeMillis();
        sim.runParallelSimulation();
        long end = System.currentTimeMillis();

        System.out.println("Time = " + (end - start) + " ms");
    }
}
