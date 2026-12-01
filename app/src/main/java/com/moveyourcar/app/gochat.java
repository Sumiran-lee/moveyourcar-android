package com.moveyourcar.app;

import static com.moveyourcar.app.firstact.MESSAGES_CHILD;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import com.firebase.ui.database.FirebaseRecyclerAdapter;
import com.firebase.ui.database.FirebaseRecyclerOptions;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import de.hdodenhof.circleimageview.CircleImageView;

public class gochat extends AppCompatActivity {

    //이중주차채팅

    private FirebaseRecyclerAdapter<ChatMessage, MessageViewHolder> mFirbaseAdapter;
    public static final String MESSAGES_CHILD = "messages";
    private DatabaseReference mDatabaseRef;
    private EditText mMessageEditText;
    private FirebaseAuth mfirebaseAuth;
    private FirebaseUser mFirebaseUser;
    private View mpop;
    private ImageButton mBtnhome;
    private String mUsername;
    private String mPhotoUrl;
    private TextView mcarnumber;
    private String carnumber;

    public static class MessageViewHolder extends RecyclerView.ViewHolder{
        TextView messageName;
        TextView messageTextView;
        TextView myMessageTextView;
        TextView noticeTextView;
        View otherLayout;

        public MessageViewHolder(@NonNull View itemView) {
            super(itemView);
            messageName = itemView.findViewById(R.id.nameTextView);
            messageTextView = itemView.findViewById(R.id.messageTextView);
            myMessageTextView = itemView.findViewById(R.id.myMessageTextView);
            noticeTextView = itemView.findViewById(R.id.noticeTextView);
            otherLayout = itemView.findViewById(R.id.otherLayout);
        }
    }

    private RecyclerView mMessageRecyclerView;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gochat);

        // 우선주차 차량
        Intent intent = getIntent();
        String firstparking = intent.getStringExtra("firstparking");

        mfirebaseAuth = FirebaseAuth.getInstance();
        mDatabaseRef = FirebaseDatabase.getInstance().getReference("moveyourcar");
        FirebaseUser firebaseUser = mfirebaseAuth.getCurrentUser();

        mBtnhome = findViewById(R.id.btn_home);
        mBtnhome.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(gochat.this, home.class);
                startActivity(intent);
                finish();
            }
        });

        mcarnumber = findViewById(R.id.message_carnumber);

        mDatabaseRef.child("UserAccount").child(firstparking).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                UserAccount group = dataSnapshot.getValue(UserAccount.class);

                carnumber = group.getCarnumber();

                mcarnumber.setText(carnumber);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {

            }
        });


        mpop = findViewById(R.id.bar_front_time);
        mpop.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(gochat.this, secondparking_pop.class);
                startActivity(intent);
            }
        });

        UserAccount account = new UserAccount();
        mDatabaseRef = FirebaseDatabase.getInstance().getReference("moveyourcar"); //시작지점
        mMessageEditText = findViewById(R.id.message_edit);
        mMessageRecyclerView = findViewById(R.id.message_recycler_view);

        findViewById(R.id.send_button).setOnClickListener(view -> { //쓴거 데이터 베이스에 저장
            String text = mMessageEditText.getText().toString().trim();
            if (text.isEmpty()) return;
            sendMessage(firstparking, text);
            mMessageEditText.setText("");
        });
        // 빠른 답장: 누르면 바로 보내기
        findViewById(R.id.quick_now).setOnClickListener(v -> sendMessage(firstparking, "지금 나갈게요"));
        findViewById(R.id.quick_10m).setOnClickListener(v -> sendMessage(firstparking, "10분만 기다려주세요"));

        // 상단 고정: 앞차 출차 예정시간
        TextView frontTime = findViewById(R.id.text_front_time);
        mDatabaseRef.child("UserParkingtime").child(firstparking).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                UserParkingtime t = snapshot.getValue(UserParkingtime.class);
                if (t == null) { frontTime.setText("미정"); return; }
                String day = TimeText.day(t.getDate());
                frontTime.setText(("오늘".equals(day) ? "" : day + " ") + TimeText.time(t.getTime()));
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
            }
        });

        mfirebaseAuth = FirebaseAuth.getInstance();
        mFirebaseUser = mfirebaseAuth.getCurrentUser(); //로그인 되어있는지
        if(mFirebaseUser == null) { //로그인 안되어있으면
            startActivity(new Intent(this, login.class));
            finish();
            return;
        }else{ //로그인 되어있으면

            mDatabaseRef.child("UserAccount").child(firebaseUser.getUid()).addValueEventListener(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                    UserAccount group = dataSnapshot.getValue(UserAccount.class);

                    mUsername = group.getCarnumber();
                    if (mFirbaseAdapter != null) mFirbaseAdapter.notifyDataSetChanged();
                }

                @Override
                public void onCancelled(@NonNull DatabaseError databaseError) {
                    //Log.e("MainActivity", String.valueOf(databaseError.toException())); // 에러문 출력
                }
            });

            if(mFirebaseUser.getPhotoUrl()!=null) {
                mPhotoUrl = mFirebaseUser.getPhotoUrl().toString();
            }
        }

        Query query =  mDatabaseRef.child("Chat").child(firstparking).child(MESSAGES_CHILD); //메세지 전체에 대한 내용을 얻겠다
        FirebaseRecyclerOptions<ChatMessage> options = new FirebaseRecyclerOptions.Builder<ChatMessage>()
                .setQuery(query, ChatMessage.class)
                .build();


        mFirbaseAdapter = new FirebaseRecyclerAdapter<ChatMessage, MessageViewHolder>(options) {
            @Override
            protected void onBindViewHolder(@NonNull MessageViewHolder holder, int position, @NonNull ChatMessage model) {
                String text = model.getText();
                boolean notice = "Chating Room".equals(text);
                boolean mine = !notice && model.getName() != null && model.getName().equals(mUsername);
                holder.noticeTextView.setVisibility(notice ? View.VISIBLE : View.GONE);
                holder.otherLayout.setVisibility(!notice && !mine ? View.VISIBLE : View.GONE);
                holder.myMessageTextView.setVisibility(mine ? View.VISIBLE : View.GONE);
                if (notice) {
                    holder.noticeTextView.setText("채팅방이 열렸어요");
                } else if (mine) {
                    holder.myMessageTextView.setText(text);
                } else {
                    holder.messageName.setVisibility(View.GONE);
                    holder.messageTextView.setText(text);
                }
            }

            @NonNull
            @Override
            public MessageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
                View view = LayoutInflater.from(parent.getContext())
                        .inflate(R.layout.item_message,parent,false);
                return new MessageViewHolder(view);
            }
        };

        //리사이클러뷰 세팅
        LinearLayoutManager lm = new LinearLayoutManager(this);
        lm.setStackFromEnd(true);
        mMessageRecyclerView.setLayoutManager(lm);
        mMessageRecyclerView.setAdapter(mFirbaseAdapter);
    }

    @Override
    protected void onStart() {
        super.onStart();
        mFirbaseAdapter.startListening();
    }

    @Override
    protected void onStop() {
        super.onStop();
        mFirbaseAdapter.startListening();
    }

    private void sendMessage(String room, String text) {
        ChatMessage chatMessage = new ChatMessage(text, mUsername, mPhotoUrl, null); // 아이디 새로 push한다 지정안함
        mDatabaseRef.child("Chat").child(room).child(MESSAGES_CHILD).push().setValue(chatMessage);
    }
}
