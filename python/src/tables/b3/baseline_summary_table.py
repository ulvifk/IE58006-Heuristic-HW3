from typing import ClassVar

import pandas as pd

from data.solution_set import ExperimentResult
from tables.table_format import TableFormat


class BaselineSummaryTable:
    """B3: one row for the run: initial and final best length, evaluations, generations and children."""

    FILE_NAME: ClassVar[str] = "baseline_summary"

    @staticmethod
    def write(result: ExperimentResult) -> None:
        solver_result = result.solver_result
        table = pd.DataFrame(
            [
                {
                    TableFormat.stack_header(
                        "Initial", "best"
                    ): TableFormat.format_length(
                        solver_result.generation_logs[0].best_length
                    ),
                    TableFormat.stack_header(
                        "Final", "best"
                    ): TableFormat.format_length(solver_result.best_solution.cost),
                    "Evaluations": solver_result.evaluation_count,
                    "Generations": len(solver_result.generation_logs) - 1,
                    "Children": solver_result.offspring_count,
                }
            ]
        )
        TableFormat.write(BaselineSummaryTable.FILE_NAME, table)
