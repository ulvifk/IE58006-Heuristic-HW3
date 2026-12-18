from typing import ClassVar

import matplotlib.pyplot as plt

from data.solution_set import ExperimentResult
from labels import Labels
from plots.plot_format import PlotFormat


class BestSoFarPlot:
    """
    B3: the best-so-far length of one run against evaluations used, as a step line
    that holds each length until the next improvement and runs on to the budget.
    """

    FILE_NAME: ClassVar[str] = "best_so_far"

    @staticmethod
    def write(result: ExperimentResult) -> None:
        records = result.solver_result.best_so_far_records
        evaluation_counts = [record.evaluation_count for record in records]
        lengths = [record.length for record in records]
        evaluation_counts.append(result.solver_result.evaluation_count)
        lengths.append(records[-1].length)

        PlotFormat.apply_theme()
        figure, axes = plt.subplots(figsize=(PlotFormat.FIGURE_WIDTH, 3.0))
        axes.step(evaluation_counts, lengths, where="post", color=PlotFormat.COLORS[0])
        axes.set_xlabel("Evaluations")
        axes.set_ylabel("Best-so-far length")
        axes.set_title(Labels.build_config_title(result.config))

        PlotFormat.save(BestSoFarPlot.FILE_NAME, figure)
