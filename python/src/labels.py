from typing import ClassVar

from data.solution_set import GeneticAlgorithmConfig


class Labels:
    """The names tables and plots show for runs, so both agree."""

    VARIANT_NAMES: ClassVar[dict[str, str]] = {
        "PLAIN": "Plain GA",
        "DIVERSITY_CONTROLLED": "Diversity-controlled GA",
        "MEMETIC": "Memetic GA",
    }

    @staticmethod
    def build_config_title(config: GeneticAlgorithmConfig) -> str:
        """The run's parameters as a title line; e.g. "Plain GA, μ = 30, pm = 0.10, seed 0"."""
        return (
            f"{Labels.VARIANT_NAMES[config.variant]}, "
            f"$\\mu$ = {config.population_size}, "
            f"$p_m$ = {config.mutation_probability:.2f}, "
            f"seed {config.seed}"
        )
