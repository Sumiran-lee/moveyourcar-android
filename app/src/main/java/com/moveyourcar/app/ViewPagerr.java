package com.moveyourcar.app;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;

public class ViewPagerr extends AppCompatActivity {

    private static final int NUM_PAGES = 8; //페이지 수
    private ViewPager2 pager;
    private FragmentStateAdapter pagerAdapter;
    private ImageButton mBtnclose;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_pager2);

        mBtnclose = findViewById(R.id.btn_close);
        mBtnclose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(ViewPagerr.this, home.class);
                startActivity(intent);
                finish();
            }
        });

        pager = findViewById(R.id.pager2);
        pagerAdapter = new ScreeSlidePagerAdapter(this);
        pager.setAdapter(pagerAdapter);

    }

    //뒤로가기 눌렀을때 처리
    // 뷰페이저2 동작하는 것과 상관 없으므로 (onBackPressed 메소드)생략 가능


    //페이저와 프래그먼트 이어주기
    private class ScreeSlidePagerAdapter extends FragmentStateAdapter {
        public ScreeSlidePagerAdapter(FragmentActivity fa) {
            super(fa);
        }

        @NonNull
        @Override
        public Fragment createFragment(int position) {
            //포지션마다 있을프레그먼트 설정
            if (position == 0) return new Ex001Fragment();
            else if (position == 1) return new Ex002Fragment();
            else if (position == 2) return new Ex003Fragment();
            else if (position == 3) return new Ex004Fragment();
            else if (position == 4) return new Ex005Fragment();
            else if (position == 5) return new Ex006Fragment();
            else if (position == 6) return new Ex007Fragment();
            else return new Ex008Fragment();
        }

        @Override
        public int getItemCount() {
            return NUM_PAGES; //페이지수지정
        }
    }

}
