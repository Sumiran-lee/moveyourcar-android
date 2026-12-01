package com.moveyourcar.app;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Environment;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import com.moveyourcar.app.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;

public class getQR extends AppCompatActivity {

    private Bitmap bmp;
    private FirebaseAuth mfirebaseAuth;
    private DatabaseReference mDatabaseRef;


    Button button, goparking;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_get_qr);
        findViewById(R.id.button).setOnClickListener(mClickListner);
        findViewById(R.id.button2).setOnClickListener(mClickListner2);

        mfirebaseAuth = FirebaseAuth.getInstance();
        mDatabaseRef = FirebaseDatabase.getInstance().getReference("moveyourcar");

        goparking = findViewById(R.id.goparking);
        goparking.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(getQR.this ,ViewPager.class);
                startActivity(intent);
                finish();


            }
        });

        button = findViewById(R.id.button);

    }

    View.OnClickListener mClickListner = new View.OnClickListener(){
        public void onClick(View view){
            //클릭했을 때 일어날 이벤트
            //Toast.makeText(getApplicationContext(), "test", Toast.LENGTH_SHORT).show();


            FirebaseUser firebaseUser = mfirebaseAuth.getCurrentUser();
            UserAccount account = new UserAccount();
            account.setIdToken(firebaseUser.getUid());

            bmp=generateQRCode(firebaseUser.getUid());
            ImageView imageView = (ImageView) findViewById(R.id.img);
            imageView.setImageBitmap(bmp);

        }
    };

    View.OnClickListener mClickListner2 = new View.OnClickListener(){
        public void onClick(View view){
            //클릭했을 때 일어날 이벤트
            //Toast.makeText(getApplicationContext(), "test", Toast.LENGTH_SHORT).show();


            if(bmp==null) return;
            SaveBitmapToFileCache(bmp, Environment.getExternalStorageDirectory().toString(),"test.bmp");
            TdsToast.info(getApplicationContext(), Environment.getExternalStorageDirectory().toString());

        }
    };

    private static Bitmap generateQRCode(String contents) {
        Bitmap bitmap = null;

        try {
            QRCodeWriter qrCodeWriter = new QRCodeWriter();
            bitmap = toBitmap(qrCodeWriter.encode(contents, BarcodeFormat.QR_CODE, 200, 200));
        } catch (WriterException e) {
            e.printStackTrace();
        }

        return bitmap;
    }

    private static Bitmap toBitmap(BitMatrix matrix) {
        int height = matrix.getHeight();
        int width = matrix.getWidth();
        Bitmap bmp = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565);
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                bmp.setPixel(x, y, matrix.get(x, y) ? Color.BLACK : Color.WHITE);
            }
        }
        return bmp;
    }

    private static void SaveBitmapToFileCache(Bitmap bitmap, String strFilePath, String filename) {



        File file = new File(strFilePath);



        if (!file.exists())

            file.mkdirs();



        File fileCacheItem = new File(strFilePath +"/"+ filename);

        OutputStream out = null;



        try {

            fileCacheItem.createNewFile();

            out = new FileOutputStream(fileCacheItem);



            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, out);

        } catch (Exception e) {

            e.printStackTrace();

        } finally {

            try {

                out.close();

            } catch (IOException e) {

                e.printStackTrace();

            }

        }

    }



}
