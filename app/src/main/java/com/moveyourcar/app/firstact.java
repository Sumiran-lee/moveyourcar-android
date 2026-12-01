package com.moveyourcar.app;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

// 앱 첫 화면: 로그인돼 있으면 바로 홈으로, 아니면 소개 화면 + 시작하기(로그인)
public class firstact extends AppCompatActivity {
    public static final String MESSAGES_CHILD = "messages";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            ensureMyChatRoom(user);
            startActivity(new Intent(this, home.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_firstact);
        findViewById(R.id.btn_start).setOnClickListener(v -> {
            startActivity(new Intent(firstact.this, login.class));
            finish();
        });
    }

    // 내 채팅방이 없으면 만들고 첫 메시지를 남긴다 (기존 동작 유지)
    private void ensureMyChatRoom(FirebaseUser user) {
        DatabaseReference db = FirebaseDatabase.getInstance().getReference("moveyourcar");
        String uid = user.getUid();

        db.child("MyChatRoom").child(uid).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) return;

                MyChatRoom myChatRoom = new MyChatRoom();
                MyChatState myChatState = new MyChatState();
                myChatState.setMy(uid); //(my/other) 여부로 이중주차 했는지 안했는지 확인
                myChatRoom.setMyidToken(uid);

                db.child("MyChatState").child(uid).setValue(myChatState);
                db.child("MyChatRoom").child(uid).setValue(myChatRoom);

                db.child("UserAccount").child(uid).addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snap) {
                        UserAccount group = snap.getValue(UserAccount.class);
                        if (group == null) return;

                        ChatMessage chatMessage = new ChatMessage();
                        chatMessage.setName(group.getCarnumber()); // 채팅 name 부분에 내 차량번호
                        chatMessage.setText("Chating Room");
                        db.child("Chat").child(uid).child(MESSAGES_CHILD).push().setValue(chatMessage);
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                    }
                });
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
            }
        });
    }
}
