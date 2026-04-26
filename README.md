Pneumonia Disease Detection System

A simple desktop application that looks at chest X-ray images and detects signs of pneumonia. 

ABOUT THE PROJECT
This project is an easy-to-use tool for checking chest X-rays. Instead of just writing background code, this project includes a full desktop interface so anyone can upload an X-ray image and get an instant result. 

WORKING
This project is split into two main parts that talk to each other safely:
1. The Brain (Python): We use a deep learning model (ResNet-18 built with PyTorch) that has been trained on thousands of medical images to recognize what pneumonia looks like. 
2. The Desktop App (Java): We built the actual application screen using Java. This is what the user clicks and interacts with.
3. The Bridge: To connect the two, the Java app safely passes the image to the Python brain using "ProcessBuilder". This specific bridge is designed to be completely crash-proof. It makes sure the deep learning process opens, does its job, and closes securely without eating up the computer's memory or causing RAM leaks.

PROJECT STRUCTURE
backend/: Contains the Python code and the trained model file ("pneumonia_resnet18.pth").
app/: Contains the Java code for the desktop screen and the bridge.
requirements.txt: A simple list of the Python tools needed to run the brain.

RUNNING IT LOCALLY

Step 1
1. Make sure you have Python installed on your computer.
2. Open your terminal or command prompt and install the required tools by running:
   pip install -r requirements.txt

Step 2
1. Open the project in VS Code.
2. Compile and run the "PneumoniaApp.java" file inside the "app/" folder.
3. Once the desktop window opens, click "Upload", pick a chest X-ray image, and the app will tell you the result.