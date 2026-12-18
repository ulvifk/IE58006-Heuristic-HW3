from typing import ClassVar

import pandas as pd

from data.solution_set import GeneticAlgorithmConfig, SolutionSet
from tables.table_format import TableFormat


class MeanBestGridTable:
    """
    C1: the mean final best length over seeds as a mu x pm grid; the setting the
    C2 and C3 runs froze is in bold.
    """

    FILE_NAME: ClassVar[str] = "c1_mean_best_grid"

    @staticmethod
    def write(solution_set: SolutionSet, selected: GeneticAlgorithmConfig) -> None:
        runs = []
        for result in solution_set.results:
            runs.append(
                {
                    "population_size": result.config.population_size,
                    "mutation_probability": result.config.mutation_probability,
                    "best_cost": result.solver_result.best_solution.cost,
                }
            )
        means = (
            pd.DataFrame(runs)
            .groupby(["population_size", "mutation_probability"])["best_cost"]
            .mean()
        )

        rows = []
        for population_size in sorted(means.index.get_level_values(0).unique()):
            row = {"$\\mu$": population_size}
            for mutation_probability in sorted(
                means.index.get_level_values(1).unique()
            ):
                cell = TableFormat.format_length(
                    means[(population_size, mutation_probability)]
                )
                if MeanBestGridTable._is_selected(
                    population_size, mutation_probability, selected
                ):
                    cell = f"\\textbf{{{cell}}}"

                row[f"$p_m = {mutation_probability:.2f}$"] = cell
            rows.append(row)

        TableFormat.write(MeanBestGridTable.FILE_NAME, pd.DataFrame(rows))

    @staticmethod
    def _is_selected(
        population_size: int,
        mutation_probability: float,
        selected: GeneticAlgorithmConfig,
    ) -> bool:
        if population_size != selected.population_size:
            return False
        if mutation_probability != selected.mutation_probability:
            return False

        return True
