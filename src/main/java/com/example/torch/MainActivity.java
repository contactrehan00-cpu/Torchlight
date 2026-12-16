package com.example.torch;

import android.app.Activity;
import android.content.Context;
import android.hardware.camera2.CameraCharacteristics;
import android.hardware.camera2.CameraManager;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

public class MainActivity extends Activity {
    private boolean on = false;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        Button button = new Button(this);
        button.setText("জ্বালান");
        button.setTextSize(32);
        setContentView(button);

        CameraManager camera = (CameraManager) getSystemService(Context.CAMERA_SERVICE);
        button.setOnClickListener(v -> {
            try {
                for (String id : camera.getCameraIdList()) {
                    Boolean flash = camera.getCameraCharacteristics(id)
                            .get(CameraCharacteristics.FLASH_INFO_AVAILABLE);
                    if (flash != null && flash) {
                        camera.setTorchMode(id, !on);
                        on = !on;
                        button.setText(on ? "নিভান" : "জ্বালান");
                        return;
                    }
                }
                Toast.makeText(this, "ফ্ল্যাশ পাওয়া যায়নি", Toast.LENGTH_SHORT).show();
            } catch (Exception e) {
                Toast.makeText(this, "টর্চ চালু করা যায়নি", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
