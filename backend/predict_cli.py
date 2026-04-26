import sys
import torch
import torch.nn as nn
from torchvision import models, transforms
from PIL import Image

def load_model():
    model = models.resnet18(weights=None)
    model.fc = nn.Linear(model.fc.in_features, 2)
    model.load_state_dict(torch.load('pneumonia_resnet18.pth', map_location='cpu'))
    model.eval()
    return model

if len(sys.argv) < 2:
    print("ERROR: No image path provided")
    sys.exit(1)

image_path = sys.argv[1]

try:
    model = load_model()
    
    transform = transforms.Compose([
        transforms.Resize((224, 224)),
        transforms.ToTensor(),
        transforms.Normalize([0.485, 0.456, 0.406], [0.229, 0.224, 0.225])
    ])
    
    image = Image.open(image_path).convert('RGB')
    img_tensor = transform(image).unsqueeze(0) # type: ignore
    
    with torch.no_grad():
        output = model(img_tensor)
        probabilities = torch.nn.functional.softmax(output, dim=1)[0] * 100
        _, predicted = torch.max(output, 1)
        
    result = "PNEUMONIA" if predicted.item() == 1 else "NORMAL"
    confidence = probabilities[predicted.item()].item() # type: ignore
    
    print(f"{result}|{confidence:.2f}")

except Exception as e:
    print(f"Error: {e}")