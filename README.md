# IE 58006 Heuristic Optimization, Assignment 3: Genetic Algorithm

A genetic algorithm for a 20-city Euclidean TSP, in a plain, a diversity-controlled and
a memetic variant, the experiments the assignment asks for, and the report built from
their results.

The genetic algorithm and the experiments are implemented in Java, under
`src/main/java`. Python, under `python/`, is used only for analysis and plotting: it
reads the results Java writes and turns them into the report's tables and figures.

The project has three parts that run in order:

1. Java solves every run and writes one JSON file per run to `experiments/`.
2. Python reads those files and writes the report's tables and figures into `latex/`.
3. LaTeX builds the report from `latex/main.tex`. Part A is a handwritten page,
   `latex/part_a_handwritten.pdf`, which the report includes.

## Requirements

- JDK 27. Gradle downloads it through the toolchain resolver if it is not installed.
- [uv](https://docs.astral.sh/uv/) for the Python analysis (Python 3.14).
- A TeX distribution with `latexmk` and `pdflatex`.

## Running

```sh
# 1. Run the baseline and every Part C experiment; writes experiments/<experiment>/*.json
./gradlew run

# 2. Write the tables and figures into latex/tables and latex/figures
cd python
uv run python src/write_tables.py
uv run python src/write_plots.py

# 3. Build the report into latex/build/main.pdf
cd ../latex
latexmk main.tex
```

Every run has a budget of 12,000 candidate evaluations and uses $p_c = 0.90$:

- `baseline`: plain GA, $\mu = 30$, $p_m = 0.10$, seed 0.
- `c1_parameter_tuning`: plain GA, $\mu$ in {10, 30, 60} and $p_m$ in {0, 0.10, 0.30},
  each with seeds 0 to 9 (90 runs).
- `c2_c3_variant_comparison`: plain, diversity-controlled and memetic GA with the
  setting C1 selects, each with seeds 10 to 19 (30 runs). The setting is the one with
  the smallest mean final best length in `c1_parameter_tuning`; ties go to the smaller
  $\mu$, then the smaller $p_m$.

Runs are reproducible. Each run has its own `java.util.Random`, seeded with the run's
seed, and the same seed gives the same initial population in every variant.

Runs go one after another on one JVM, so that their runtimes are comparable. Before the
first experiment, 30 warm-up runs (every variant with $\mu = 30$, $p_m = 0.10$, seeds 0
to 9) let the JIT compile the solver. Their results are discarded.

## Algorithm

- A tour is a permutation of the 20 cities that starts at city 0 and is closed back to
  it. Distances are Euclidean, rounded to two decimals, and computed once.
- The initial population is the baseline tour and $\mu - 1$ random permutations of
  cities 1 to 19, each after city 0.
- Tours are ranked by increasing length, then lexicographically by their city ids, then
  by input order. Parents come before children in the survival pool.
- Each child has two parents, selected independently by roulette wheel on the ranks,
  with weight $\mu - r + 1$ for rank $r$.
- With probability $p_c$ the child is built by order crossover (OX): the segment
  between two distinct random positions of the first parent is copied, the other cities
  follow in the second parent's order, scanned cyclically from the position after the
  segment's last city, and the child is rotated to start at city 0. Otherwise the child
  is a copy of the first parent.
- With probability $p_m$ the cities at two distinct random nonzero positions are
  swapped. The child is then evaluated once.
- A generation builds $\mu$ children, or fewer if the budget runs out. Survival is
  elitist $(\mu + \lambda)$: the best $\mu$ of parents and children stay.
- Diversity-controlled variant: survival keeps the best tour of each distinct
  undirected cycle (same edge set), best cycles first. Duplicates fill the remaining
  places only if there are fewer than $\mu$ distinct cycles.
- Memetic variant: every fifth child, counted across generations, also gets one
  best-improvement 2-opt step. The scan examines all 170 moves, each from the four
  edges it changes, and costs 170 evaluations whether or not a move is applied. It is
  skipped when fewer than 170 evaluations remain. Ties go to the smallest $(i, j)$.
- The budget counts the initial tours, every child and every examined 2-opt move. A run
  never exceeds it and finishes survival with the last partial batch.
- Each generation is logged with its best, mean and worst length, its number of unique
  cycles and its average edge diversity $D(s, t) = 1 - |E(s) \cap E(t)| / 20$ over all
  pairs of the population.
- The best-so-far tour is kept separately and only replaced by a strictly better one.
- The best tour and the final population of each run pass the feasibility checks before
  the run is written.

## Development

```sh
./gradlew formatAndCheck            # format Java, compile, test and run SpotBugs
cd python && uv run ruff format . && uv run ruff check . && uv run pyrefly check
```
