from data.solution_set_parser import SolutionSetParser
from tables.b3.baseline_summary_table import BaselineSummaryTable
from tables.b3.final_best_tour import FinalBestTour
from tables.b3.first_generations_table import FirstGenerationsTable
from tables.c1.mean_best_grid_table import MeanBestGridTable
from tables.c1.parameter_tuning_table import ParameterTuningTable
from tables.c2_c3.variant_comparison_table import VariantComparisonTable

EXPERIMENTS_DIRECTORY = "../experiments"

baseline = SolutionSetParser.from_glob(f"{EXPERIMENTS_DIRECTORY}/baseline/*.json")
BaselineSummaryTable.write(baseline.results[0])
FirstGenerationsTable.write(baseline.results[0])
FinalBestTour.write(baseline.results[0])

parameter_tuning = SolutionSetParser.from_glob(
    f"{EXPERIMENTS_DIRECTORY}/c1_parameter_tuning/*.json"
)
variant_comparison = SolutionSetParser.from_glob(
    f"{EXPERIMENTS_DIRECTORY}/c2_c3_variant_comparison/*.json"
)
# the C2 and C3 runs use the setting C1 selected
MeanBestGridTable.write(parameter_tuning, variant_comparison.results[0].config)
ParameterTuningTable.write(parameter_tuning)
VariantComparisonTable.write(variant_comparison)
