package com.moveyourcar.app;


import static com.moveyourcar.app.firstact.MESSAGES_CHILD;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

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

public class MainActivity5 extends AppCompatActivity {
    private FirebaseAuth mfirebaseAuth;
    private DatabaseReference mDatabaseRef;
    private TextView mEtcarnum;
    private String car,name;
    private ImageButton mEtqr;
    private Button mBtngochat;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main5);

        ScalableLayout sl = new ScalableLayout(this, 400, 300);

        mEtcarnum = findViewById(R.id.text_carnumber);

        mEtqr = findViewById(R.id.btn_rescanqr);
        mEtqr.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(MainActivity5.this, setqr.class);
                startActivity(intent);
                finish();
            }
        });

        mfirebaseAuth = FirebaseAuth.getInstance();
        mDatabaseRef = FirebaseDatabase.getInstance().getReference("moveyourcar");

        Intent intent = getIntent();
        String uid = intent.getStringExtra("uid");

        mBtngochat = findViewById(R.id.btn_twoparking);
        mBtngochat.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                mDatabaseRef.child("MyChatRoom").child(uid).child("other").addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                        if (dataSnapshot.exists()) {

                            TdsToast.info(MainActivity5.this, "상대방 차량이 이미 소통 중입니다.");

                        } else {

                            FirebaseUser firebaseUser = mfirebaseAuth.getCurrentUser();
                            MyChatRoom myChatRoom = new MyChatRoom();
                            MyChatState myChatState = new MyChatState();

                            myChatState.setOther(uid);
                            myChatRoom.setOther(firebaseUser.getUid());

                            mDatabaseRef.child("MyChatState").child(firebaseUser.getUid()).setValue(myChatState);
                            mDatabaseRef.child("MyChatRoom").child(uid).child("other").setValue(myChatRoom);
                            Intent intent = new Intent(MainActivity5.this, home.class);
                            intent.putExtra("uid", uid);
                            startActivity(intent);
                            finish();

                            TdsToast.success(MainActivity5.this, "매칭 성공! 상대차량과 소통 할 수 있습니다");

                            mDatabaseRef.child("UserAccount").child(firebaseUser.getUid()).addValueEventListener(new ValueEventListener() {
                                @Override
                                public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                                    UserAccount group = dataSnapshot.getValue(UserAccount.class);

                                    ChatMessage chatMessage = new ChatMessage();

                                    name = group.getCarnumber();

                                    chatMessage.setName(name);
                                    chatMessage.setText("이중 주차 했습니다. 좋은 하루 되세요 :)");

                                    mDatabaseRef.child("Chat").child(uid).child(MESSAGES_CHILD)
                                            .push()
                                            .setValue(chatMessage);

                                }

                                @Override
                                public void onCancelled(@NonNull DatabaseError databaseError) {
                                    //Log.e("MainActivity", String.valueOf(databaseError.toException())); // 에러문 출력
                                }
                            });

                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {

                    }
                });

            }
        });


        mDatabaseRef.child("UserAccount").child(uid).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                UserAccount userAccount = dataSnapshot.getValue(UserAccount.class);

                car = userAccount.getCarnumber();

                mEtcarnum.setText(car);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });


    }

}