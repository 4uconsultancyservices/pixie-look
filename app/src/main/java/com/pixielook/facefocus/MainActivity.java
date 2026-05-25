package com.pixielook.facefocus;

import android.Manifest;
import android.app.AlertDialog;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Matrix;
import android.graphics.RectF;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.TextureView;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ImageAnalysis;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.common.util.concurrent.ListenableFuture;
import com.pixielook.facefocus.core.FaceFocusProcessor;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

public class MainActivity extends AppCompatActivity {

    private static final int PERMISSION_REQUEST_CODE = 10;
    private FaceFocusProcessor processor;
    private PreviewView previewView;
    private TextView statusText;
    private ImageButton btnSettings;
    private ImageButton btnSwitchCamera;

    private float aiSensitivity = 0.5f;
    private String rtspUrl = "";
    private ExecutorService cameraExecutor;
    
    private int lensFacing = CameraSelector.LENS_FACING_FRONT;
    private ProcessCameraProvider cameraProvider;
    private final AtomicBoolean isProcessing = new AtomicBoolean(false);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        previewView = findViewById(R.id.camera_preview_view);
        statusText = findViewById(R.id.status_text);
        btnSettings = findViewById(R.id.btn_settings);
        btnSwitchCamera = findViewById(R.id.btn_switch_camera);

        processor = new FaceFocusProcessor(this, "head_nano.onnx");
        cameraExecutor = Executors.newSingleThreadExecutor();

        if (allPermissionsGranted()) {
            setupCamera();
        } else {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CAMERA}, PERMISSION_REQUEST_CODE);
        }

        setupButtons();
    }

    private boolean allPermissionsGranted() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (allPermissionsGranted()) {
                setupCamera();
            } else {
                Toast.makeText(this, "Permissions not granted by the user.", Toast.LENGTH_SHORT).show();
                finish();
            }
        }
    }

    private void setupButtons() {
        btnSettings.setOnClickListener(v -> showSettingsDialog());
        btnSwitchCamera.setOnClickListener(v -> toggleCamera());
    }

    private void toggleCamera() {
        if (cameraProvider == null) return;
        
        lensFacing = (lensFacing == CameraSelector.LENS_FACING_FRONT) ? 
                     CameraSelector.LENS_FACING_BACK : CameraSelector.LENS_FACING_FRONT;
        
        try {
            bindCameraUseCases();
        } catch (Exception e) {
            Toast.makeText(this, "Camera not available", Toast.LENGTH_SHORT).show();
        }
    }

    private void setupCamera() {
        ListenableFuture<ProcessCameraProvider> cameraProviderFuture = ProcessCameraProvider.getInstance(this);
        cameraProviderFuture.addListener(() -> {
            try {
                cameraProvider = cameraProviderFuture.get();
                bindCameraUseCases();
            } catch (ExecutionException | InterruptedException e) {
                Log.e("MainActivity", "Camera provider init failed", e);
            }
        }, ContextCompat.getMainExecutor(this));
    }

    private void bindCameraUseCases() {
        if (cameraProvider == null) return;

        Preview preview = new Preview.Builder().build();
        preview.setSurfaceProvider(previewView.getSurfaceProvider());

        ImageAnalysis imageAnalysis = new ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .build();

        imageAnalysis.setAnalyzer(cameraExecutor, image -> {
            if (isProcessing.get()) {
                image.close();
                return;
            }

            runOnUiThread(() -> {
                Bitmap bitmap = previewView.getBitmap();
                if (bitmap != null) {
                    isProcessing.set(true);
                    cameraExecutor.execute(() -> {
                        try {
                            processor.processFrame(bitmap);
                            RectF crop = processor.getCropRect(16.0 / 9.0);
                            runOnUiThread(() -> applyFaceFocus(crop));
                        } finally {
                            isProcessing.set(false);
                        }
                    });
                }
            });
            image.close();
        });

        CameraSelector cameraSelector = new CameraSelector.Builder()
                .requireLensFacing(lensFacing)
                .build();

        try {
            cameraProvider.unbindAll();
            cameraProvider.bindToLifecycle(this, cameraSelector, preview, imageAnalysis);
            statusText.setText(lensFacing == CameraSelector.LENS_FACING_FRONT ? "Front Camera Active" : "Back Camera Active");
        } catch (Exception e) {
            Log.e("MainActivity", "Use case binding failed", e);
        }
    }

    private void applyFaceFocus(RectF crop) {
        if (previewView.getChildCount() == 0) return;
        View view = previewView.getChildAt(0);
        if (view instanceof TextureView) {
            TextureView textureView = (TextureView) view;
            
            Matrix matrix = new Matrix();
            float width = textureView.getWidth();
            float height = textureView.getHeight();

            if (width == 0 || height == 0) return;

            float scaleX = 1.0f / Math.max(0.1f, (crop.right - crop.left));
            float scaleY = 1.0f / Math.max(0.1f, (crop.bottom - crop.top));
            
            matrix.postScale(scaleX, scaleY);
            matrix.postTranslate(-crop.left * width * scaleX, -crop.top * height * scaleY);
            
            textureView.setTransform(matrix);
            statusText.setText(R.string.status_tracking);
        }
    }

    private void showSettingsDialog() {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_settings, null);
        SeekBar seekSensitivity = dialogView.findViewById(R.id.seek_sensitivity);
        EditText editRtspUrl = dialogView.findViewById(R.id.edit_rtsp_url);
        Button btnSave = dialogView.findViewById(R.id.btn_save_settings);

        seekSensitivity.setProgress((int) (aiSensitivity * 100));
        editRtspUrl.setText(rtspUrl);

        AlertDialog dialog = new AlertDialog.Builder(this, R.style.SettingsDialogTheme)
                .setView(dialogView)
                .create();

        btnSave.setOnClickListener(v -> {
            aiSensitivity = seekSensitivity.getProgress() / 100f;
            rtspUrl = editRtspUrl.getText().toString();
            dialog.dismiss();
            Toast.makeText(this, "Settings Saved", Toast.LENGTH_SHORT).show();
        });

        dialog.show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        cameraExecutor.shutdown();
        if (processor != null) {
            processor.close();
        }
    }
}
