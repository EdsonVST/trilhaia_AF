import os
import tempfile

os.environ["MODELO_PATH"] = os.path.join(tempfile.mkdtemp(), "modelo.joblib")

import modelo  # noqa: E402


def test_acuracia_minima():
    assert modelo.treinar(2000) > 0.8


def test_perfis_extremos():
    modelo.treinar(2000)
    assert modelo.classificar(1, 0, 0, 0)["nivel"] == "INICIANTE"
    assert modelo.classificar(10, 15, 20, 40)["nivel"] == "AVANCADO"
