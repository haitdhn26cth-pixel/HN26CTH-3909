package com.example.testt;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.view.inputmethod.InputMethodManager;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class MainActivity extends AppCompatActivity {

    MaterialCardView cardMain, cardKetQua;
    TextInputLayout tilA, tilB;
    TextInputEditText edA, edB;
    MaterialButton btnTinhTong;
    TextView tvKetQua;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        cardMain = findViewById(R.id.cardMain);
        cardKetQua = findViewById(R.id.cardKetQua);
        tilA = findViewById(R.id.tilA);
        tilB = findViewById(R.id.tilB);
        edA = findViewById(R.id.edA);
        edB = findViewById(R.id.edB);
        btnTinhTong = findViewById(R.id.btnTinhTong);
        tvKetQua = findViewById(R.id.tvKetQua);

        cardMain.setAlpha(0f);
        cardMain.setTranslationY(80f);
        cardMain.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(500)
                .setInterpolator(new DecelerateInterpolator())
                .start();

        btnTinhTong.setOnClickListener(v -> {
            hieuUngNhanNut(btnTinhTong);
            tinhTong();
        });
    }

    private void tinhTong() {
        tilA.setError(null);
        tilB.setError(null);

        String chuoiA = edA.getText() != null ? edA.getText().toString().trim() : "";
        String chuoiB = edB.getText() != null ? edB.getText().toString().trim() : "";

        boolean coLoi = false;
        if (chuoiA.isEmpty()) {
            tilA.setError("Vui lòng nhập số a");
            hieuUngRung(tilA);
            coLoi = true;
        }
        if (chuoiB.isEmpty()) {
            tilB.setError("Vui lòng nhập số b");
            hieuUngRung(tilB);
            coLoi = true;
        }
        if (coLoi) return;

        // Ẩn bàn phím
        anBanPhim();

        double a = Double.parseDouble(chuoiA);
        double b = Double.parseDouble(chuoiB);
        double tong = a + b;

        // Hiệu ứng bật nảy khung kết quả
        hieuUngBatKetQua();
        chaySoKetQua(tong);
    }

    // Hiệu ứng co nhẹ nút bấm
    private void hieuUngNhanNut(View view) {
        view.animate()
                .scaleX(0.95f)
                .scaleY(0.95f)
                .setDuration(80)
                .withEndAction(() -> view.animate()
                        .scaleX(1f)
                        .scaleY(1f)
                        .setDuration(150)
                        .setInterpolator(new OvershootInterpolator())
                        .start())
                .start();
    }

    // Hiệu ứng rung lắc ngang
    private void hieuUngRung(View view) {
        ObjectAnimator animator = ObjectAnimator.ofFloat(
                view, "translationX", 0f, -18f, 18f, -12f, 12f, -6f, 6f, 0f
        );
        animator.setDuration(400);
        animator.start();
    }

    // Hiệu ứng phóng to kết quả
    private void hieuUngBatKetQua() {
        cardKetQua.setScaleX(0.9f);
        cardKetQua.setScaleY(0.9f);
        cardKetQua.animate()
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(300)
                .setInterpolator(new OvershootInterpolator(1.5f))
                .start();
    }

    // Hiệu ứng số chạy mượt từ 0 đến kết quả
    private void chaySoKetQua(double tong) {
        ValueAnimator animator = ValueAnimator.ofFloat(0f, (float) tong);
        animator.setDuration(450);
        animator.setInterpolator(new DecelerateInterpolator());
        animator.addUpdateListener(animation -> {
            float giaTriHienTai = (float) animation.getAnimatedValue();
            if (tong == (long) tong) {
                tvKetQua.setText(String.valueOf(Math.round(giaTriHienTai)));
            } else {
                tvKetQua.setText(String.format("%.2f", giaTriHienTai));
            }
        });
        animator.start();
    }

    private void anBanPhim() {
        View view = getCurrentFocus();
        if (view != null) {
            InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
        }
    }
}
