from contextlib import redirect_stdout
from pathlib import Path
import sys
import time

import cv2
with redirect_stdout(sys.stderr):
    from deepface import DeepFace

BASE = Path(__file__).resolve().parent
MODEL = "Facenet512"
FOLDERS = {"BLACKLISTED": BASE / "blacklist", "WHITELISTED": BASE / "whitelist"}
PHOTOS = {}
READY = set()


def report(status):
    print(status, flush=True)  # Java reads these lines.


def detect_faces(image):
    with redirect_stdout(sys.stderr):
        return DeepFace.extract_faces(image, detector_backend="opencv", enforce_detection=True)


def matches(image, folder):
    if not PHOTOS[folder]:
        return False
    with redirect_stdout(sys.stderr):
        results = DeepFace.find(
            img_path=image, db_path=str(folder), model_name=MODEL,
            detector_backend="opencv", distance_metric="cosine",
            enforce_detection=True, silent=True, return_type="dict",
            refresh_database=folder not in READY,
        )
    READY.add(folder)
    return any(results)  # A match for ANY detected face counts.


def recognize(frame):
    try:
        if not detect_faces(frame):
            return "NO_FACE"
    except ValueError as error:
        if "face could not be detected" in str(error).lower():
            return "NO_FACE"
        raise  # Other failures must not become UNKNOWN and grant access.

    for status, folder in FOLDERS.items():  # Blacklist is checked first.
        if matches(frame, folder):
            return status
    return "UNKNOWN"


def main():
    camera = None
    report("STARTING")
    try:
        for folder in FOLDERS.values():
            folder.mkdir(exist_ok=True)
            PHOTOS[folder] = [p for p in folder.iterdir()
                             if p.is_file() and p.suffix.lower() in {".jpg", ".jpeg", ".png"}]
            for photo in PHOTOS[folder]:
                if len(detect_faces(str(photo))) != 1:
                    raise ValueError(f"Reference photo must show exactly one face: {photo}")
            if PHOTOS[folder]:
                matches(str(PHOTOS[folder][0]), folder)  # Prepare model/cache before opening camera.

        camera = cv2.VideoCapture(0)  # Change 0 to 1 if needed.
        if not camera.isOpened():
            raise RuntimeError("Could not open the webcam")

        blocked_until = 0.0
        while True:
            ok, frame = camera.read()
            if not ok:
                raise RuntimeError("Could not read the webcam")

            status = recognize(frame)
            now = time.monotonic()
            if status == "BLACKLISTED":
                blocked_until = now + 3
            elif status in {"WHITELISTED", "UNKNOWN"} and now < blocked_until:
                status = "BLACKLISTED"  # Brief hold after the last blacklist match.

            report(status)
            time.sleep(1)  # Processing time is additional to this delay.

    except KeyboardInterrupt:
        pass
    except Exception as error:
        print(f"Recognition error: {error}", file=sys.stderr)
        report("ERROR")
    finally:
        if camera is not None:
            camera.release()
        report("STOPPED")


if __name__ == "__main__":
    main()
