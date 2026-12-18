from typing import ClassVar

import pandas as pd

from data.run_statistics import RunStatistics
from data.solution_set import SolutionSet
from labels import Labels
from tables.table_format import TableFormat


class VariantComparisonTable:
    """C2 and C3: one row per GA variant with the Part C statistics over its seeds, children and 2-opt scans."""

    FILE_NAME: ClassVar[str] = "c2_c3_variant_comparison"

    @staticmethod
    def write(solution_set: SolutionSet) -> None:
        rows = []
        for variant, variant_name in Labels.VARIANT_NAMES.items():
            results = []
            for result in solution_set.results:
                if result.config.variant == variant:
                    results.append(result)
            statistics = RunStatistics.get_group_statistics(results)

            rows.append(
                {
                    "Variant": variant_name,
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
                    "Children": TableFormat.format_count(
                        statistics.mean_offspring_count
                    ),
                    TableFormat.stack_header(
                        "2-opt", "scans"
                    ): TableFormat.format_count(
                        statistics.mean_local_search_scan_count
                    ),
                }
            )

        TableFormat.write(VariantComparisonTable.FILE_NAME, pd.DataFrame(rows))
