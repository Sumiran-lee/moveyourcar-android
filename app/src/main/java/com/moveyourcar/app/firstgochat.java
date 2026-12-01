package com.moveyourcar.app;

import static com.moveyourcar.app.firstact.MESSAGES_CHILD;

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

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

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

import java.util.Date;

import de.hdodenhof.circleimageview.CircleImageView;

public class firstgochat extends AppCompatActivity {

    //나의 채팅방 (우선주차 차주)

    private FirebaseRecyclerAdapter<ChatMessage, MessageViewHolder> mFirbaseAdapter;
    private  String name;
    public static final String MESSAGES_CHILD = "messages";
    private EditText mMessageEditText;
    private FirebaseUser mFirebaseUser;
    private FirebaseAuth mfirebaseAuth;
    private DatabaseReference mDatabaseRef;
    private String mUsername;
    private String mPhotoUrl;
    private View mpop;
    private ImageButton mBtnhome;
    private String carnumber;
    private TextView mcarnumber;

    public static class MessageViewHolder extends RecyclerView.ViewHolder{
        TextView messageName;
        TextView messageTextView;
        TextView myMessageTextView;
        TextView noticeTextView;
        View otherLayout;

        // 채팅 화면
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
        setContentView(R.layout.activity_firstgochat);

        //경로
        mfirebaseAuth = FirebaseAuth.getInstance();
        mDatabaseRef = FirebaseDatabase.getInstance().getReference("moveyourcar");

        mBtnhome = findViewById(R.id.btn_home);
        mBtnhome.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(firstgochat.this, home.class);
                finish();
            }
        });

        mcarnumber = findViewById(R.id.message_carnumber);
        FirebaseUser firebaseUser = mfirebaseAuth.getCurrentUser();

        mDatabaseRef.child("UserAccount").child(firebaseUser.getUid()).addValueEventListener(new ValueEventListener() {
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

        //플러스 팝업 창
        mpop = findViewById(R.id.send_textbutton);
        mpop.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(firstgochat.this, firstparking_pop.class);
                startActivity(intent);
            }
        });

        Intent intent = getIntent();
        String Date = intent.getStringExtra("Date");

        // 출차예정시간 변경 값 출력
        UserAccount account = new UserAccount();
        if (Date!=null && !Date.equals("날짜")) {
            ChatMessage chatMessage = new ChatMessage();
            mDatabaseRef.child("UserAccount").child(firebaseUser.getUid()).addValueEventListener(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                    UserAccount group = dataSnapshot.getValue(UserAccount.class);
                    ChatMessage chatMessage = new ChatMessage();

                    name = group.getCarnumber(); // 차량번호
                    chatMessage.setName(name);

                    chatMessage.setText("출차 예정 시간이 변경되었습니다");
                    mDatabaseRef.child("Chat").child(firebaseUser.getUid()).child(MESSAGES_CHILD)
                            .push()
                            .setValue(chatMessage);

                }
                @Override
                public void onCancelled(@NonNull DatabaseError databaseError) {
                }
            });

        }


        //직접 채팅 치기
        mMessageEditText = findViewById(R.id.message_edit);
        mMessageRecyclerView = findViewById(R.id.message_recycler_view);
        findViewById(R.id.send_button).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ChatMessage chatMessage = new ChatMessage(mMessageEditText.getText().toString(),
                        mUsername,mPhotoUrl, null);

                mDatabaseRef.child("Chat").child(firebaseUser.getUid()).child(MESSAGES_CHILD)
                        .push()
                        .setValue(chatMessage);
                mMessageEditText.setText("");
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

        Query query =   mDatabaseRef.child("Chat").child(firebaseUser.getUid()).child(MESSAGES_CHILD); //메세지 전체에 대한 내용을 얻겠다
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
                    holder.messageName.setText(model.getName());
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
}
