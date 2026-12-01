package com.moveyourcar.app;

import static com.moveyourcar.app.firstact.MESSAGES_CHILD;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.MotionEvent;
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

public class home extends AppCompatActivity {

    public static final String MESSAGES_CHILD = "messages";

    private String name;
    private FirebaseAuth mfirebaseAuth;
    private DatabaseReference mDatabaseRef;
    private String firstparking; // 우선주차
    private String secondparking; // 이중주차
    Button home_parking, home_secondary;
    View btn_help, cardIdle, cardParked, layoutPartner;
    TextView textGreeting, textStatus, textStatusSub;
    TextView textCardTitle, textCardAmpm, textCardTime, textCardDate, textCardLock, textPartnerCar, textCardChip;
    androidx.appcompat.widget.AppCompatImageView iconStatus;

    // 홈 화면 주차 상태
    private static final int STATE_NONE = 0;             // 주차 안 함
    private static final int STATE_PRIORITY = 1;         // 우선주차 (혼자)
    private static final int STATE_PRIORITY_DOUBLED = 2; // 우선주차 + 뒤에 이중주차 당함
    private static final int STATE_DOUBLE = 3;           // 내가 이중주차
    private int parkState = STATE_NONE;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        mfirebaseAuth = FirebaseAuth.getInstance();
        mDatabaseRef = FirebaseDatabase.getInstance().getReference("moveyourcar");
        FirebaseUser firebaseUser = mfirebaseAuth.getCurrentUser();
        UserAccount account = new UserAccount();

        //시작했을 때 채팅방 있는지 확인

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

        // 파란 카드 버튼: 상태에 따라 주차하러 가기 / 변경 / 채팅하기
        home_parking = findViewById(R.id.home_parking);
        home_secondary = findViewById(R.id.home_secondary);
        cardIdle = findViewById(R.id.card_idle);
        cardParked = findViewById(R.id.card_parked);
        layoutPartner = findViewById(R.id.layout_partner);
        textCardTitle = findViewById(R.id.text_card_title);
        textCardAmpm = findViewById(R.id.text_card_ampm);
        textCardTime = findViewById(R.id.text_card_time);
        textCardDate = findViewById(R.id.text_card_date);
        textCardLock = findViewById(R.id.text_card_lock);
        textCardChip = findViewById(R.id.text_card_chip);
        textPartnerCar = findViewById(R.id.text_partner_car);

        // 우선주차 + 이중주차 당함: 변경 (뒤차에게 채팅으로 알림이 가는 기존 팝업 사용)
        home_secondary.setOnClickListener(v -> startActivity(new Intent(home.this, reschedule_pop.class)));

        home_parking.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                if (parkState == STATE_PRIORITY) {
                    // 우선주차(혼자): 출차 예정시간 변경
                    startActivity(new Intent(home.this, MainActivity2.class));
                    return;
                }
                if (parkState == STATE_PRIORITY_DOUBLED || parkState == STATE_DOUBLE) {
                    Nav.openChat(home.this);
                    return;
                }

                mfirebaseAuth = FirebaseAuth.getInstance();
                mDatabaseRef = FirebaseDatabase.getInstance().getReference("moveyourcar");
                FirebaseUser firebaseUser = mfirebaseAuth.getCurrentUser();
                UserAccount userAccount = new UserAccount();
                UserParkingtime userParkingtime = new UserParkingtime();

                //출차예정시간 입력 여부 확인
                mDatabaseRef.child("UserParkingtime").child(firebaseUser.getUid()).addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                        if(dataSnapshot.exists()){

                            // 이미 출차 예정시간이 있으면 (상태 로딩 전 클릭) 바로 변경 화면으로
                            startActivity(new Intent(home.this, MainActivity2.class));

                        } else {

                            //출차예정시간이 존재 하지 않으면 주차하기 가능
                            mDatabaseRef.child("MyChatRoom").child(firebaseUser.getUid()).child("other").addListenerForSingleValueEvent(new ValueEventListener() {
                                @Override
                                public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                                    if (dataSnapshot.exists()) {

                                        //이중주차 차량과 매칭되어있으면

                                        TdsToast.info(home.this, "채팅 중 입니다 채팅을 종료해주세요 .", Toast.LENGTH_LONG);

                                    }else{

                                        //이중주차 차량 없으면
                                        Intent intent = new Intent(home.this, MainActivity1.class);
                                        startActivity(intent);
                                        finish();
                                    }
                                }
                                @Override
                                public void onCancelled(@NonNull DatabaseError error) {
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

        //도움말
        btn_help = findViewById(R.id.btn_help);
        btn_help.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(home.this , whatis.class);
                startActivity(intent);

            }
        });

        Nav.setup(this, R.id.nav_home);

        textGreeting = findViewById(R.id.text_greeting);
        textStatus = findViewById(R.id.text_status);
        textStatusSub = findViewById(R.id.text_status_sub);
        iconStatus = findViewById(R.id.icon_status);

        mDatabaseRef.child("UserAccount").child(firebaseUser.getUid()).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                UserAccount group = dataSnapshot.getValue(UserAccount.class);
                if (group != null && group.getCarnumber() != null) {
                    textGreeting.setText(group.getCarnumber() + " 차주님");
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;
        String uid = user.getUid();
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("moveyourcar");

        ref.child("UserParkingtime").child(uid).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                UserParkingtime myTime = snapshot.getValue(UserParkingtime.class);
                if (myTime != null) {
                    // 우선주차: 뒤에 이중주차한 차가 있는지 확인
                    ref.child("MyChatRoom").child(uid).child("other").child("other").addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot roomSnap) {
                            String secondUid = roomSnap.getValue(String.class);
                            if (secondUid == null) {
                                showPriority(myTime);
                                return;
                            }
                            ref.child("UserAccount").child(secondUid).addListenerForSingleValueEvent(new ValueEventListener() {
                                @Override
                                public void onDataChange(@NonNull DataSnapshot accSnap) {
                                    UserAccount acc = accSnap.getValue(UserAccount.class);
                                    showPriorityDoubled(myTime, acc != null ? acc.getCarnumber() : null);
                                }

                                @Override
                                public void onCancelled(@NonNull DatabaseError error) {
                                    showPriorityDoubled(myTime, null);
                                }
                            });
                        }

                        @Override
                        public void onCancelled(@NonNull DatabaseError error) {
                            showPriority(myTime);
                        }
                    });
                } else {
                    checkDoubleParking(ref, uid);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
            }
        });
    }

    // 내 출차 시간이 없으면: 내가 이중주차한 상태인지 확인 (Nav.openChat 과 같은 기준)
    private void checkDoubleParking(DatabaseReference ref, String uid) {
        ref.child("MyChatState").child(uid).child("other").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot otherSnap) {
                String firstUid = otherSnap.getValue(String.class);
                if (firstUid == null) {
                    showNone();
                    return;
                }
                ref.child("MyChatRoom").child(firstUid).child("other").child("other").addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot roomSnap) {
                        if (!uid.equals(roomSnap.getValue(String.class))) {
                            showNone();
                            return;
                        }
                        ref.child("UserParkingtime").child(firstUid).addListenerForSingleValueEvent(new ValueEventListener() {
                            @Override
                            public void onDataChange(@NonNull DataSnapshot timeSnap) {
                                UserParkingtime frontTime = timeSnap.getValue(UserParkingtime.class);
                                ref.child("UserAccount").child(firstUid).addListenerForSingleValueEvent(new ValueEventListener() {
                                    @Override
                                    public void onDataChange(@NonNull DataSnapshot accSnap) {
                                        UserAccount acc = accSnap.getValue(UserAccount.class);
                                        showDouble(frontTime, acc != null ? acc.getCarnumber() : null);
                                    }

                                    @Override
                                    public void onCancelled(@NonNull DatabaseError error) {
                                        showDouble(frontTime, null);
                                    }
                                });
                            }

                            @Override
                            public void onCancelled(@NonNull DatabaseError error) {
                            }
                        });
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        showNone();
                    }
                });
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                showNone();
            }
        });
    }

    // ---- 화면 상태별 표시 ----

    // 상단 상태 카드용 짧은 표기: 오늘이면 "오후 6:30", 아니면 "11월 24일 오후 6:30"
    private String shortWhen(UserParkingtime t) {
        String time = t.getTime() != null ? t.getTime() : "";
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("(\\d{1,2})시\\s*(\\d{1,2})분").matcher(time);
        if (m.find()) {
            int h = Integer.parseInt(m.group(1));
            int min = Integer.parseInt(m.group(2));
            time = (h < 12 ? "오전 " : "오후 ") + (h % 12 == 0 ? 12 : h % 12) + String.format(java.util.Locale.KOREA, ":%02d", min);
        }
        java.util.Calendar c = java.util.Calendar.getInstance();
        String today = (c.get(java.util.Calendar.MONTH) + 1) + "월 " + c.get(java.util.Calendar.DAY_OF_MONTH) + "일";
        String date = t.getDate() != null ? t.getDate() : "";
        return date.isEmpty() || date.equals(today) ? time : date + " " + time;
    }

    private void showNone() {
        parkState = STATE_NONE;
        setDoubleLook(false);
        setStatus("주차 중이 아니에요", "주차하면 출차 예정시간이 여기 보여요", R.color.tds_ink, R.color.tds_disabled);
        cardIdle.setVisibility(View.VISIBLE);
        cardParked.setVisibility(View.GONE);
        home_secondary.setVisibility(View.GONE);
        home_parking.setText("주차하러 가기");
    }

    private void showPriority(UserParkingtime t) {
        parkState = STATE_PRIORITY;
        setDoubleLook(false);
        setStatus("주차 중이에요", shortWhen(t) + " 출차 예정", R.color.tds_ink, R.color.tds_primary);
        showParkedCard("출차 예정이에요", t, null);
        layoutPartner.setVisibility(View.GONE);
        textCardLock.setVisibility(View.GONE);
        home_secondary.setVisibility(View.GONE);
        home_parking.setText("변경");
    }

    private void showPriorityDoubled(UserParkingtime t, String secondCar) {
        parkState = STATE_PRIORITY_DOUBLED;
        setDoubleLook(false);
        setStatus("주차 중이에요", "1대 이중주차 중 · " + shortWhen(t), R.color.tds_ink, R.color.tds_primary);
        showParkedCard("출차 예정이에요", t, null);
        textPartnerCar.setText(secondCar != null ? secondCar : "이중주차 차량");
        layoutPartner.setVisibility(View.VISIBLE);
        textCardLock.setVisibility(View.GONE);
        home_secondary.setVisibility(View.VISIBLE);
        home_parking.setText("채팅하기");
    }

    private void showDouble(UserParkingtime frontTime, String frontCar) {
        parkState = STATE_DOUBLE;
        setDoubleLook(true);
        String car = frontCar != null ? frontCar : "앞차";
        String when = frontTime != null ? shortWhen(frontTime) + " 출차" : "출차 시간 미정";
        setStatus("이중주차 중이에요", "앞차 " + (frontCar != null ? frontCar + " · " : "") + when, R.color.tds_ink, R.color.tds_primary);
        showParkedCard("앞차 출차 예정시간", frontTime, frontCar != null ? car : null);
        layoutPartner.setVisibility(View.GONE);
        textCardLock.setVisibility(View.GONE);
        home_secondary.setVisibility(View.GONE);
        home_parking.setText("채팅하기");
    }

    // 상단 상태 아이콘 + 카드 뱃지: 이중주차일 때만 다르게
    private void setDoubleLook(boolean isDouble) {
        iconStatus.setImageResource(isDouble ? R.drawable.ic_tb_double_parking : R.drawable.ic_tb_parking);
        textCardChip.setVisibility(isDouble ? View.VISIBLE : View.GONE);
    }

    private void setStatus(String title, String sub, int titleColor, int iconColor) {
        textStatus.setText(title);
        textStatus.setTextColor(androidx.core.content.ContextCompat.getColor(this, titleColor));
        textStatusSub.setText(sub);
        androidx.core.widget.ImageViewCompat.setImageTintList(iconStatus, android.content.res.ColorStateList.valueOf(androidx.core.content.ContextCompat.getColor(this, iconColor)));
    }

    // 파란 카드: 제목 + 큰 시간 + 날짜
    private void showParkedCard(String title, UserParkingtime t, String carPrefix) {
        cardIdle.setVisibility(View.GONE);
        cardParked.setVisibility(View.VISIBLE);
        textCardTitle.setText(title);

        if (t == null) {
            textCardAmpm.setVisibility(View.GONE);
            textCardTime.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 28);
            textCardTime.setText("시간 미정");
            textCardDate.setText(carPrefix != null ? carPrefix : "");
            return;
        }

        // 저장 형식 "18시 30분" → "오후" + "6:30"
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("(\\d{1,2})시\\s*(\\d{1,2})분").matcher(t.getTime() != null ? t.getTime() : "");
        if (m.find()) {
            int h = Integer.parseInt(m.group(1));
            int min = Integer.parseInt(m.group(2));
            int h12 = h % 12 == 0 ? 12 : h % 12;
            textCardAmpm.setText(h < 12 ? "오전" : "오후");
            textCardAmpm.setVisibility(View.VISIBLE);
            textCardTime.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 40);
            textCardTime.setText(String.format(java.util.Locale.KOREA, "%d:%02d", h12, min));
        } else {
            textCardAmpm.setVisibility(View.GONE);
            textCardTime.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 28);
            textCardTime.setText(t.getTime());
        }

        // 저장 형식 "11월 23일" → 오늘이면 "오늘 · 11월 23일"
        java.util.Calendar c = java.util.Calendar.getInstance();
        String today = (c.get(java.util.Calendar.MONTH) + 1) + "월 " + c.get(java.util.Calendar.DAY_OF_MONTH) + "일";
        String date = t.getDate() != null ? t.getDate() : "";
        if (date.equals(today)) date = "오늘 · " + date;
        textCardDate.setText(carPrefix != null ? carPrefix + " · " + date : date);
    }
}