from dataclasses import dataclass


@dataclass(frozen=True, slots=True)
class City:
    id: int
    x: float
    y: float


@dataclass(frozen=True, slots=True)
class DistanceMatrix:
    distances: tuple[
        tuple[float, ...], ...
    ]  # [from city id][to city id] -> rounded distance


@dataclass(frozen=True, slots=True)
class GeneticAlgorithmConfig:
    population_size: int  # mu
    crossover_probability: float  # pc
    mutation_probability: float  # pm, per child
    evaluation_budget: int  # B, including the mu initial tours

    variant: str  # PLAIN, DIVERSITY_CONTROLLED or MEMETIC
    seed: int
    config_key: str  # e.g. plain_mu-30_pm-0.10_seed-0


@dataclass(frozen=True, slots=True)
class Tour:
    city_ids: tuple[
        int, ...
    ]  # [position] -> city id; the return to the first city is implied


@dataclass(frozen=True, slots=True)
class Solution:
    tour: Tour
    cost: float  # closed-tour length, including the return to the first city


@dataclass(frozen=True, slots=True)
class GenerationLog:
    """The population after one generation's survivor selection."""

    generation: int  # 0 for the initial population
    evaluation_count: int  # candidate evaluations used so far

    best_length: float
    mean_length: float
    worst_length: float

    unique_cycle_count: int
    average_edge_diversity: float  # mean D(s, t) over all population pairs


@dataclass(frozen=True, slots=True)
class BestSoFarRecord:
    """One improvement of the best-so-far length."""

    evaluation_count: int  # evaluations used when it was found
    length: float


@dataclass(frozen=True, slots=True)
class SolverResult:
    best_solution: Solution
    final_population: tuple[Solution, ...]  # ranked; [rank - 1] -> solution
    generation_logs: tuple[
        GenerationLog, ...
    ]  # [generation] -> population after it; [0] -> the initial population
    best_so_far_records: tuple[
        BestSoFarRecord, ...
    ]  # every improvement, by increasing evaluation count

    evaluation_count: int
    offspring_count: int  # children generated and evaluated
    local_search_scan_count: int  # full 2-opt scans, 170 evaluations each
    runtime_seconds: float  # the search alone, without the generation logs


@dataclass(frozen=True, slots=True)
class ProblemData:
    cities: tuple[City, ...]  # [city id] -> city
    distance_matrix: DistanceMatrix


@dataclass(frozen=True, slots=True)
class ExperimentResult:
    problem_data: ProblemData
    config: GeneticAlgorithmConfig
    solver_result: SolverResult


@dataclass(frozen=True, slots=True)
class SolutionSet:
    results: tuple[ExperimentResult, ...]  # one per run file, ordered by file path
