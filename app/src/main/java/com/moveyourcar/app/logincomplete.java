package com.moveyourcar.app;

import static com.moveyourcar.app.firstact.MESSAGES_CHILD;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Button;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class logincomplete extends AppCompatActivity {
    public static final String MESSAGES_CHILD = "messages";
    private FirebaseAuth mfirebaseAuth;
    private DatabaseReference mDatabaseRef;
    private String name;

    Button btn_complete;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_logincomplete);

        btn_complete = findViewById(R.id.btn_complete);

        btn_complete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(logincomplete.this ,getQR.class);
                startActivity(intent);
                finish();

                //자기 Chat방 생김 (새로 만들고 올때)
                mfirebaseAuth = FirebaseAuth.getInstance();
                mDatabaseRef = FirebaseDatabase.getInstance().getReference("moveyourcar");

                FirebaseUser firebaseUser = mfirebaseAuth.getCurrentUser();
                UserAccount account = new UserAccount();

                mDatabaseRef.child("MyChatRoom").child(firebaseUser.getUid()).addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                        if(dataSnapshot.exists()){ // 내 채팅방 있는지 여부 확인

                        } else { //내 채팅방이 없다면
                            FirebaseUser firebaseUser = mfirebaseAuth.getCurrentUser();
                            MyChatRoom myChatRoom = new MyChatRoom();
                            MyChatState myChatState = new MyChatState();

                            myChatState.setMy(firebaseUser.getUid()); //(my/other) 여부로 이중주차 했는지 안했는지 확인
                            myChatRoom.setMyidToken(firebaseUser.getUid());

                            mDatabaseRef.child("MyChatState").child(firebaseUser.getUid()).setValue(myChatState);
                            mDatabaseRef.child("MyChatRoom").child(firebaseUser.getUid()).setValue(myChatRoom);

                            mDatabaseRef.child("UserAccount").child(firebaseUser.getUid()).addValueEventListener(new ValueEventListener() {
                                @Override
                                public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                                    UserAccount group = dataSnapshot.getValue(UserAccount.class); // 차량번호 가져오기
                                    ChatMessage chatMessage = new ChatMessage();

                                    name = group.getCarnumber(); // 차량번호

                                    chatMessage.setName(name); // 채팅 name 부분에 내 차량번호 넣기
                                    chatMessage.setText("Chating Room"); // 채팅 text 부분에 텍스트 넣기

                                    //chatmessage 보내기
                                    mDatabaseRef.child("Chat").child(firebaseUser.getUid()).child(MESSAGES_CHILD)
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

    }
}