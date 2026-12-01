package com.moveyourcar.app;

import android.app.Activity;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TimePicker;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.Calendar;


public class reschedule_pop extends Activity {

    public static final String MESSAGES_CHILD = "messages";
    private DatabaseReference mFirebaseDatabaseReference;
    private EditText mMessageEditText;

    private Button mBtndate,mBtntime, mBtnparking;
    private FirebaseAuth mfirebaseAuth;
    private DatabaseReference mDatabaseRef;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        //타이틀바 없애기
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.reschedule_pop);

        mBtndate = findViewById(R.id.btn_date);
        mBtntime = findViewById(R.id.btn_time);
        mBtnparking = findViewById(R.id.btn_parking);
        mBtnparking.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                if (mBtndate.getText().length() > 0 && mBtntime.getText().length() > 0) {

                    String strDate = mBtndate.getText().toString();
                    String strTime = mBtntime.getText().toString();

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

                    String Date = strDate;
                    String Time = strTime;

                    mfirebaseAuth = FirebaseAuth.getInstance();
                    mFirebaseDatabaseReference = FirebaseDatabase.getInstance().getReference("moveyourcar");

                    mDatabaseRef.child("MyParkingtime").child(firebaseUser.getUid()).setValue(myParkingtime);
                    mDatabaseRef.child("UserParkingtime").child(firebaseUser.getUid()).setValue(userParkingtime);

                    Intent intent = new Intent(reschedule_pop.this ,firstgochat.class);
                    intent.putExtra("Date", Date);
                    intent.putExtra("Time", Time);
                    startActivity(intent);
                    finish();

                } else {
                    // 이메일과 비밀번호가 공백인 경우
                    TdsToast.info(reschedule_pop.this, "출차예정시간을 모두 입력해주세요.", Toast.LENGTH_LONG);
                }

            }
        });

        mfirebaseAuth = FirebaseAuth.getInstance();
        mDatabaseRef = FirebaseDatabase.getInstance().getReference("moveyourcar");
        FirebaseUser firebaseUser = mfirebaseAuth.getCurrentUser();
        UserAccount userAccount = new UserAccount();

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
                            mBtndate.setText(month + 1 + "월 " + dayOfMonth+'일');
                        }
                    }, mYear, mMonth, mDay);
            datePickerDialog.show();
        }

        if (view == mBtntime) {
            final Calendar c = Calendar.getInstance();
            int mHour = c.get(Calendar.HOUR);
            int mMinute = c.get(Calendar.MINUTE);

            TimePickerDialog timePickerDialog = new TimePickerDialog(this,
                    new TimePickerDialog.OnTimeSetListener() {
                        @Override
                        public void onTimeSet(TimePicker view, int hourOfDay, int minute) {
                            mBtntime.setText(String.format("%02d시 %02d분", hourOfDay, minute));
                        }
                    }, mHour, mMinute, false);
            timePickerDialog.show();
        }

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

