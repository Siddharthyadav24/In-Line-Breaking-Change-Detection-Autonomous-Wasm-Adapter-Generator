import os

import streamlit as st
from PIL import Image
from tensorflow.keras.models import load_model

from src.data_preprocessing import preprocess_image
from src.gradcam import generate_gradcam_outputs

MODEL_PATH = os.path.join(os.path.dirname(__file__), "saved_models", "best_pneumonia_model.h5")


def load_trained_model():
    if not os.path.exists(MODEL_PATH):
        st.error("Could not load the trained model. Please train the model first and ensure saved_models/best_pneumonia_model.h5 exists.")
        st.stop()

    try:
        return load_model(MODEL_PATH)
    except Exception:
        st.error("Failed to load the model file. Please retrain the model or check that the file is a valid Keras .h5 model.")
        st.stop()


def main():
    st.set_page_config(page_title="Medical Image Diagnosis", layout="centered")
    st.title("Medical Image Diagnosis using Custom CNN")
    st.write(
        "Upload a chest X-ray image to classify it as NORMAL or PNEUMONIA. "
        "This application is an academic prototype and must not be used for clinical diagnosis."
    )

    uploaded_file = st.file_uploader("Upload a chest X-ray image", type=["png", "jpg", "jpeg"])

    if uploaded_file is not None:
        try:
            image = Image.open(uploaded_file)
        except Exception:
            st.error("Invalid image file. Please upload a valid PNG or JPEG image.")
            return

        st.image(image, caption="Uploaded X-ray image", width="stretch")
        model = load_trained_model()

        image_array = preprocess_image(image)
        prediction = model.predict(image_array)[0][0]
        confidence = float(prediction if prediction > 0.5 else 1 - prediction)
        predicted_label = "PNEUMONIA" if prediction > 0.5 else "NORMAL"

        st.markdown(f"**Predicted Class:** {predicted_label}")
        st.markdown(f"**Confidence:** {confidence * 100:.2f}%")

        if hasattr(uploaded_file, "seek"):
            uploaded_file.seek(0)
        gradcam_output = generate_gradcam_outputs(uploaded_file, output_prefix="streamlit")
        st.image(gradcam_output["superimposed"], caption="Grad-CAM overlay", width="stretch")
    else:
        st.info("Upload a chest X-ray image to see the classification and Grad-CAM visualization.")


if __name__ == "__main__":
    main()
