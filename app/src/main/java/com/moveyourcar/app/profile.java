package com.moveyourcar.app;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class profile extends AppCompatActivity {
    private FirebaseAuth mfirebaseAuth;
    private DatabaseReference mDatabaseRef;
    private Button mBtnlogout, mBtnedit;
    private View mBtnqr;
    private String carnumber,phone, email;
    private TextView mEtcarum, mEtemail, mEtphone;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);
        mfirebaseAuth = FirebaseAuth.getInstance();
        mDatabaseRef = FirebaseDatabase.getInstance().getReference("moveyourcar");

        mBtnqr = findViewById(R.id.reQR);
        mBtnqr.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(profile.this , regetqr.class);
                startActivity(intent);
                finish();
            }
        });

        mBtnlogout = findViewById(R.id.logout);
        mBtnlogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(profile.this , logoutpop.class);
                startActivity(intent);

            }
        });

        Nav.setup(this, R.id.nav_profile);

        findViewById(R.id.btn_guide).setOnClickListener(v -> startActivity(new Intent(profile.this, whatis.class)));

        mBtnedit = findViewById(R.id.edit_profile);
        mBtnedit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(profile.this , editprofile.class);
                startActivity(intent);
                finish();
            }
        });

        mfirebaseAuth = FirebaseAuth.getInstance();
        mDatabaseRef = FirebaseDatabase.getInstance().getReference("moveyourcar");
        //firebase에서 회원정보 가져오기
        mEtphone = findViewById(R.id.text_phone);
        mEtemail = findViewById(R.id.text_email);
        mEtcarum = findViewById(R.id.text_carnumber);
        FirebaseUser firebaseUser = mfirebaseAuth.getCurrentUser();
        UserAccount userAccount = new UserAccount();
        mDatabaseRef.child("UserAccount").child(firebaseUser.getUid()).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                UserAccount group = dataSnapshot.getValue(UserAccount.class);

                //각각의 값 받아오기 get어쩌구 함수들은 UserAccount에서 지정한것
                carnumber = group.getCarnumber();
                phone = group.getPhone();
                email = group.getEmailId();

                //텍스트뷰에 받아온 문자열 대입하기
                mEtcarum.setText(carnumber);
                mEtphone.setText(phone);
                mEtemail.setText(email);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                //Log.e("MainActivity", String.valueOf(databaseError.toException())); // 에러문 출력
            }
        });

    }
}