package com.moveyourcar.app;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.ssomai.android.scalablelayout.ScalableLayout;

public class MainActivity3 extends AppCompatActivity {

    private TextView mEtcarum, mEtdate, mEttime;
    private FirebaseAuth mfirebaseAuth;
    private DatabaseReference mDatabaseRef;
    private String carnumber,date, time;
    private FirebaseDatabase mDatabase;
    Button btn_edit, btn_cancel;
    ImageButton btn_home;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main3);

        ScalableLayout sl = new ScalableLayout(this, 200, 300);

        mEtdate = findViewById(R.id.text_date);
        mEttime = findViewById(R.id.text_time);

        btn_home = findViewById(R.id.btn_home);
        btn_home.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(MainActivity3.this ,home.class);
                startActivity(intent);
                finish();
            }
        });

        mfirebaseAuth = FirebaseAuth.getInstance();
        mDatabaseRef = FirebaseDatabase.getInstance().getReference("moveyourcar");
        mEtcarum = findViewById(R.id.text_carnumber);
        FirebaseUser firebaseUser = mfirebaseAuth.getCurrentUser();
        UserAccount userAccount = new UserAccount();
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

        MyParkingtime myParkingtime = new MyParkingtime();
        mDatabaseRef.child("MyParkingtime").child(firebaseUser.getUid()).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                MyParkingtime group = dataSnapshot.getValue(MyParkingtime.class);
                date = group.getDate();
                time = group.getTime();

                mEtdate.setText(date);
                mEttime.setText(time);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {

            }
        });

        btn_cancel = findViewById(R.id.btn_cancel);
        btn_cancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(MainActivity3.this, cancelpop.class);
                startActivity(intent);
                finish();
            }
        });


        btn_edit = findViewById(R.id.btn_edit);
        btn_edit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(MainActivity3.this , MainActivity2.class);
                startActivity(intent);
            }
        });

    }
}