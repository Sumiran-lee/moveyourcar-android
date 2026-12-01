package com.moveyourcar.app;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.app.DatePickerDialog;
import android.app.Dialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.TextClock;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.ssomai.android.scalablelayout.ScalableLayout;

import java.util.Calendar;

public class MainActivity2 extends AppCompatActivity {
    private FirebaseAuth mfirebaseAuth;
    private DatabaseReference mDatabaseRef;
    private Button mBtndate,mBtntime, mBtnparking;
    private String carnumber;
    private TextView mEtcarum;
    DatePickerDialog datePickerDialog;
    TimePickerDialog timePickerDialog;
    TextView textView;
    TextClock textClock;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main2);

        // ScalableLayout의 사이즈를 400 x 200 으로 설정합니다.
        // 상대적인 단위로 pixel 이나 dp 단위가 아닙니다.
        ScalableLayout sl = new ScalableLayout(this, 400, 300);

        mfirebaseAuth = FirebaseAuth.getInstance();
        mDatabaseRef = FirebaseDatabase.getInstance().getReference("moveyourcar");
        mEtcarum = findViewById(R.id.text_carnumber);
        FirebaseUser firebaseUser = mfirebaseAuth.getCurrentUser();
        UserAccount userAccount = new UserAccount();
        mDatabaseRef.child("UserAccount").child(firebaseUser.getUid()).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                UserAccount group = dataSnapshot.getValue(UserAccount.class);

                //각각의 값 받아오기 get어쩌구 함수들은 UserAccount에서 지정한것
                carnumber = group.getCarnumber();

                //텍스트뷰에 받아온 문자열 대입하기
                mEtcarum.setText(carnumber);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                //Log.e("MainActivity", String.valueOf(databaseError.toException())); // 에러문 출력
            }
        });

        mBtndate = findViewById(R.id.btn_date);
        mBtntime = findViewById(R.id.btn_time);
        mBtnparking = findViewById(R.id.btn_parking);
        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
        chips = new View[]{findViewById(R.id.chip_1h), findViewById(R.id.chip_3h), findViewById(R.id.chip_morning)};
        chips[0].setOnClickListener(v -> pickChip(v, 1));
        chips[1].setOnClickListener(v -> pickChip(v, 3));
        chips[2].setOnClickListener(v -> pickChip(v, -1));
        mBtnparking.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                if (rawDate != null && rawTime != null) {

                    // 저장은 기존 형식 그대로 ("11월 30일", "18시 30분")
                    String strDate = rawDate;
                    String strTime = rawTime;

                    //파이어베이스에  UsrParkingtime 테이블 만들어서 같은 uid에 삽입
                    FirebaseUser firebaseUser = mfirebaseAuth.getCurrentUser();
                    UserParkingtime userParkingtime = new UserParkingtime();
                    MyParkingtime myParkingtime = new MyParkingtime();
                    //상대방 보여줄거
                    userParkingtime.setDate(strDate);
                    userParkingtime.setTime(strTime);
                    //내가 보는거
                    myParkingtime.setDate(strDate);
                    myParkingtime.setTime(strTime);

                    mDatabaseRef.child("MyParkingtime").child(firebaseUser.getUid()).setValue(myParkingtime);
                    mDatabaseRef.child("UserParkingtime").child(firebaseUser.getUid()).setValue(userParkingtime);

                    Intent intent = new Intent(MainActivity2.this ,MainActivity3.class);
                    startActivity(intent);
                    finish();

                } else {
                    // 이메일과 비밀번호가 공백인 경우
                    TdsToast.info(MainActivity2.this, "출차예정시간을 모두 입력해주세요.", Toast.LENGTH_LONG);
                }

            }
        });

    }


    private View[] chips;
    private String rawDate, rawTime; // 저장용 값 (화면에는 "오늘 · 11월 30일", "오후 6:30" 으로 보여줌)

    private void setDate(int month, int day) {
        rawDate = month + "월 " + day + "일";
        mBtndate.setText(TimeText.date(rawDate));
    }

    private void setTime(int hour, int minute) {
        rawTime = String.format(java.util.Locale.KOREA, "%02d시 %02d분", hour, minute);
        mBtntime.setText(TimeText.time(rawTime));
    }

    // 지금 고른 칸만 파란 밑줄 + 파란 라벨
    private void markActive(boolean time) {
        mBtndate.setSelected(!time);
        findViewById(R.id.label_date).setSelected(!time);
        mBtntime.setSelected(time);
        findViewById(R.id.label_time).setSelected(time);
    }

    private void pickChip(View chip, int hours) {
        Calendar c = Calendar.getInstance();
        if (hours > 0) {
            c.add(Calendar.HOUR_OF_DAY, hours);
        } else {
            c.add(Calendar.DAY_OF_MONTH, 1);
            c.set(Calendar.HOUR_OF_DAY, 8);
            c.set(Calendar.MINUTE, 0);
        }
        setDate(c.get(Calendar.MONTH) + 1, c.get(Calendar.DAY_OF_MONTH));
        setTime(c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE));
        markActive(true);
        for (View v : chips) v.setSelected(v == chip);
    }

    private void clearChips() {
        for (View v : chips) v.setSelected(false);
    }

    public void onClick(View view) {
        if (view == mBtndate) {
            final Calendar c = Calendar.getInstance();
            int mYear = c.get(Calendar.YEAR);
            int mMonth = c.get(Calendar.MONTH);
            int mDay = c.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                    new DatePickerDialog.OnDateSetListener() {
                        @Override
                        public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
                            setDate(month + 1, dayOfMonth);
                            markActive(false);
                            clearChips();
                        }
                    }, mYear, mMonth, mDay);
            datePickerDialog.show();
        }

        if (view == mBtntime) {
            final Calendar c = Calendar.getInstance();
            int mHour = c.get(Calendar.HOUR_OF_DAY);
            int mMinute = c.get(Calendar.MINUTE);

            TimePickerDialog timePickerDialog = new TimePickerDialog(this,
                    new TimePickerDialog.OnTimeSetListener() {
                        @Override
                        public void onTimeSet(TimePicker view, int hourOfDay, int minute) {
                            setTime(hourOfDay, minute);
                            markActive(true);
                            clearChips();
                        }
                    }, mHour, mMinute, false);
            timePickerDialog.show();
        }

    }


}