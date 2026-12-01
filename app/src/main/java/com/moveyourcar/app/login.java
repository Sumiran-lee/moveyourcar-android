package com.moveyourcar.app;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.ssomai.android.scalablelayout.ScalableLayout;

import java.util.Iterator;

public class login extends AppCompatActivity {
    private FirebaseAuth mfirebaseAuth;
    private DatabaseReference mDatabaseRef;
    private EditText mEtemail, mEtpwd;
    private Button mBtnlogin,mBtnregister;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        ScalableLayout sl = new ScalableLayout(this, 400, 300);

        mDatabaseRef = FirebaseDatabase.getInstance().getReference("moveyourcar");
        mfirebaseAuth = FirebaseAuth.getInstance();

        mEtemail = findViewById(R.id.et_email);
        mEtpwd = findViewById(R.id.et_pwd);

        mBtnregister = findViewById(R.id.btn_register);
        mBtnregister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(login.this, register.class);
                startActivity(intent);
            }
        });

        mBtnlogin = findViewById(R.id.btn_login);
        mBtnlogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                if(!mEtemail.getText().toString().equals("") && !mEtpwd.getText().toString().equals("")) {


                    // 로그인 요청

                    String strEmail = mEtemail.getText().toString();
                    String strPwd = mEtpwd.getText().toString();

                    mfirebaseAuth.signInWithEmailAndPassword(strEmail, strPwd).addOnCompleteListener(login.this, new OnCompleteListener<AuthResult>() {
                        @Override
                        public void onComplete(@NonNull Task<AuthResult> task) {
                            if (task.isSuccessful()) {
                                //로그인 성공
                                Intent intent = new Intent(login.this, home.class);
                                startActivity(intent);
                                finish(); // 현재 액티비티 파괴
                            } else {
                                TdsToast.error(login.this, "로그인에 실패하셨습니다");
                            }
                        }
                    });

                }else{
                    TdsToast.info(login.this, "이메일과 비밀번호를 모두 입력해주세요");
                }


            }
        });

    }
}
