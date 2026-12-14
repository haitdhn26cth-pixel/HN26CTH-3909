package com.example.congtrunhanchia;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    EditText edSoThuNhat, edSoThuHai, edKetQua;
    Button btnCong, btnTru, btnNhan, btnChia;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        edSoThuNhat = findViewById(R.id.edSoThuNhat);
        edSoThuHai = findViewById(R.id.edSoThuHai);
        edKetQua = findViewById(R.id.edKetQua);

        btnCong = findViewById(R.id.btnCong);
        btnTru = findViewById(R.id.btnTru);
        btnNhan = findViewById(R.id.btnNhan);
        btnChia = findViewById(R.id.btnChia);

        // Hiệu ứng mở app: 4 nút bật nảy xuất hiện lần lượt
        hieuUngMoApp();

        btnCong.setOnClickListener(v -> {
            hieuUngChonNut(btnCong);
            tinhToan('+');
        });

        btnTru.setOnClickListener(v -> {
            hieuUngChonNut(btnTru);
            tinhToan('-');
        });

        btnNhan.setOnClickListener(v -> {
            hieuUngChonNut(btnNhan);
            tinhToan('*');
        });

        btnChia.setOnClickListener(v -> {
            hieuUngChonNut(btnChia);
            tinhToan('/');
        });
    }

    private void tinhToan(char phepTinh) {
        String s1 = edSoThuNhat.getText().toString().trim();
        String s2 = edSoThuHai.getText().toString().trim();

        if (s1.isEmpty()) {
            hieuUngRung(edSoThuNhat);
            Toast.makeText(this, "Vui lòng nhập số thứ nhất!", Toast.LENGTH_SHORT).show();
            return;
        }
        if (s2.isEmpty()) {
            hieuUngRung(edSoThuHai);
            Toast.makeText(this, "Vui lòng nhập số thứ hai!", Toast.LENGTH_SHORT).show();
            return;
        }

        anBanPhim();

        try {
            double a = Double.parseDouble(s1);
            double b = Double.parseDouble(s2);
            double ketQua = 0;

            switch (phepTinh) {
                case '+':
                    ketQua = a + b;
                    break;
                case '-':
                    ketQua = a - b;
                    break;
                case '*':
                    ketQua = a * b;
                    break;
                case '/':
                    if (b == 0) {
                        hieuUngRung(edSoThuHai);
                        Toast.makeText(this, "Không thể chia cho 0!", Toast.LENGTH_SHORT).show();
                        edKetQua.setText("");
                        return;
                    }
                    ketQua = a / b;
                    break;
            }

            // Hiệu ứng bật nảy và chạy số kết quả
            hieuUngBatKetQua();
            chaySoKetQua(ketQua);

        } catch (NumberFormatException e) {
            hieuUngRung(edSoThuNhat);
            Toast.makeText(this, "Số nhập vào không hợp lệ!", Toast.LENGTH_SHORT).show();
        }
    }

    // 1. Hiệu ứng 4 nút xuất hiện nối đuôi nhau khi mở app
    private void hieuUngMoApp() {
        Button[] cacNut = {btnCong, btnTru, btnNhan, btnChia};
        for (int i = 0; i < cacNut.length; i++) {
            Button nut = cacNut[i];
            nut.setScaleX(0f);
            nut.setScaleY(0f);
            nut.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .setStartDelay(i * 90L)
                    .setDuration(350)
                    .setInterpolator(new OvershootInterpolator(1.4f))
                    .start();
        }
    }

    // 2. Hiệu ứng nhún nảy và đổi màu nút vừa bấm
    private void hieuUngChonNut(Button nutDuocChon) {
        Button[] cacNut = {btnCong, btnTru, btnNhan, btnChia};
        for (Button nut : cacNut) {
            if (nut == nutDuocChon) {
                nut.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#00897B")));
            } else {
                nut.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#6200EE")));
            }
        }

        nutDuocChon.animate()
                .scaleX(0.90f)
                .scaleY(0.90f)
                .setDuration(80)
                .withEndAction(() -> nutDuocChon.animate()
                        .scaleX(1f)
                        .scaleY(1f)
                        .setDuration(180)
                        .setInterpolator(new OvershootInterpolator())
                        .start())
                .start();
    }

    // 3. Hiệu ứng rung lắc khi nhập thiếu hoặc chia 0
    private void hieuUngRung(View view) {
        ObjectAnimator animator = ObjectAnimator.ofFloat(
                view, "translationX", 0f, -20f, 20f, -14f, 14f, -8f, 8f, 0f
        );
        animator.setDuration(400);
        animator.start();
    }

    // 4. Hiệu ứng bật nảy ô kết quả
    private void hieuUngBatKetQua() {
        edKetQua.setScaleX(0.85f);
        edKetQua.setScaleY(0.85f);
        edKetQua.animate()
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(300)
                .setInterpolator(new OvershootInterpolator(1.5f))
                .start();
    }

    // 5. Hiệu ứng số chạy mượt từ 0 đến kết quả
    private void chaySoKetQua(double ketQua) {
        ValueAnimator animator = ValueAnimator.ofFloat(0f, (float) ketQua);
        animator.setDuration(450);
        animator.setInterpolator(new DecelerateInterpolator());
        animator.addUpdateListener(animation -> {
            float giaTri = (float) animation.getAnimatedValue();
            if (ketQua == (long) ketQua) {
                edKetQua.setText(String.valueOf(Math.round(giaTri)));
            } else {
                edKetQua.setText(String.format("%.2f", giaTri));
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
