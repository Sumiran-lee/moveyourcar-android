package com.moveyourcar.app;

import static com.moveyourcar.app.firstact.MESSAGES_CHILD;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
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

public class MainActivity4 extends AppCompatActivity {

    private FirebaseAuth mfirebaseAuth;
    private TextView mEtTitle, mEtRemain, mEtDatetime, mEtcarnum;
    private String date;
    private String time;
    private String car,name;
    private ImageButton mEtqr;
    private Button mBtngochat;
    private EditText mMessageEditText;

    private String mUid;
    private String mPhotoUrl;

    //qr code scanner object
    private DatabaseReference mDatabaseRef;
    public static Context mContext;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main4);
        mContext = this;


        mEtTitle = findViewById(R.id.text_title);
        mEtRemain = findViewById(R.id.text_remain);
        mEtDatetime = findViewById(R.id.text_datetime);
        mEtcarnum = findViewById(R.id.text_carnumber);

        mEtqr = findViewById(R.id.btn_rescanqr);
        mEtqr.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(MainActivity4.this, setqr.class);
                startActivity(intent);
                finish();
            }
        });

        mfirebaseAuth = FirebaseAuth.getInstance();
        mDatabaseRef = FirebaseDatabase.getInstance().getReference("moveyourcar");

        //set qr에서 받은거
        Intent intent = getIntent();
        String uid = intent.getStringExtra("uid");

        //채팅 이동
        mBtngochat = findViewById(R.id.btn_twoparking);
        mBtngochat.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                mDatabaseRef.child("MyChatRoom").child(uid).child("other").addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                        if (dataSnapshot.exists()) { //상대가 other이 존재한다면?

                            TdsToast.info(MainActivity4.this, "상대방 차량이 이미 소통 중입니다.");

                        } else { // 상대 other 존재 안한다면

                            FirebaseUser firebaseUser = mfirebaseAuth.getCurrentUser();
                            MyChatRoom myChatRoom = new MyChatRoom();
                            MyChatState myChatState = new MyChatState();

                            // 나의 other을 상대방 아이디 쓴다

                            myChatState.setOther(uid);
                            myChatRoom.setOther(firebaseUser.getUid());

                            mDatabaseRef.child("MyChatState").child(firebaseUser.getUid()).setValue(myChatState);
                            mDatabaseRef.child("MyChatRoom").child(uid).child("other").setValue(myChatRoom);
                            Intent intent = new Intent(MainActivity4.this, home.class);
                            intent.putExtra("uid", uid);
                            startActivity(intent);
                            finish();

                            TdsToast.success(MainActivity4.this, "매칭 성공! 상대차량과 소통 할 수 있습니다");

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



        mDatabaseRef.child("UserParkingtime").child(uid).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    // 출차예정시간 존재하면

                    FirebaseUser firebaseUser = mfirebaseAuth.getCurrentUser();
                    UserParkingtime userParkingtime = new UserParkingtime();

                    UserAccount userAccount = new UserAccount();
                    mDatabaseRef.child("UserParkingtime").child(uid).addValueEventListener(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                            UserParkingtime userParkingtime = dataSnapshot.getValue(UserParkingtime.class);

                            date = userParkingtime.getDate();
                            time = userParkingtime.getTime();
                            updateTimeUi();
                        }

                        @Override
                        public void onCancelled(@NonNull DatabaseError error) {

                        }
                    });

                } else {
                    //예정시간 존재하지않으면
                    TdsToast.info(MainActivity4.this, "잠시 기다려주세요...");
                    Intent intent = new Intent(MainActivity4.this, setqr.class);
                    startActivity(intent);
                }

            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });

        mDatabaseRef.child("UserAccount").child(uid).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                UserAccount userAccount = dataSnapshot.getValue(UserAccount.class);
                car = userAccount.getCarnumber();
                mEtcarnum.setText(car);
                updateTimeUi();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });

    }

    // 제목 "34나 5678 차는 / 오후 6:30에 나가요", 부제 "오늘 · 2시간 10분 남았어요", 표 "11월 30일 오후 6:30"
    private void updateTimeUi() {
        if (time == null) return;
        String t = TimeText.time(time);
        mEtTitle.setText((car != null ? car + " 차는\n" : "") + t + "에 나가요");
        String remain = TimeText.remaining(date, time);
        String day = TimeText.day(date);
        mEtRemain.setText(remain.isEmpty() ? day : day + " · " + remain);
        mEtDatetime.setText((date != null ? date + " " : "") + t);
    }
}
