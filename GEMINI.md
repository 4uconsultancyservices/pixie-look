# AI Development & FaceFocus Integration

This file serves as the central hub for the AI-driven "FaceFocus" feature. It tracks architectural decisions, current implementation status, and the roadmap for AI enhancements.

## 🛠 Technical Overview

- **Core Engine:** ONNX Runtime for Android.
- **Model:** YOLOv8 Head Detection (`.onnx`).
- **Input Dimensions:** 640x640 (Normalized to RGB FloatBuffer).
- **Processing Logic:** 
    1. AI detects the largest head in the frame.
    2. Coordinates are smoothed via Exponential Smoothing.
    3. A "Virtual Camera" window is calculated using PID controllers for cinematic tracking.
    4. The result is a dynamic crop window [left, top, right, bottom].
- **UI Architecture:** Targeted for 16:9 Landscape Tablet resolution.

## 📊 Current Status (as of May 25, 2026)

- [x] **Research Phase:** Initial codebase analysis complete.
- [x] **Architecture Mapping:** Identified core AI classes (`FaceFocusProcessor`, `YoloInference`, `VirtualCamera`).
- [x] **Project Cleanup:** Removed legacy UI, fragments, and unused libraries (`tw.com.a_i_t`, `com.bric`, `com.javax`).
- [x] **Environment Setup:** Locked orientation to `landscape` for 16:9 tablet support.
- [x] **Splash Screen Implementation:** Created `SplashActivity` with fade-in and slide-up animations.
- [x] **Main Screen Design:** Implemented a modern, magical UI with the galaxy background, glowing preview frame, and "pixie LOOK" branding.
- [x] **Theme & Settings:** Created a unified "Magical" theme with deep space colors and a custom Settings dialog for AI sensitivity and camera source selection.
- [x] **Style Selection Screen:** Implemented "Your Style" selection screen with interactive cards and gender-specific styling.
- [x] **Hair Length & Type Screens:** Added "Your Hair Length" and "Your Hair Type" screens with matching UI/UX and flow.
- [x] **Age Selection Screen:** Implemented "Your Age" screen with unique staggered glowing buttons and gradient borders.
- [x] **Camera Switching:** Implemented Front/Back camera toggle using CameraX in `MainActivity`.
- [x] **AI Frame Processing:** Integrated `ImageAnalysis` to feed frames into `FaceFocusProcessor` and apply dynamic "Virtual Camera" cropping to the preview.
- [ ] **USB Webcam Support:** CameraX handles standard USB cameras; need to verify if specialized library (like `libuvc`) is required for specific USB hardware.

- [ ] **Camera Integration:** Need to implement external (RTSP) stream feeding into the `TextureView`.

## 🚀 Active Task / Where I Left Off

1.  **Full Flow Complete:** Splash -> Style -> Hair Length -> Hair Type -> Age -> Tracking.
2.  **Camera Logic:** Front/Back switching is implemented.
3.  **To Do:** Finalize the AI frame processing logic (converting `ImageProxy` to `Bitmap` for `FaceFocusProcessor`).







## 📝 Developer Notes & Conventions

- **Precision:** Prioritize PID tuning (`VirtualCamera.java`) for smooth motion over aggressive snapping.
- **Resources:** Model assets are in `app/src/main/assets`.
- **UI/UX:** Focus on 16:9 landscape aspect ratio. Use high-resolution assets for tablet screens.
- **Latency:** Inference should ideally run in < 50ms to maintain 20+ FPS tracking.
