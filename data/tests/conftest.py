import pytest

from lakehouse.session import spark as creer


@pytest.fixture(scope="session")
def spark():
    s = creer("tests")
    yield s
    s.stop()
