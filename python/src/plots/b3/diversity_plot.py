from typing import ClassVar

import matplotlib.pyplot as plt

from data.solution_set import ExperimentResult
from labels import Labels
from plots.plot_format import PlotFormat


class DiversityPlot:
    """
    B3: the population's average edge diversity and unique-cycle count after each
    generation of one run, against evaluations used.
    """

    FILE_NAME: ClassVar[str] = "diversity"

    @staticmethod
    def write(result: ExperimentResult) -> None:
        generation_logs = result.solver_result.generation_logs
        evaluation_counts = [log.evaluation_count for log in generation_logs]

        PlotFormat.apply_theme()
        figure, (diversity_axes, cycle_axes) = plt.subplots(
            2, 1, sharex=True, figsize=(PlotFormat.FIGURE_WIDTH, 4.0)
        )
        diversity_axes.plot(
            evaluation_counts,
            [log.average_edge_diversity for log in generation_logs],
            color=PlotFormat.COLORS[0],
        )
        diversity_axes.set_ylabel("Average edge\ndiversity $D$")
        diversity_axes.set_title(Labels.build_config_title(result.config))

        cycle_axes.plot(
            evaluation_counts,
            [log.unique_cycle_count for log in generation_logs],
            color=PlotFormat.COLORS[1],
        )
        cycle_axes.set_ylabel("Unique cycles")
        cycle_axes.set_xlabel("Evaluations")

        PlotFormat.save(DiversityPlot.FILE_NAME, figure)
