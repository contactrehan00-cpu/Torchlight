package com.example.torch;

import android.app.Activity;
import android.content.Context;
import android.hardware.camera2.CameraCharacteristics;
import android.hardware.camera2.CameraManager;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private boolean on = false;
    private CameraManager camera;
    private String flashId;
    private int maxLevel = 1;
    private SeekBar slider;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        camera = (CameraManager) getSystemService(Context.CAMERA_SERVICE);
        try {
            for (String id : camera.getCameraIdList()) {
                CameraCharacteristics info = camera.getCameraCharacteristics(id);
                Boolean flash = info.get(CameraCharacteristics.FLASH_INFO_AVAILABLE);
                if (flash != null && flash) {
                    flashId = id;
                    if (Build.VERSION.SDK_INT >= 33) {
                        Integer max = info.get(CameraCharacteristics.FLASH_INFO_STRENGTH_MAXIMUM_LEVEL);
                        if (max != null) maxLevel = max;
                    }
                    break;
                }
            }
        } catch (Exception e) {
            flashId = null;
        }

        LinearLayout screen = new LinearLayout(this);
        screen.setOrientation(LinearLayout.VERTICAL);
        screen.setGravity(Gravity.CENTER);
        screen.setPadding(60, 60, 60, 60);

        Button button = new Button(this);
        button.setText("ON");
        button.setTextSize(32);
        screen.addView(button);

        TextView label = new TextView(this);
        label.setGravity(Gravity.CENTER);
        label.setPadding(0, 80, 0, 30);
        label.setText(maxLevel > 1 ? "Brightness" : "Brightness control is not supported on this phone");
        screen.addView(label);

        slider = new SeekBar(this);
        slider.setMax(maxLevel - 1);
        slider.setProgress(maxLevel - 1);
        if (maxLevel > 1) {
            screen.addView(slider, new LinearLayout.LayoutParams(-1, -2));
        }
        setContentView(screen);

        button.setOnClickListener(v -> {
            on = !on;
            apply();
            button.setText(on ? "OFF" : "ON");
        });

        slider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int value, boolean fromUser) {
                if (on) apply();
            }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) {}
        });
    }

    private void apply() {
        try {
            if (on && maxLevel > 1 && Build.VERSION.SDK_INT >= 33) {
                camera.turnOnTorchWithStrengthLevel(flashId, slider.getProgress() + 1);
            } else {
                camera.setTorchMode(flashId, on);
            }
        } catch (Exception e) {
            Toast.makeText(this, "Could not control torch", Toast.LENGTH_SHORT).show();
        }
    }
}
