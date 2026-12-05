import pytest


@pytest.fixture(scope="session", autouse=True)
def environnement(tmp_path_factory):
    import os
    d = tmp_path_factory.mktemp("scoring")
    os.environ["SCORING_DB_URL"] = f"sqlite:///{d / 'scores.db'}"
    os.environ["MLFLOW_TRACKING_URI"] = f"file:{d / 'mlruns'}"
    return d
