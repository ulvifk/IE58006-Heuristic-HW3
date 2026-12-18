from data.solution_set_parser import SolutionSetParser
from plots.b3.best_so_far_plot import BestSoFarPlot
from plots.b3.diversity_plot import DiversityPlot
from plots.b3.final_tour_plot import FinalTourPlot
from plots.c2_c3.mean_best_so_far_plot import MeanBestSoFarPlot

EXPERIMENTS_DIRECTORY = "../experiments"

baseline = SolutionSetParser.from_glob(f"{EXPERIMENTS_DIRECTORY}/baseline/*.json")
BestSoFarPlot.write(baseline.results[0])
DiversityPlot.write(baseline.results[0])
FinalTourPlot.write(baseline.results[0])

MeanBestSoFarPlot.write(
    SolutionSetParser.from_glob(
        f"{EXPERIMENTS_DIRECTORY}/c2_c3_variant_comparison/*.json"
    )
)
