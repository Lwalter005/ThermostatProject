# ThermostatProject

A JavaFX thermostat simulation for an Operating Systems group project. It uses
DeepFace and a webcam to control who can change the thermostat settings.
Whitelisted and unknown faces are allowed. Blacklisted faces, no visible face,
or a recognition error lock the controls. The temperature simulation continues
while the controls are locked.

## Requirements

- Windows PC with a webcam.
- IntelliJ IDEA and a compatible JDK (Temurin 19 was used for development).
- Python 3.13 with the Windows `py` launcher.
- Internet access for the initial dependency and recognition-model downloads.

## Setup

### 1. Open the project

Clone or download the repository, open it in IntelliJ, and let Gradle finish
syncing. Select the project JDK if prompted. Gradle downloads the JavaFX
dependencies automatically.

### 2. Install the Python dependencies

Open PowerShell in the project root: the folder containing `build.gradle`,
`face_recognition.py`, and `requirements.txt`.

Run these commands one at a time:

```powershell
py -3.13 --version
py -3.13 -m venv .venv
.\.venv\Scripts\python.exe -m pip install --upgrade pip
.\.venv\Scripts\python.exe -m pip install -r requirements.txt
```

### 3. Add face photos

Create `whitelist` and `blacklist` folders in the project root if they are missing.
Add JPG, JPEG, or PNG photos directly to the appropriate folder. Each photo must
contain exactly one face. Restart the application after changing these photos.

### 4. Run the thermostat

Open `ThermostatApplication.java` and click the green Run arrow beside `main()`.
Python and the webcam start automatically. The first launch may take longer
while DeepFace downloads and loads its model. Controls stay locked until
recognition is ready, and the window title shows the access status.

Close the thermostat window to stop the application and webcam.

## AI Disclosure

AI was used to assist in various parts of this project,
mostly as a tool to learn how to connect the python code and java code.
It was also used to learn how to code necessary sections such as the 
facial_recognition.py file because it was roughly unfamiliar territory.
Finally, it was used to add comments to sections of code for clarity.
