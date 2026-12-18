import glob
import json
from typing import Any

from data.solution_set import (
    BestSoFarRecord,
    City,
    DistanceMatrix,
    ExperimentResult,
    GenerationLog,
    GeneticAlgorithmConfig,
    ProblemData,
    Solution,
    SolutionSet,
    SolverResult,
    Tour,
)


class SolutionSetParser:
    @staticmethod
    def from_glob(pattern: str) -> SolutionSet:
        """
        Reads every run file matching a glob pattern, ordered by path; e.g.
        "../experiments/c1_parameter_tuning/*.json".
        """
        results = []
        for path in sorted(glob.glob(pattern)):
            with open(path) as file:
                results.append(
                    SolutionSetParser._parse_experiment_result(json.load(file))
                )

        return SolutionSet(results=tuple(results))

    @staticmethod
    def _parse_experiment_result(raw: dict[str, Any]) -> ExperimentResult:
        return ExperimentResult(
            problem_data=SolutionSetParser._parse_problem_data(raw["problem_data"]),
            config=GeneticAlgorithmConfig(**raw["config"]),
            solver_result=SolutionSetParser._parse_solver_result(raw["solver_result"]),
        )

    @staticmethod
    def _parse_problem_data(raw: dict[str, Any]) -> ProblemData:
        distances = tuple(tuple(row) for row in raw["distance_matrix"]["distances"])

        return ProblemData(
            cities=tuple(City(**raw_city) for raw_city in raw["cities"]),
            distance_matrix=DistanceMatrix(distances=distances),
        )

    @staticmethod
    def _parse_solver_result(raw: dict[str, Any]) -> SolverResult:
        return SolverResult(
            best_solution=SolutionSetParser._parse_solution(raw["best_solution"]),
            final_population=tuple(
                SolutionSetParser._parse_solution(raw_solution)
                for raw_solution in raw["final_population"]
            ),
            generation_logs=tuple(
                GenerationLog(**raw_log) for raw_log in raw["generation_logs"]
            ),
            best_so_far_records=tuple(
                BestSoFarRecord(**raw_record)
                for raw_record in raw["best_so_far_records"]
            ),
            evaluation_count=raw["evaluation_count"],
            offspring_count=raw["offspring_count"],
            local_search_scan_count=raw["local_search_scan_count"],
            runtime_seconds=raw["runtime_seconds"],
        )

    @staticmethod
    def _parse_solution(raw: dict[str, Any]) -> Solution:
        return Solution(
            tour=Tour(city_ids=tuple(raw["tour"]["city_ids"])),
            cost=raw["cost"],
        )
