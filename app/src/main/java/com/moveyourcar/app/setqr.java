package com.moveyourcar.app;

import static com.moveyourcar.app.firstact.MESSAGES_CHILD;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.zxing.integration.android.IntentIntegrator;
import com.google.zxing.integration.android.IntentResult;
import com.ssomai.android.scalablelayout.ScalableLayout;

import org.json.JSONException;
import org.json.JSONObject;

public class setqr extends AppCompatActivity {
    private IntentIntegrator qrScan;
    private FirebaseAuth mfirebaseAuth;
    private DatabaseReference mDatabase;
    public static Context mContext;
    private View mBtnqr;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_setqr);

        mContext = this;
        qrScan = new IntentIntegrator(this);

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
        mBtnqr = findViewById(R.id.btn_scanqr);
        mBtnqr.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                qrScan.setOrientationLocked(false); // default가 세로모드인데 휴대폰 방향에 따라 가로, 세로로 자동 변경됩니다.
                qrScan.setPrompt("우선주차 차량에 부착된 QR코드를 인식해주세요");
                qrScan.initiateScan();
            }
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        IntentResult result = IntentIntegrator.parseActivityResult(requestCode, resultCode, data);
        if (result != null) {
            //qrcode 가 없으면

            if (result.getContents() == null) {
                TdsToast.error(setqr.this, "QR코드를 인식할 수 없습니다");

            } else {
                //qrcode 결과가 있으면
                try {
                    //data를 json으로 변환
                    JSONObject obj = new JSONObject(result.getContents());
                } catch (JSONException e) {
                    e.printStackTrace();
                    //Toast.makeText(MainActivity.this, result.getContents(), Toast.LENGTH_LONG).show();

                    String uid = result.getContents();
                    String Aid = result.getContents();


                    {
                        mfirebaseAuth = FirebaseAuth.getInstance();
                        mDatabase = FirebaseDatabase.getInstance().getReference("moveyourcar");

                        mDatabase.child("UserParkingtime").child(uid).addListenerForSingleValueEvent(new ValueEventListener() {
                            @Override
                            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                                if (dataSnapshot.exists()) {
                                    // 출차예정시간 존재하면
                                    Intent intent = new Intent(setqr.this, MainActivity4.class);
                                    intent.putExtra("uid", uid);
                                    startActivity(intent);
                                    finish();

                                    TdsToast.success(setqr.this, "스캔 성공!");


                                } else {
                                    //예정시간 존재하지않으면

                                    Intent intent = new Intent(setqr.this, MainActivity5.class);
                                    intent.putExtra("uid", uid);
                                    startActivity(intent);

                                    TdsToast.success(setqr.this, "스캔 성공!");
                                    finish();

                                }

                            }

                            @Override
                            public void onCancelled(@NonNull DatabaseError error) {

                            }
                        });

                    }

                }
            }

        } else {
            super.onActivityResult(requestCode, resultCode, data);
        }
    }
}

