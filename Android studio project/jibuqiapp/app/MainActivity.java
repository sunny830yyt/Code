public class MainActivity extends AppCompatActivity implements SensorEventListener {
    private SensorManager sensorManager;
    private Sensor stepCounterSensor;
    private TextView tvSteps;
    private Button btnStart, btnReset;
    private boolean isCounting = false;
    private int initialSteps = 0;
    private int currentSteps = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 初始化视图
        tvSteps = findViewById(R.id.tvSteps);
        btnStart = findViewById(R.id.btnStart);
        btnReset = findViewById(R.id.btnReset);

        // 初始化传感器
        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);
        if (sensorManager != null) {
            stepCounterSensor = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER);
        }

        // 按钮点击监听
        btnStart.setOnClickListener(v -> toggleCounting());
        btnReset.setOnClickListener(v -> resetCounter());
    }

    private void toggleCounting() {
        if (!isCounting) {
            if (stepCounterSensor != null) {
                sensorManager.registerListener(this, stepCounterSensor, SensorManager.SENSOR_DELAY_NORMAL);
                isCounting = true;
                btnStart.setText("停止计数");
            } else {
                Toast.makeText(this, "设备不支持计步功能", Toast.LENGTH_SHORT).show();
            }
        } else {
            sensorManager.unregisterListener(this);
            isCounting = false;
            btnStart.setText("开始计数");
        }
    }

    private void resetCounter() {
        initialSteps = currentSteps; // 重置基准步数
        tvSteps.setText("0");
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() == Sensor.TYPE_STEP_COUNTER) {
            currentSteps = (int) event.values[0];
            int displaySteps = currentSteps - initialSteps;
            tvSteps.setText(String.valueOf(displaySteps));
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        // 不需要处理
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (isCounting) {
            sensorManager.unregisterListener(this);
        }
    }
}

