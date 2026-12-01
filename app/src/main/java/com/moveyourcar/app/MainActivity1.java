package com.moveyourcar.app;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.drawerlayout.widget.DrawerLayout;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.Menu;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.ssomai.android.scalablelayout.ScalableLayout;

public class MainActivity1 extends AppCompatActivity {

    View btn_parkingone,btn_parkingtwo;
    private TextView mEtcarum;
    private FirebaseAuth mfirebaseAuth;
    private DatabaseReference mDatabaseRef;
    private String carnumber;
    ImageButton btn_home;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main1);

        ScalableLayout sl = new ScalableLayout(this, 400, 300);

        btn_home = findViewById(R.id.btn_home);
        btn_home.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(MainActivity1.this ,home.class);
                startActivity(intent);
            }
        });

        mfirebaseAuth = FirebaseAuth.getInstance();
        mDatabaseRef = FirebaseDatabase.getInstance().getReference("moveyourcar");
        mEtcarum = findViewById(R.id.text_carnumber);
        FirebaseUser firebaseUser = mfirebaseAuth.getCurrentUser();
        UserAccount account = new UserAccount();
        mDatabaseRef.child("UserAccount").child(firebaseUser.getUid()).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                UserAccount group = dataSnapshot.getValue(UserAccount.class);

                //각각의 값 받아오기 get어쩌구 함수들은 UserAccount에서 지정한것
                carnumber = group.getCarnumber();

                //텍스트뷰에 받아온 문자열 대입하기
                mEtcarum.setText(carnumber);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                //Log.e("MainActivity", String.valueOf(databaseError.toException())); // 에러문 출력
            }
        });

        btn_parkingone = findViewById(R.id.btn_parkingone);
        btn_parkingone.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(MainActivity1.this ,MainActivity2.class);
                startActivity(intent);
            }
        });
        btn_parkingtwo = findViewById(R.id.btn_parkingtwo);
        btn_parkingtwo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(MainActivity1.this ,setqr.class);
                startActivity(intent);
            }
        });
    }
}
