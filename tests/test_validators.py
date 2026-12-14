import sys
import unittest
from pathlib import Path
sys.path.insert(0, str(Path(__file__).resolve().parents[1] / "python_version"))
from validators import validate_game, validate_cost, validate_transition

class ValidatorTests(unittest.TestCase):
    def test_games(self):
        self.assertEqual(validate_game("Minecraft"), "Minecraft")
        self.assertEqual(validate_game("Terraria"), "Terraria")
        with self.assertRaises(ValueError): validate_game("Other")
    def test_cost(self):
        self.assertEqual(validate_cost("12,5"), 12.5)
        with self.assertRaises(ValueError): validate_cost("-1")
    def test_status(self):
        validate_transition("Новый", "На анализе")
        with self.assertRaises(ValueError): validate_transition("Новый", "Завершён")
        with self.assertRaises(ValueError): validate_transition("Завершён", "В разработке")

if __name__ == "__main__":
    unittest.main()
