package com.moveyourcar.app;

import android.app.Activity;
import android.content.Intent;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class Nav {

    public static void setup(Activity a, int selectedId) {
        a.findViewById(selectedId).setSelected(true);

        a.findViewById(R.id.nav_home).setOnClickListener(v -> {
            if (selectedId == R.id.nav_home) return;
            Intent intent = new Intent(a, home.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            a.startActivity(intent);
            a.overridePendingTransition(0, 0);
            a.finish();
        });

        a.findViewById(R.id.nav_profile).setOnClickListener(v -> {
            if (selectedId == R.id.nav_profile) return;
            a.startActivity(new Intent(a, profile.class));
            a.overridePendingTransition(0, 0);
        });

        a.findViewById(R.id.nav_chat).setOnClickListener(v -> openChat(a));
        a.findViewById(R.id.nav_parking).setOnClickListener(v -> openParkingState(a));
    }

    public static void openParkingState(Activity a) {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("moveyourcar");
        ref.child("UserParkingtime").child(user.getUid()).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    a.startActivity(new Intent(a, MainActivity3.class));
                } else {
                    TdsToast.info(a, "주차 정보가 없습니다.", Toast.LENGTH_LONG);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                TdsToast.error(a, "연결에 실패했어요. 잠시 후 다시 시도해주세요.");
            }
        });
    }

    public static void openChat(Activity a) {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;
        String uid = user.getUid();
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("moveyourcar");
        ref.child("MyChatState").child(uid).child("other").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot otherSnap) {
                if (!otherSnap.exists()) {
                    a.startActivity(new Intent(a, firstgochat.class));
                    return;
                }
                String firstparking = otherSnap.getValue(String.class);
                ref.child("MyChatRoom").child(firstparking).child("other").addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot roomSnap) {
                        String secondparking = roomSnap.exists() ? roomSnap.child("other").getValue(String.class) : null;
                        if (secondparking != null && secondparking.equals(uid)) {
                            Intent intent = new Intent(a, gochat.class);
                            intent.putExtra("firstparking", firstparking);
                            a.startActivity(intent);
                        } else {
                            a.startActivity(new Intent(a, firstgochat.class));
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                    }
                });
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                TdsToast.error(a, "연결에 실패했어요. 잠시 후 다시 시도해주세요.");
            }
        });
    }
}
