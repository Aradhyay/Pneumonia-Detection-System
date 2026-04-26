# import streamlit as st
# import torch
# import torch.nn as nn
# from torchvision import models, transforms
# from PIL import Image

# # 1. Page Config
# st.set_page_config(page_title="Pneumonia Detector", page_icon="🩺")
# st.title("🩺 AI Pneumonia Detector")
# st.write("Upload a Chest X-Ray to get an instant diagnosis.")

# # 2. Load the Model (Cached so it doesn't reload every time)
# @st.cache_resource
# def load_model():
#     device = torch.device('cpu') # Use CPU for the website (easier setup)
#     model = models.resnet18(weights=None)
#     model.fc = nn.Linear(model.fc.in_features, 2)
    
#     # LOAD YOUR SAVED MODEL HERE
#     model.load_state_dict(torch.load('pneumonia_resnet18.pth', map_location=device))
#     model.eval()
#     return model

# model = load_model()

# # 3. Image Preprocessing
# transform = transforms.Compose([
#     transforms.Resize((224, 224)),
#     transforms.ToTensor(),
#     transforms.Normalize([0.485, 0.456, 0.406], [0.229, 0.224, 0.225])
# ])

# # 4. The "Upload" Button
# uploaded_file = st.file_uploader("Choose an X-ray...", type=["jpg", "png", "jpeg"])

# if uploaded_file is not None:
#     # Display Image
#     image = Image.open(uploaded_file).convert('RGB')
#     st.image(image, caption='Uploaded X-Ray', use_container_width=True)
    
#     # Predict Button
#     if st.button('Analyze Image'):
#         with st.spinner('Analyzing...'):
#             img_tensor = transform(image).unsqueeze(0) # Add batch dimension
#             output = model(img_tensor)
#             probabilities = torch.nn.functional.softmax(output, dim=1)[0] * 100
#             _, predicted = torch.max(output, 1)
            
#             # Show Result
#             class_names = ['NORMAL', 'PNEUMONIA']
#             result = class_names[predicted.item()]
#             confidence = probabilities[predicted.item()].item()
            
#             if result == 'PNEUMONIA':
#                 st.error(f"⚠️ **PNEUMONIA DETECTED** ({confidence:.1f}% Confidence)")
#             else:
#                 st.success(f"✅ **NORMAL** ({confidence:.1f}% Confidence)")