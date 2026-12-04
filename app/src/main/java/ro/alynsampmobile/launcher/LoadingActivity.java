package ro.alynsampmobile.launcher;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.os.Bundle;
import android.view.WindowManager;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.progressindicator.CircularProgressIndicator;

/**
 * Layar loading kedua (gambar + logo + lingkaran persen 1% - 100%) sebelum game dibuka.
 */
public class LoadingActivity extends AppCompatActivity {
    private ValueAnimator animator;
    private boolean cancelled = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_loading);
        RedovaUi.immersive(this);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        final CircularProgressIndicator ring = findViewById(R.id.loading_ring);
        final TextView percent = findViewById(R.id.loading_percent);

        animator = ValueAnimator.ofInt(1, 100);
        animator.setDuration(3800);
        animator.setInterpolator(new AccelerateDecelerateInterpolator());
        animator.addUpdateListener(a -> {
            int value = (Integer) a.getAnimatedValue();
            ring.setProgress(value);
            percent.setText(value + "%");
        });
        animator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationCancel(Animator animation) {
                cancelled = true;
            }

            @Override
            public void onAnimationEnd(Animator animation) {
                if (!cancelled && !isFinishing()) {
                    try {
                        RedovaUi.startGame(LoadingActivity.this);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    finish();
                }
            }
        });
        animator.start();
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            RedovaUi.immersive(this);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (animator != null) {
            animator.cancel();
        }
    }

    @Override
    public void onBackPressed() {
        // diabaikan saat loading
    }
}
