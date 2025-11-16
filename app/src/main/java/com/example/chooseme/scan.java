package com.example.chooseme;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.SurfaceTexture;
import android.hardware.camera2.CameraAccessException;
import android.hardware.camera2.CameraCaptureSession;
import android.hardware.camera2.CameraDevice;
import android.hardware.camera2.CameraManager;
import android.hardware.camera2.CaptureRequest;
import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.util.Log;
import android.view.Surface;
import android.view.TextureView;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import com.example.chooseme.ml.ModelUnquant;
import org.tensorflow.lite.DataType;
import org.tensorflow.lite.support.tensorbuffer.TensorBuffer;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

public class scan extends AppCompatActivity {

    private ImageView imageView;
    private TextView tv;
    private Button findButton;
    private CameraDevice cameraDevice;
    private Handler handler;
    private CameraManager cameraManager;
    private TextureView textureView;
    private ModelUnquant model;
    private Bitmap bitmap;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.scan);
        getPermission();

        // Initialize TensorFlow Lite model
        try {
            model = ModelUnquant.newInstance(this);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        HandlerThread handlerThread = new HandlerThread("videoThread");
        handlerThread.start();
        handler = new Handler(handlerThread.getLooper());

        imageView = findViewById(R.id.imageView);
        tv = findViewById(R.id.tv);
        textureView = findViewById(R.id.textureView);
        findButton = findViewById(R.id.findButton);

        textureView.setSurfaceTextureListener(new TextureView.SurfaceTextureListener() {
            @Override
            public void onSurfaceTextureAvailable(SurfaceTexture surfaceTexture, int width, int height) {
                openCamera();
            }

            @Override
            public void onSurfaceTextureSizeChanged(SurfaceTexture surfaceTexture, int width, int height) {}

            @Override
            public boolean onSurfaceTextureDestroyed(SurfaceTexture surfaceTexture) {
                return false;
            }

            @Override
            public void onSurfaceTextureUpdated(SurfaceTexture surfaceTexture) {
                bitmap = textureView.getBitmap();
                imageView.setImageBitmap(bitmap);
            }
        });

        cameraManager = (CameraManager) getSystemService(Context.CAMERA_SERVICE);

        findButton.setOnClickListener(v -> {
            if (bitmap != null) {
                processImage(bitmap);
            } else {
                Toast.makeText(scan.this, "No image to process", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        model.close();
        if (cameraDevice != null) {
            cameraDevice.close();
        }
    }

    @SuppressLint("MissingPermission")
    private void openCamera() {
        try {
            // Open the camera
            cameraManager.openCamera(cameraManager.getCameraIdList()[0], new CameraDevice.StateCallback() {
                @Override
                public void onOpened(CameraDevice device) {
                    cameraDevice = device;

                    // Create a SurfaceTexture and a Surface from it
                    SurfaceTexture surfaceTexture = textureView.getSurfaceTexture();
                    surfaceTexture.setDefaultBufferSize(textureView.getWidth(), textureView.getHeight());
                    Surface surface = new Surface(surfaceTexture);

                    try {
                        // Create a CaptureRequest.Builder
                        CaptureRequest.Builder captureRequestBuilder = cameraDevice.createCaptureRequest(CameraDevice.TEMPLATE_PREVIEW);
                        captureRequestBuilder.addTarget(surface);

                        // Create a CameraCaptureSession
                        cameraDevice.createCaptureSession(java.util.Collections.singletonList(surface), new CameraCaptureSession.StateCallback() {
                            @Override
                            public void onConfigured(CameraCaptureSession session) {
                                try {
                                    // Set the repeating request
                                    session.setRepeatingRequest(captureRequestBuilder.build(), null, handler);
                                } catch (CameraAccessException e) {
                                    Log.e("CameraError", "Error configuring camera session", e);
                                }
                            }

                            @Override
                            public void onConfigureFailed(CameraCaptureSession session) {
                                Log.e("CameraError", "Camera configuration failed");
                            }
                        }, handler);
                    } catch (CameraAccessException e) {
                        Log.e("CameraError", "Error creating capture request", e);
                    }
                }

                @Override
                public void onDisconnected(CameraDevice device) {
                    device.close();
                    cameraDevice = null;
                }

                @Override
                public void onError(CameraDevice device, int error) {
                    device.close();
                    cameraDevice = null;
                    Log.e("CameraError", "Camera error: " + error);
                }
            }, handler);
        } catch (CameraAccessException e) {
            Log.e("CameraError", "Error accessing camera", e);
        }
    }


    private void processImage(Bitmap bitmap) {
        Toast.makeText(this, "Running detection...", Toast.LENGTH_SHORT).show();

        Bitmap resizedImage = Bitmap.createScaledBitmap(bitmap, 224, 224, true);
        ByteBuffer byteBuffer = convertBitmapToByteBuffer(resizedImage);

        TensorBuffer inputFeature0 = TensorBuffer.createFixedSize(new int[]{1, 224, 224, 3}, DataType.FLOAT32);
        inputFeature0.loadBuffer(byteBuffer);

        ModelUnquant.Outputs outputs = model.process(inputFeature0);
        TensorBuffer outputFeature0 = outputs.getOutputFeature0AsTensorBuffer();

        String[] emotions = {"pizza", "burger", "rice and curry", "briyani", "tea", "bun", "braed", "cake", "momo", "soda", "chocolate", "bbq"};
        float[] probabilities = outputFeature0.getFloatArray();

        runOnUiThread(() -> {
            if (probabilities.length > 0) {
                int maxIndex = 0;
                for (int i = 1; i < probabilities.length; i++) {
                    if (probabilities[i] > probabilities[maxIndex]) {
                        maxIndex = i;
                    }
                }
                String detectedEmotion = emotions[maxIndex];
                tv.setText(detectedEmotion);
            } else {
                tv.setText("No objects detected");
            }
        });
    }

    private ByteBuffer convertBitmapToByteBuffer(Bitmap bitmap) {
        ByteBuffer byteBuffer = ByteBuffer.allocateDirect(4 * 224 * 224 * 3);
        byteBuffer.order(ByteOrder.nativeOrder());
        int[] intValues = new int[224 * 224];
        bitmap.getPixels(intValues, 0, bitmap.getWidth(), 0, 0, bitmap.getWidth(), bitmap.getHeight());

        int pixel = 0;
        for (int i = 0; i < 224; i++) {
            for (int j = 0; j < 224; j++) {
                int val = intValues[pixel++];
                byteBuffer.putFloat(((val >> 16) & 0xFF) * (1f / 255f));
                byteBuffer.putFloat(((val >> 8) & 0xFF) * (1f / 255f));
                byteBuffer.putFloat((val & 0xFF) * (1f / 255f));
            }
        }
        return byteBuffer;
    }

    private void getPermission() {
        if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{android.Manifest.permission.CAMERA}, 101);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 101) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // Permission granted
            } else {
                // Permission denied
            }
        }
    }
}
