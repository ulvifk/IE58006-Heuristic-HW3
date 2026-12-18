from collections import defaultdict
from typing import ClassVar

import pandas as pd

from data.run_statistics import RunStatistics
from data.solution_set import ExperimentResult, SolutionSet
from tables.table_format import TableFormat


class ParameterTuningTable:
    """C1: one row per (mu, pm) setting with the Part C statistics over its seeds and the generations it ran."""

    FILE_NAME: ClassVar[str] = "c1_parameter_tuning"

    @staticmethod
    def write(solution_set: SolutionSet) -> None:
        results_by_setting: dict[tuple[int, float], list[ExperimentResult]] = (
            defaultdict(list)
        )
        for result in solution_set.results:
            setting = (
                result.config.population_size,
                result.config.mutation_probability,
            )
            results_by_setting[setting].append(result)

        rows = []
        for setting in sorted(results_by_setting):
            results = results_by_setting[setting]
            statistics = RunStatistics.get_group_statistics(results)
            rows.append(
                {
                    "$\\mu$": setting[0],
                    "$p_m$": f"{setting[1]:.2f}",
                    "Best": TableFormat.format_length(statistics.best_length),
                    "Mean": TableFormat.format_length(statistics.mean_length),
                    "Std. dev.": TableFormat.format_length(
                        statistics.length_standard_deviation
                    ),
                    TableFormat.stack_header(
                        "Runtime", "(ms)"
                    ): TableFormat.format_milliseconds(statistics.mean_runtime_seconds),
                    TableFormat.stack_header(
                        "Final", "diversity"
                    ): TableFormat.format_ratio(statistics.mean_final_diversity),
                    TableFormat.stack_header(
                        "Unique", "cycles"
                    ): TableFormat.format_count(
                        statistics.mean_final_unique_cycle_count
                    ),
                    "Generations": len(results[0].solver_result.generation_logs) - 1,
                }
            )

        TableFormat.write(ParameterTuningTable.FILE_NAME, pd.DataFrame(rows))
