🔥 Concurrency: Parallelising Forest Fire Spread Simulation
Overview

This project implements a probabilistic forest fire simulation using both sequential and multithreaded approaches. The simulation models fire spread, tree growth, and recovery over discrete time steps on a 2D toroidal grid.

The primary goal of the project is to explore parallelisation strategies and analyze scalability using classical parallel performance metrics.

Simulation Model

Each grid cell can be in one of three states:

EMPTY (0)

TREE (1)

BURNING (2)

Update Rules

Burning → becomes Empty in next timestep

Tree → becomes Burning if at least one neighbour is burning (based on burnProbability)

Empty → becomes Tree with probability growthProbability

Grid uses toroidal boundaries (edges wrap around)

Parallel Design

The parallel implementation applies:

1. Data Parallelism

Grid rows are evenly partitioned across worker threads (2, 4, 8 threads tested)

Each thread updates a distinct region of the grid

2. Double Buffering

currentGrid (read-only)

nextGrid (write-only)

Prevents race conditions and ensures deterministic updates

3. Synchronization

CyclicBarrier used to synchronize all worker threads at each timestep

Prevents inconsistent reads between simulation steps

4. Task Parallelism

Separate thread for aggregating EMPTY / TREE / BURNING counts

Reduces interference with simulation update threads

Performance Evaluation

The project evaluates scalability using:

Speedup (Sp)

Efficiency (Ep)

Amdahl’s Law (Serial Fraction)

Gustafson’s Law (Scaled Speedup)

Karp–Flatt Metric

Experiments were conducted on varying thread counts (1, 2, 4, 8) and workloads (400–1000 steps).

Results show:

Noticeable performance improvement up to 4 threads

Diminishing returns at 8 threads due to synchronization and memory overhead

Larger workloads improve parallel efficiency

Key Learning Outcomes

Understanding of data vs task parallelism

Practical experience with thread synchronization

Performance benchmarking and scalability analysis

Impact of synchronization overhead on speedup

Limits imposed by Amdahl’s Law

If you want a SHORT GitHub description (for the repo subtitle), use:

Multithreaded forest fire simulation using Java. Implements data parallelism, double buffering, and barrier synchronization with full scalability analysis (Speedup, Amdahl, Gustafson, Karp–Flatt).

If you’d like, I can now:

Help you make your README look more professional (with badges + structure)

Improve repo structure to look industry-level

Help you prepare answers if someone questions this in an interview

readme in ddetil

Perfect — I’ll give you a detailed, professional README that makes your repo look strong for systems / performance-oriented roles (like Xcelerit-level companies).

You can copy-paste this directly into your GitHub README.md.

🌲 Concurrency: Parallelising the Simulation of Forest Fire Spread and Recovery
📌 Overview

This project implements a probabilistic forest fire simulation using both sequential and multithreaded approaches in Java.

The primary objective is to explore parallel computing concepts, evaluate scalability, and analyze performance bottlenecks using classical parallel performance models.

The simulation models fire spread, recovery, and regrowth across a 2D grid using probabilistic rules. The parallel version applies data parallelism, synchronization primitives, and structured performance benchmarking to study real-world scalability constraints.

🧠 Simulation Model

The forest is represented as a 2D grid where each cell can be in one of three states:

State	Value
EMPTY	0
TREE	1
BURNING	2
🔁 Update Rules (per timestep)

Burning → Empty
A burning tree becomes empty in the next step.

Tree → Burning
A tree catches fire if at least one of its 8 neighboring cells is burning, based on a probability (burnProbability).

Empty → Tree
An empty cell grows a new tree with probability (growthProbability).

🌐 Boundary Condition

The grid uses toroidal wrapping, meaning:

Top connects to bottom

Left connects to right

This ensures continuous neighbor evaluation without edge special cases.

🏗️ Implementation Architecture
1️⃣ Sequential Baseline

The sequential implementation:

Iterates over all cells per timestep

Uses a separate newGrid for safe state updates

Serves as the correctness and performance baseline (T₁)

This baseline is critical for calculating speedup and efficiency.

⚡ Parallel Design

The simulation is parallelized using structured concurrency principles.

🔹 Data Parallelism

The 2D grid is partitioned by rows.

Each worker thread processes a distinct set of rows.

Tested with: 2, 4, and 8 threads

Example partition (100 rows, 4 threads):

Thread 0 → Rows 0–24
Thread 1 → Rows 25–49
Thread 2 → Rows 50–74
Thread 3 → Rows 75–99

This avoids write conflicts and improves load balance.

🔹 Double Buffering (Race Condition Prevention)

Two grid buffers are maintained:

currentGrid (read-only)

nextGrid (write-only)

This prevents:

Partial updates

Read-write interference

Inconsistent simulation states

After each timestep:

currentGrid = nextGrid
🔹 Synchronization

A CyclicBarrier ensures:

All worker threads complete a timestep

No thread advances prematurely

Deterministic simulation behavior

Without synchronization, threads may operate on mixed old/new data, breaking simulation correctness.

🔹 Task Parallelism

In addition to grid updating:

A separate thread computes cell state statistics (EMPTY / TREE / BURNING)

This reduces workload on update threads

Enables overlap between computation and aggregation

📊 Performance Evaluation

The project evaluates scalability using classical parallel performance metrics.

🧮 Speedup (Sp)
𝑆
𝑝
=
𝑇
1
/
𝑇
𝑝
Sp=T1/Tp

Measures how much faster the parallel version runs compared to sequential.

⚙️ Efficiency (Ep)
𝐸
𝑝
=
𝑆
𝑝
/
𝑃
Ep=Sp/P

Indicates how effectively threads are utilized.

📉 Amdahl’s Law (Serial Fraction)

Estimates the portion of the program that behaves serially:

Measured serial fraction ranged between 30%–43%

Synchronization and memory access were major limiting factors

📈 Gustafson’s Law

Demonstrates improved scaling with larger workloads.

Results showed near-linear scaling for higher step counts.

🧪 Karp–Flatt Metric

Used to estimate effective parallel overhead including:

Barrier synchronization

Thread scheduling

Memory contention

🖥️ Experimental Setup

CPU: 13th Gen Intel i3 (6 cores)

RAM: 8GB

Grid Size: 500 × 500

Threads tested: 1, 2, 4, 8

Steps tested: 400, 600, 1000

📈 Observations

Speedup improves up to 4 threads

Diminishing returns at 8 threads

Efficiency drops due to:

Barrier synchronization overhead

Memory bandwidth contention

Thread scheduling costs

Larger workloads reduce relative synchronization overhead

🎯 Key Learning Outcomes

Practical understanding of data vs task parallelism

Synchronization strategies using barriers

Double buffering for race condition prevention

Scalability limitations in shared-memory systems

Real-world implications of Amdahl’s Law

🚀 Future Improvements

Replace barrier with more granular synchronization

Explore ForkJoinPool / ExecutorService optimizations

Experiment with lock-free or reduced-synchronization models

Extend simulation to GPU parallelization (CUDA/OpenCL)

📚 Technologies Used

Java

Multithreading

CyclicBarrier

Performance Benchmarking

Parallel Computing Theory

📌 Why This Project Matters

This project demonstrates the practical limits of parallel scalability and the real-world trade-offs between concurrency, synchronization, and performance — concepts fundamental to high-performance computing and systems engineering.
