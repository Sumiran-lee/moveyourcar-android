package com.moveyourcar.app;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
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

public class editprofile extends AppCompatActivity {

    private FirebaseAuth mfirebaseAuth;
    private DatabaseReference mDatabaseRef;
    private Button mBtnedit;
    private ImageButton mBtnhome;
    private String carnumber,phone,email,pwd;
    private EditText mEtcarum, mEtemail, mEtphone, mEtpwd;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_editprofile);

        mBtnhome = findViewById(R.id.btn_home);
        mBtnhome.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(editprofile.this , home.class);
                startActivity(intent);
                finish();
            }
        });

        mEtcarum = findViewById(R.id.text_carnumber);
        mEtemail = findViewById(R.id.text_email);
        mEtpwd = findViewById(R.id.text_pwd);
        mEtphone = findViewById(R.id.text_phone);

        mBtnedit = findViewById(R.id.btn_editprofile);
        mBtnedit.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View view) {
                mfirebaseAuth = FirebaseAuth.getInstance();
                mDatabaseRef = FirebaseDatabase.getInstance().getReference("moveyourcar");

                if (!mEtemail.getText().toString().equals("") && !mEtpwd.getText().toString().equals("")&& !mEtcarum.getText().toString().equals("")&& !mEtcarum.getText().toString().equals("")) {
                    // 이메일과 비밀번호가 공백이 아닌 경우
                    // 데이터 베이스에 넣을 거
                    email = mEtemail.getText().toString();
                    phone = mEtphone.getText().toString();
                    carnumber = mEtcarum.getText().toString();
                    pwd = mEtpwd.getText().toString();

                    //파이어베이스에  UsrParkingtime 테이블 만들어서 같은 uid에 삽입
                    FirebaseUser firebaseUser = mfirebaseAuth.getCurrentUser();
                    UserAccount userAccount = new UserAccount();

                    userAccount.setEmailId(email);
                    userAccount.setPhone(phone);
                    userAccount.setCarnumber(carnumber);

                    mDatabaseRef.child("UserAccount").child(firebaseUser.getUid()).setValue(userAccount);

                    TdsToast.success(editprofile.this, "회원정보 수정완료!");

                    Intent intent = new Intent(editprofile.this , home.class);
                    startActivity(intent);
                    finish();


                } else {
                    // 이메일과 비밀번호가 공백인 경우
                    TdsToast.info(editprofile.this, "빈칸 없이 회원정보를 모두 입력해주세요.", Toast.LENGTH_LONG);
                }
            }
        });

    }

}