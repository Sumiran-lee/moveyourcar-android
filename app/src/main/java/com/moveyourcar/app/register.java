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
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class register extends AppCompatActivity {

    private FirebaseAuth mfirebaseAuth;
    private DatabaseReference mDatabaseRef;
    private EditText mEtemail, mEtpwd,mEtphone, mEtcarnum;
    private Button mBtnRegister;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        mfirebaseAuth = FirebaseAuth.getInstance();
        mDatabaseRef = FirebaseDatabase.getInstance().getReference("moveyourcar");

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
        mEtemail = findViewById(R.id.et_email);
        mEtpwd =findViewById(R.id.et_pwd);
        mEtphone = findViewById(R.id.et_phone);
        mEtcarnum = findViewById(R.id.et_carnum);

        mBtnRegister = findViewById(R.id.btn_loginregister);
        mBtnRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                if(!mEtemail.getText().toString().equals("") && !mEtpwd.getText().toString().equals("") && !mEtphone.getText().toString().equals("") && !mEtcarnum.getText().toString().equals("")) {

                    String strEmail = mEtemail.getText().toString();
                    String strPwd = mEtpwd.getText().toString();
                    String strPhone = mEtphone.getText().toString();
                    String strCarnum = mEtcarnum.getText().toString();

                    mfirebaseAuth.createUserWithEmailAndPassword(strEmail, strPwd).addOnCompleteListener(register.this, new OnCompleteListener<AuthResult>() {
                        @Override
                        public void onComplete(@NonNull Task<AuthResult> task) {
                            if (task.isSuccessful()) {
                                FirebaseUser firebaseUser = mfirebaseAuth.getCurrentUser();
                                UserAccount account = new UserAccount();

                                account.setIdToken(firebaseUser.getUid());
                                account.setEmailId(firebaseUser.getEmail());
                                account.setPhone(strPhone);
                                account.setCarnumber(strCarnum);

                                mDatabaseRef.child("UserAccount").child(firebaseUser.getUid()).setValue(account);

                                Intent intent = new Intent(register.this, logincomplete.class);
                                startActivity(intent);
                                finish();

                            } else {
                                TdsToast.error(register.this, "회원가입에 실패하셨습니다");

                            }

                        }
                    });

                }else{

                    TdsToast.info(register.this, "빈칸없이 회원정보를 모두 입력해주세요.");

                }
            }
        });
    }
}