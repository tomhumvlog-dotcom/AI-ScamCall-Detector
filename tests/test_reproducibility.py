import random
import unittest

import numpy as np
import torch

from scamcall_training import DEFAULT_SEED, seed_everything


class ReproducibilityTests(unittest.TestCase):
    def test_seed_resets_python_numpy_and_torch_generators(self):
        seed_everything(DEFAULT_SEED)
        first = (random.random(), np.random.rand(), torch.rand(1).item())

        seed_everything(DEFAULT_SEED)
        second = (random.random(), np.random.rand(), torch.rand(1).item())

        self.assertEqual(first, second)

    def test_enables_deterministic_torch_algorithms(self):
        seed_everything(DEFAULT_SEED)

        self.assertTrue(torch.are_deterministic_algorithms_enabled())

    def test_rejects_seed_outside_numpy_seed_range(self):
        with self.assertRaises(ValueError):
            seed_everything(2**32)

    def test_rejects_boolean_seed(self):
        with self.assertRaises(TypeError):
            seed_everything(True)


if __name__ == "__main__":
    unittest.main()
