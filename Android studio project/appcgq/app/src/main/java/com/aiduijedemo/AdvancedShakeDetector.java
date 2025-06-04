package com.aiduijedemo;

import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;

public class AdvancedShakeDetector implements SensorEventListener {
    // 配置参数
    private static final float SHAKE_THRESHOLD = 15f; // 摇动阈值(m/s^2)
    private static final int SHAKE_TIMEOUT = 500; // 摇动超时(ms)
    private static final int SHAKE_DURATION = 1000; // 摇动持续时间(ms)
    private static final int SHAKE_COUNT = 3; // 有效摇动次数
    long now = System.currentTimeMillis();
    private long mFirstShakeTime = 0;
    private int mShakeCount = 0;
    private OnShakeListener mListener;
    
    public interface OnShakeListener {
        void onShake();
        void onShakeStarted();
        void onShakeStopped();
    }
    
    public void setOnShakeListener(OnShakeListener listener) {
        mListener = listener;
    }
    
    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() != Sensor.TYPE_ACCELEROMETER) return;
        
        float x = event.values[0];
        float y = event.values[1];
        float z = event.values[2];
        
        // 计算加速度向量的大小
        double acceleration = Math.sqrt(x*x + y*y + z*z) - SensorManager.GRAVITY_EARTH;
        
        if (acceleration > SHAKE_THRESHOLD) {
            long now = System.currentTimeMillis();
            
            // 第一次摇动或摇动已超时
            if (mFirstShakeTime == 0 || now - mFirstShakeTime > SHAKE_DURATION) {
                mFirstShakeTime = now;
                mShakeCount = 0;
                if (mListener != null) mListener.onShakeStarted();
            }
            
            // 检查两次摇动之间的时间间隔
            if (now - mFirstShakeTime < SHAKE_DURATION) {
                mShakeCount++;
                
                // 检测到足够次数的摇动
                if (mShakeCount >= SHAKE_COUNT) {
                    if (mListener != null) mListener.onShake();
                    reset();
                }
            }
        } else if (mFirstShakeTime > 0 && now - mFirstShakeTime > SHAKE_TIMEOUT) {
            if (mListener != null) mListener.onShakeStopped();
            reset();
        }
    }
    
    private void reset() {
        mFirstShakeTime = 0;
        mShakeCount = 0;
    }
    
    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        // 不需要处理
    }
}