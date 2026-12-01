package com.moveyourcar.app;

import static com.moveyourcar.app.firstact.MESSAGES_CHILD;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;


public class secondcancelpop extends Activity {
    private String name;
    private Button mBtnyes;
    private FirebaseAuth mfirebaseAuth;
    private DatabaseReference mDatabaseRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        //타이틀바 없애기
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.activity_secondcancelpop);

        Intent intent = getIntent();
        String firstparking = intent.getStringExtra("firstparking");

        mfirebaseAuth = FirebaseAuth.getInstance();
        mDatabaseRef = FirebaseDatabase.getInstance().getReference("moveyourcar");
        FirebaseUser firebaseUser = mfirebaseAuth.getCurrentUser();
        UserAccount userAccount = new UserAccount();

        // 매칭 종료
        mBtnyes = findViewById(R.id.btn_yes);
        mBtnyes.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                mfirebaseAuth = FirebaseAuth.getInstance();
                mDatabaseRef = FirebaseDatabase.getInstance().getReference("moveyourcar");
                DatabaseReference room = mDatabaseRef.child("MyChatRoom").child(firstparking);

                Intent intent = new Intent(secondcancelpop.this, home.class);
                startActivity(intent);
                TdsToast.success(secondcancelpop.this, "출차 완료!");
                finish();

                // 보안 규칙상 매칭이 살아 있어야 상대 채팅방에 쓸 수 있어서, 메시지를 먼저 보내고 방을 지운다
                mDatabaseRef.child("UserAccount").child(firebaseUser.getUid()).addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                        UserAccount group = dataSnapshot.getValue(UserAccount.class);
                        if (group == null) {
                            room.setValue(null);
                            return;
                        }
                        ChatMessage chatMessage = new ChatMessage();

                        name = group.getCarnumber(); // 차량번호
                        chatMessage.setName(name);

                        chatMessage.setText("출차 완료 했습니다.매칭을 종료해주세요");
                        mDatabaseRef.child("Chat").child(firstparking).child(MESSAGES_CHILD)
                                .push()
                                .setValue(chatMessage)
                                .addOnCompleteListener(t -> room.setValue(null));
                    }
                    @Override
                    public void onCancelled(@NonNull DatabaseError databaseError) {
                    }
                });


            }
        });

    }

    public void mOnClose(View v){
        //데이터 전달하기
        Intent intent = new Intent();
        intent.putExtra("result", "Close Popup");
        setResult(RESULT_OK, intent);
        //액티비티(팝업) 닫기
        finish();
    }


    @Override
    public boolean onTouchEvent(MotionEvent event) {
        //바깥레이어 클릭시 안닫히게
        if(event.getAction()==MotionEvent.ACTION_OUTSIDE){
            return false;
        }
        return true;
    }

    @Override
    public void onBackPressed() {
        //안드로이드 백버튼 막기
        return;
    }
}

