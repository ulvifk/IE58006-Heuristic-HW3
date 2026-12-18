from dataclasses import dataclass
from statistics import mean, stdev

from data.solution_set import ExperimentResult


@dataclass(frozen=True, slots=True)
class GroupStatistics:
    """The statistics Part C reports for a group of runs that differ only in seed."""

    run_count: int

    best_length: float  # the smallest final best length over the runs
    mean_length: float
    length_standard_deviation: float  # sample standard deviation

    mean_runtime_seconds: float
    mean_final_diversity: float  # average edge diversity of the final population
    mean_final_unique_cycle_count: float

    mean_offspring_count: float
    mean_local_search_scan_count: float


class RunStatistics:
    """Values read off one run or a group of runs, for the tables and plots."""

    @staticmethod
    def get_group_statistics(results: list[ExperimentResult]) -> GroupStatistics:
        best_lengths = []
        for result in results:
            best_lengths.append(result.solver_result.best_solution.cost)

        final_logs = []
        for result in results:
            final_logs.append(result.solver_result.generation_logs[-1])

        return GroupStatistics(
            run_count=len(results),
            best_length=min(best_lengths),
            mean_length=mean(best_lengths),
            length_standard_deviation=stdev(best_lengths),
            mean_runtime_seconds=mean(
                result.solver_result.runtime_seconds for result in results
            ),
            mean_final_diversity=mean(log.average_edge_diversity for log in final_logs),
            mean_final_unique_cycle_count=mean(
                log.unique_cycle_count for log in final_logs
            ),
            mean_offspring_count=mean(
                result.solver_result.offspring_count for result in results
            ),
            mean_local_search_scan_count=mean(
                result.solver_result.local_search_scan_count for result in results
            ),
        )

    @staticmethod
    def get_best_so_far_at(result: ExperimentResult, evaluation_count: int) -> float:
        """
        The best length found within the first evaluation_count evaluations: the
        latest best-so-far record at or before it; e.g. records (1, 94.15),
        (12, 80.0) -> 94.15 at 5, 80.0 at 12 and at 500.
        """
        best_length = result.solver_result.best_so_far_records[0].length
        for record in result.solver_result.best_so_far_records:
            if record.evaluation_count > evaluation_count:
                break

            best_length = record.length

        return best_length
