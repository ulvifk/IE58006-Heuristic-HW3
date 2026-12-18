from typing import ClassVar

import pandas as pd

from data.solution_set import ExperimentResult
from tables.table_format import TableFormat


class FirstGenerationsTable:
    """
    B3: the initial population and the first five generations of one run, one row
    each with the cumulative evaluations and the population after survival.
    """

    GENERATION_COUNT: ClassVar[int] = 5  # after the initial population
    FILE_NAME: ClassVar[str] = "first_generations"

    @staticmethod
    def write(result: ExperimentResult) -> None:
        generation_logs = result.solver_result.generation_logs[
            : FirstGenerationsTable.GENERATION_COUNT + 1
        ]

        rows = []
        for generation_log in generation_logs:
            rows.append(
                {
                    "Gen.": generation_log.generation,
                    "Evaluations": generation_log.evaluation_count,
                    "Best": TableFormat.format_length(generation_log.best_length),
                    "Mean": TableFormat.format_length(generation_log.mean_length),
                    "Worst": TableFormat.format_length(generation_log.worst_length),
                    TableFormat.stack_header(
                        "Unique", "cycles"
                    ): generation_log.unique_cycle_count,
                    TableFormat.stack_header(
                        "Edge", "diversity"
                    ): TableFormat.format_ratio(generation_log.average_edge_diversity),
                }
            )

        TableFormat.write(FirstGenerationsTable.FILE_NAME, pd.DataFrame(rows))
