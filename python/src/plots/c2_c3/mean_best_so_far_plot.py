from statistics import mean
from typing import ClassVar

import matplotlib.pyplot as plt
import pandas as pd
import seaborn as sns

from data.run_statistics import RunStatistics
from data.solution_set import SolutionSet
from labels import Labels
from plots.plot_format import PlotFormat


class MeanBestSoFarPlot:
    """
    C3: per GA variant, the best-so-far length averaged over its seeds at common
    checkpoints, 500, 1,000, ..., 12,000 evaluations.
    """

    CHECKPOINT_STEP: ClassVar[int] = 500
    FILE_NAME: ClassVar[str] = "c2_c3_mean_best_so_far"

    @staticmethod
    def write(solution_set: SolutionSet) -> None:
        budget = solution_set.results[0].config.evaluation_budget
        checkpoints = range(
            MeanBestSoFarPlot.CHECKPOINT_STEP,
            budget + 1,
            MeanBestSoFarPlot.CHECKPOINT_STEP,
        )

        rows = []
        for variant, variant_name in Labels.VARIANT_NAMES.items():
            results = []
            for result in solution_set.results:
                if result.config.variant == variant:
                    results.append(result)

            for checkpoint in checkpoints:
                rows.append(
                    {
                        "Evaluations": checkpoint,
                        "Mean best-so-far length": mean(
                            RunStatistics.get_best_so_far_at(result, checkpoint)
                            for result in results
                        ),
                        "Variant": variant_name,
                    }
                )

        config = solution_set.results[0].config
        PlotFormat.apply_theme()
        figure, axes = plt.subplots(figsize=(PlotFormat.FIGURE_WIDTH, 3.5))
        sns.lineplot(
            data=pd.DataFrame(rows),
            x="Evaluations",
            y="Mean best-so-far length",
            hue="Variant",
            marker="o",
            ax=axes,
        )
        axes.legend(title=None)
        axes.set_title(
            f"$\\mu$ = {config.population_size}, "
            f"$p_m$ = {config.mutation_probability:.2f}, "
            f"mean over seeds 10–19"
        )

        PlotFormat.save(MeanBestSoFarPlot.FILE_NAME, figure)
