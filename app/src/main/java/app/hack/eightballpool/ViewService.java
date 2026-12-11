package app.hack.eightballpool;

import android.annotation.SuppressLint;
import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.graphics.PixelFormat;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.hardware.input.InputManager;
import android.os.Build;
import android.os.SystemClock;
import android.media.MediaPlayer;
import android.os.IBinder;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.RelativeLayout;

import androidx.core.app.NotificationCompat;

import static app.hack.eightballpool.App.CHANNEL_ID;

import myproject.R;

public class ViewService extends Service {
    private WindowManager windowManager;
    private WindowManager.LayoutParams overlayParams;
    private static final int MODE_HIDDEN = 0;
    private static final int MODE_EDIT = 1;
    private static final int MODE_PLAY = 2;
    private int overlayMode = MODE_HIDDEN;
    private long lastShake = 0L;
    private SensorManager sensorManager;
    private View view;
    private RelativeLayout board;
    private Normal normal;
    private Trickshot trickshot;
    private NineBall nineBall;
    private Button btn_normal, btn_trickshot, btn_trickshot_second_line, btn_nineBall, btn_hide;
    private boolean foregroundStarted;
    private boolean shakeArmed = true;
    private MediaPlayer mediaPlayer;

    boolean secondLine = false;

    public ViewService() {}

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @SuppressLint("InflateParams")
    @Override
    public void onCreate() {
        super.onCreate();

        view = LayoutInflater.from(this).inflate(R.layout.main, null);

        board = view.findViewById(R.id.board);
        normal = view.findViewById(R.id.normal);
        trickshot = view.findViewById(R.id.trickshot);
        nineBall = view.findViewById(R.id.nineBall);

        btn_normal = view.findViewById(R.id.btn_normal);
        btn_trickshot = view.findViewById(R.id.btn_trickshot);
        btn_trickshot_second_line = view.findViewById(R.id.btn_trickshot_second_ine);
        btn_nineBall = view.findViewById(R.id.btn_nineBall);

        btn_hide = view.findViewById(R.id.btn_hide);

        mediaPlayer = MediaPlayer.create(this, R.raw.touch);

        btn_normal.setOnClickListener(showNormal);
        btn_trickshot.setOnClickListener(showTrickshot);
        btn_trickshot_second_line.setOnClickListener(showSecondLine);
        btn_nineBall.setOnClickListener(showNineBall);
        btn_hide.setText("JOGAR");
        btn_hide.setOnClickListener(hide);
        btn_hide.setOnLongClickListener(v -> {
            setOverlayMode(MODE_HIDDEN);
            return true;
        });

        layoutParams();
        showNormal();
        btn_normal.setBackgroundResource(R.drawable.button_normal_clicked);
        setOverlayMode(MODE_PLAY);
        sensorManager();
    }

    private void showNormal() {
        trickshot.setVisibility(View.GONE);
        nineBall.setVisibility(View.GONE);
        normal.setVisibility(View.VISIBLE);

        btn_trickshot_second_line.setVisibility(View.GONE);

        float widthCanvas = (int) getResources().getDimension(R.dimen.canvasWidth);
        float heightCanvas = (int) getResources().getDimension(R.dimen.canvasHeight);

        normal.setPositionCircle((widthCanvas / 2f), (heightCanvas / 2f));
        normal.setRotation(0);
    }

    private void showTrickshot() {
        normal.setVisibility(View.GONE);
        nineBall.setVisibility(View.GONE);
        trickshot.setVisibility(View.VISIBLE);

        btn_trickshot_second_line.setVisibility(View.VISIBLE);

        float widthCanvas = (int) getResources().getDimension(R.dimen.canvasWidth);
        float heightCanvas = (int) getResources().getDimension(R.dimen.canvasHeight);

        // Bug fix
        trickshot.resetLines();

        trickshot.setPositionCircleOne((widthCanvas / 2f) - 200, (heightCanvas / 2f));
        trickshot.setPositionCircleTwo((widthCanvas / 2f) + 200, (heightCanvas / 2f));

        trickshot.setPositionControls(widthCanvas - 200, 200);
        trickshot.setRotation(0);
    }

    private void showSecondLine() {
        secondLine =! secondLine;

        if (!secondLine) {
            btn_trickshot_second_line.setBackgroundResource(R.drawable.button_trickshot_second_line);
        }

        trickshot.secondLine(secondLine);
    }

    private void showNineBall() {
        normal.setVisibility(View.GONE);
        trickshot.setVisibility(View.GONE);
        nineBall.setVisibility(View.VISIBLE);

        btn_trickshot_second_line.setVisibility(View.GONE);

        float widthCanvas = (int) getResources().getDimension(R.dimen.canvasWidth);
        float heightCanvas = (int) getResources().getDimension(R.dimen.canvasHeight);

        // Start line
        float left = widthCanvas - 327;
        float top = heightCanvas - 300;

        // End line
        float right = widthCanvas - 290;
        float bottom = heightCanvas - 282.5f;

        nineBall.setPositionCircleOne((widthCanvas / 2f) + 345.5f, (heightCanvas / 2f) + 39f);
        nineBall.setPositionCircleTwo((widthCanvas / 2f) - 254, (heightCanvas / 2f) - 136.5f);

        nineBall.setPositionLine(left, top, right, bottom);
        nineBall.setRotation(0);
    }

    private final View.OnClickListener showNormal = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            mediaPlayer.start();

            btn_normal.setBackgroundResource(R.drawable.button_normal_clicked);
            btn_trickshot.setBackgroundResource(R.drawable.button_trickshot);
            btn_nineBall.setBackgroundResource(R.drawable.button_nineball);

            showNormal();
        }
    };

    private final View.OnClickListener showTrickshot = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            mediaPlayer.start();

            btn_trickshot.setBackgroundResource(R.drawable.button_trickshot_clicked);
            btn_normal.setBackgroundResource(R.drawable.button_normal);
            btn_nineBall.setBackgroundResource(R.drawable.button_nineball);

            showTrickshot();
        }
    };

    private final View.OnClickListener showSecondLine = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            mediaPlayer.start();

            btn_trickshot_second_line.setBackgroundResource(R.drawable.button_trickshot_second_line_clicked);

            showSecondLine();
        }
    };

    private final View.OnClickListener showNineBall = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            mediaPlayer.start();

            btn_normal.setBackgroundResource(R.drawable.button_normal);
            btn_trickshot.setBackgroundResource(R.drawable.button_trickshot);
            btn_nineBall.setBackgroundResource(R.drawable.button_nineball_clicked);

            showNineBall();
        }
    };

    private final View.OnClickListener hide = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            mediaPlayer.start();
            setOverlayMode(MODE_PLAY);
        }
    };

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        String action = intent == null ? null : intent.getAction();
        if (!foregroundStarted) {
            startForeground(1, createNotification());
            foregroundStarted = true;
        }
        if ("STOP".equals(action)) {
            stopForeground(true);
            stopSelf();
            return START_NOT_STICKY;
        }
        if ("TOGGLE_EDIT".equals(action)) {
            setOverlayMode(overlayMode == MODE_EDIT ? MODE_PLAY : MODE_EDIT);
        } else if ("TOGGLE_VISIBLE".equals(action)) {
            setOverlayMode(overlayMode == MODE_HIDDEN ? MODE_PLAY : MODE_HIDDEN);
        } else {
            setOverlayMode(MODE_PLAY);
        }
        return START_NOT_STICKY;
    }

    private PendingIntent serviceAction(String action, int requestCode) {
        Intent intent = new Intent(this, ViewService.class).setAction(action);
        return PendingIntent.getService(this, requestCode, intent,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    private Notification createNotification() {
        String status = overlayMode == MODE_EDIT ? "Ajuste ativo: toque em JOGAR para liberar a tela"
            : overlayMode == MODE_PLAY ? "Sobreposição visível: toques liberados"
            : "Sobreposição oculta";
        return new NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_android)
            .setContentTitle("Controle da sobreposição")
            .setContentText(status)
            .setStyle(new NotificationCompat.BigTextStyle().bigText(status))
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .addAction(0, overlayMode == MODE_EDIT ? "JOGAR" : "AJUSTAR", serviceAction("TOGGLE_EDIT", 1))
            .addAction(0, overlayMode == MODE_HIDDEN ? "MOSTRAR" : "OCULTAR", serviceAction("TOGGLE_VISIBLE", 2))
            .addAction(0, "FECHAR", serviceAction("STOP", 3))
            .build();
    }

    private void layoutParams() {
        float boardMarginBottom = getResources().getDimension(R.dimen.boardMarginBottom);

        WindowManager.LayoutParams params = new WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL
                | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
            PixelFormat.TRANSLUCENT
        );

        params.screenOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE;
        params.gravity = Gravity.BOTTOM | Gravity.CENTER;
        params.verticalMargin = boardMarginBottom;

        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
        overlayParams = params;
        overlayParams.alpha = 0.0f;
        view.setVisibility(View.INVISIBLE);
        windowManager.addView(view, overlayParams);
    }

    private void setOverlayMode(int mode) {
        if (view == null || overlayParams == null || windowManager == null) return;
        overlayMode = mode;
        board.animate().cancel();
        board.setAlpha(1.0f);
        int baseFlags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
            | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL;
        if (mode == MODE_EDIT) {
            overlayParams.flags = baseFlags;
            overlayParams.alpha = 1.0f;
            board.setVisibility(View.VISIBLE);
            view.setVisibility(View.VISIBLE);
        } else {
            overlayParams.flags = baseFlags | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;
            if (mode == MODE_PLAY) {
                float opacity = 0.75f;
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    InputManager inputManager = getSystemService(InputManager.class);
                    if (inputManager != null) {
                        opacity = Math.min(opacity,
                            inputManager.getMaximumObscuringOpacityForTouch());
                    }
                }
                overlayParams.alpha = opacity;
                board.setVisibility(View.VISIBLE);
                view.setVisibility(View.VISIBLE);
            } else {
                overlayParams.alpha = 0.0f;
                view.setVisibility(View.INVISIBLE);
            }
        }
        boolean editing = mode == MODE_EDIT;
        int controls = editing ? View.VISIBLE : View.INVISIBLE;
        btn_normal.setVisibility(controls);
        btn_trickshot.setVisibility(controls);
        btn_nineBall.setVisibility(controls);
        btn_hide.setVisibility(controls);
        btn_trickshot_second_line.setVisibility(editing && trickshot.getVisibility() == View.VISIBLE
            ? View.VISIBLE : View.GONE);
        windowManager.updateViewLayout(view, overlayParams);
        view.invalidate();
        if (foregroundStarted) {
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) manager.notify(1, createNotification());
        }
    }

    private final SensorEventListener mSensorListener = new SensorEventListener() {
        @Override
        public void onSensorChanged(SensorEvent event) {
            float x = event.values[0];
            float y = event.values[1];
            float z = event.values[2];
            float magnitude = (float) Math.sqrt(x*x + y*y + z*z);
            if (magnitude < 12.0f) shakeArmed = true;
            long now = SystemClock.elapsedRealtime();
            if (shakeArmed && magnitude > 16.0f && now - lastShake >= 1800L) {
                shakeArmed = false;
                lastShake = now;
                setOverlayMode(overlayMode == MODE_EDIT ? MODE_PLAY : MODE_EDIT);
            }
        }

        @Override
        public void onAccuracyChanged(Sensor sensor, int accuracy) {}
    };

    public void sensorManager() {
        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);

        if (sensorManager != null) {
            Sensor accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
            if (accelerometer != null) {
                sensorManager.registerListener(mSensorListener, accelerometer,
                    SensorManager.SENSOR_DELAY_GAME);
            }
        }
        lastShake = SystemClock.elapsedRealtime();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();

        if (sensorManager != null) sensorManager.unregisterListener(mSensorListener);
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
        if (view != null && windowManager != null && view.isAttachedToWindow()) {
            windowManager.removeView(view);
        }
    }
}
