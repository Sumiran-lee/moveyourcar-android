package com.moveyourcar.app;

import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;

public class whatis extends AppCompatActivity {

    private ImageButton mBtnclose, mBtninfor, mBtnintro;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_whatis);

        mBtnclose = findViewById(R.id.btn_close);
        mBtnclose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                Intent intent = new Intent(whatis.this, home.class);
                startActivity(intent);
                finish();

            }
        });

        mBtninfor = findViewById(R.id.btn_infor);
        mBtninfor.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                Intent intent = new Intent(whatis.this, ViewPagerr.class);
                startActivity(intent);
                finish();
            }
        });

        mBtnintro = findViewById(R.id.btn_intro);
        mBtnintro.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                Intent intent = new Intent(whatis.this, ViewPager.class);
                startActivity(intent);
                finish();

            }
        });


    }
}