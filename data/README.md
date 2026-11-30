# Research data

The project plans to use approximately 2,500 anonymized Vietnamese text
conversations and 50–100 audio test samples. The dataset is not included.

When adding data, use synthetic or properly consented and anonymized samples.
Do not commit real phone numbers, account details, recordings, or other
personally identifiable information. Keep dataset splits separate to prevent
training/test leakage.

- `raw/`: immutable source data; never commit private or licensed material.
- `processed/`: generated, sanitized data prepared for model training.
