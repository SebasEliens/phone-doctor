# analysis

uv-managed Python project (Python 3.13). Never use pip, venv or conda directly.

```sh
uv sync                       # create/update .venv from uv.lock
uv run pytest                 # tests
uv run ruff check . && uv run ruff format --check .
uv run jupyter lab            # notebooks
uv add <pkg>                  # add a dependency (updates pyproject.toml and uv.lock)
```

- Reusable code goes in `src/phonedoctor_analysis/`, not in notebooks. Notebooks import it.
- Synthetic generators take an explicit `numpy.random.Generator` (fixed seed) and return the ground truth with the data.
- Estimator prototypes here are the reference for the Kotlin ports in `core/estimation`; share fixtures and expected values.
- Never commit real device logs (`data/raw/` is gitignored). Clear notebook outputs that contain personal data.
- TensorFlow/LiteRT dependencies get added when the first model is trained (after the horizon in `docs/roadmap.md`), in their own dependency group.
