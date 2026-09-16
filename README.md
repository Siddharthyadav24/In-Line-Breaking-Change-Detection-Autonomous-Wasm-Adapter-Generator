# Medical Image Diagnosis using Custom CNN

## Project Overview

This project demonstrates a binary chest X-ray classification system for NORMAL vs. PNEUMONIA images using a custom convolutional neural network built with TensorFlow and Keras. It includes data preprocessing, training, evaluation, Grad-CAM explainability, and a Streamlit deployment interface.

## Repository Structure

- `dataset/` - expected Kaggle Chest X-Ray Images dataset split into `train/`, `val/`, and `test/`.
- `notebooks/` - place exploratory notebooks here.
- `src/` - application modules:
  - `data_preprocessing.py` - data loading, augmentation, preprocessing, and sample visualization.
  - `model.py` - custom CNN architecture and compilation logic.
  - `train.py` - training script with callbacks and plots.
  - `evaluate.py` - test evaluation and metrics report generation.
  - `gradcam.py` - Grad-CAM explainability implementation.
  - `utils.py` - plotting, saving, and helper utilities.
- `app.py` - Streamlit application for image upload and explanation.
- `requirements.txt` - Python dependencies.
- `saved_models/` - trained model files and outputs.

## Dataset Placement Instructions

Download the Kaggle Chest X-Ray Images (Pneumonia) dataset manually from Kaggle and place the files in the following structure:

```
medical-image-diagnosis/
  dataset/
    train/
      NORMAL/
      PNEUMONIA/
    val/
      NORMAL/
      PNEUMONIA/
    test/
      NORMAL/
      PNEUMONIA/
```

> Do not use automatic Kaggle downloads. Download from Kaggle directly and extract the dataset into the `dataset/` folder.

## Setup Instructions (Windows PowerShell)

1. Open PowerShell.
2. Navigate to the project folder:

```powershell
cd "C:\Users\qfard\OneDrive\Documents\jocav1\medical-image-diagnosis"
```

3. Create and activate a virtual environment:

```powershell
python -m venv .venv
.\.venv\Scripts\Activate.ps1
```

4. Install dependencies:

```powershell
python -m pip install --upgrade pip
python -m pip install -r requirements.txt
```

## Training Command

```powershell
python -m src.train
```

The script will:
- load the dataset from `dataset/`
- apply data augmentation on training images
- train for up to 30 epochs with early stopping
- save the best model to `saved_models/best_pneumonia_model.h5`
- save the final model to `saved_models/final_pneumonia_model.h5`
- save accuracy/loss plots to `saved_models/training_history/`

## Evaluation Command

```powershell
python src\evaluate.py
```

This script evaluates the best saved model on the untouched test split and saves:
- `saved_models/evaluation_report.json`
- `saved_models/confusion_matrix.png`

## Streamlit Command

```powershell
streamlit run app.py
```

## Model Architecture Summary

The custom CNN uses:
- 4 convolutional blocks with `Conv2D`, `ReLU`, `BatchNormalization`, and `MaxPooling2D`
- `GlobalAveragePooling2D`
- Dense layers with `Dropout`
- Sigmoid output for binary classification
- Adam optimizer and `binary_crossentropy` loss
- metrics: accuracy, precision, recall, AUC

## Results Section Template

After running training and evaluation, summarize the results:

- Training accuracy: `...`
- Validation accuracy: `...`
- Test accuracy: `...`
- Precision: `...`
- Recall (sensitivity): `...`
- F1-score: `...`
- ROC-AUC: `...`
- Confusion matrix: save and inspect `saved_models/confusion_matrix.png`
- Grad-CAM outputs saved to `saved_models/gradcam_outputs/`

## Limitations

- This is an academic prototype and not a medical device.
- Performance depends on dataset quality, balance, and data splits.
- Examples may not generalize to images outside the Kaggle dataset.
- The model does not replace expert clinical judgment.

## Ethical Disclaimer

This application is an academic prototype and must not be used for clinical diagnosis.

## Notes

- Ensure the dataset folder contains `NORMAL` and `PNEUMONIA` subfolders for each split.
- If the model cannot load, train first using `python src\train.py`.
- For uploaded images, only `.png`, `.jpg`, and `.jpeg` files are accepted.
