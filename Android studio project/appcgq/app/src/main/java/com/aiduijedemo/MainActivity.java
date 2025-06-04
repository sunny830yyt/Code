package com.aiduijedemo;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import org.json.JSONException;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;


public class MainActivity extends Activity implements SensorEventListener {

    private TextView tv_light;
    private SensorManager mSensroMgr;

    Sensor stepCounter;

    float mSteps = 0;
    private AdvancedShakeDetector mShakeDetector;
    private TextView stepCountTextView,yao;
    private static final String[] ACTIVITY_RECOGNITION_PERMISSION = {Manifest.permission.ACTIVITY_RECOGNITION};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        tv_light = (TextView) findViewById(R.id.tv_light);
        yao = (TextView) findViewById(R.id.yao);
        mSensroMgr = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            int get = ContextCompat.checkSelfPermission(this, ACTIVITY_RECOGNITION_PERMISSION[0]);
            if (get != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, ACTIVITY_RECOGNITION_PERMISSION, 321);
            }
        }
        mShakeDetector = new AdvancedShakeDetector();
        stepCountTextView = findViewById(R.id.stepCountTextView);
        stepCounter = mSensroMgr.getDefaultSensor(Sensor.TYPE_STEP_COUNTER);
        if(stepCounter != null){
            mSensroMgr.registerListener(this,stepCounter,1000000);
        }
        mShakeDetector.setOnShakeListener(new AdvancedShakeDetector.OnShakeListener() {
            @Override
            public void onShake() {
                runOnUiThread(() -> {
                    yao.setText("摇一摇成功");
                    Toast.makeText(MainActivity.this,
                            "摇一摇成功!",
                            Toast.LENGTH_SHORT).show();
                });
            }

            @Override
            public void onShakeStarted() {
                // 摇动开始
            }

            @Override
            public void onShakeStopped() {
                // 摇动停止
            }
        });
    }


    @Override
    protected void onResume() {
        super.onResume();
        mSensroMgr.registerListener(this, mSensroMgr.getDefaultSensor(Sensor.TYPE_LIGHT),
                SensorManager.SENSOR_DELAY_NORMAL);

        mSensroMgr.registerListener(mShakeDetector,
                mSensroMgr.getDefaultSensor(Sensor.TYPE_ACCELEROMETER),
                SensorManager.SENSOR_DELAY_GAME);

    }

    @Override
    protected void onPause() {
        super.onPause();
        mSensroMgr.unregisterListener(this);
        mSensroMgr.unregisterListener(mShakeDetector);

    }


    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() == Sensor.TYPE_LIGHT) {
            float light_strength = event.values[0];
            tv_light.setText("当前光线强度为" + light_strength);
        } else if (event.sensor.getType() == Sensor.TYPE_STEP_COUNTER) {
            mSteps = event.values[0];
            stepCountTextView.setText("今天走了"+String.valueOf((int)mSteps)+"步");
        }

    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {

    }

}