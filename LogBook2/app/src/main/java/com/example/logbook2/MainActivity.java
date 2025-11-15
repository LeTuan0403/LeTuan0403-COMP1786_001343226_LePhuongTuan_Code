package com.example.logbook2;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private ImageView imageView;
    private Button btnNext, btnPrevious;
    private TextView tvImageCounter;
    private ArrayList<Integer> imageList = new ArrayList<>();
    private int currentIndex = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Link views from the layout
        imageView = findViewById(R.id.imageView);
        btnNext = findViewById(R.id.btnNext);
        btnPrevious = findViewById(R.id.btnPrevious);
        tvImageCounter = findViewById(R.id.tvImageCounter);

        // Load images automatically
        loadImagesAutomatically();

        // Display the first image and update the counter
        if (!imageList.isEmpty()) {
            imageView.setImageResource(imageList.get(currentIndex));
            updateImageCounter();
        }

        // Next button: move to the next image
        btnNext.setOnClickListener(v -> {
            if (!imageList.isEmpty()) {
                currentIndex = (currentIndex + 1) % imageList.size(); // loop to the first when reaching the end
                imageView.setImageResource(imageList.get(currentIndex));
                updateImageCounter();
            }
        });

        // Previous button: move to the previous image
        btnPrevious.setOnClickListener(v -> {
            if (!imageList.isEmpty()) {
                currentIndex = (currentIndex - 1 + imageList.size()) % imageList.size(); // loop to the last when going backward
                imageView.setImageResource(imageList.get(currentIndex));
                updateImageCounter();
            }
        });
    }

    // Automatically load images named img1, img2, ...
    private void loadImagesAutomatically() {
        for (int i = 1; i <= 50; i++) {
            int resId = getResources().getIdentifier("img" + i, "drawable", getPackageName());
            if (resId != 0) {
                imageList.add(resId); // add image if it exists
            } else {
                break; // stop when no more images found
            }
        }
    }

    // Update image counter (e.g., 3/10)
    private void updateImageCounter() {
        String text = (currentIndex + 1) + "/" + imageList.size();
        tvImageCounter.setText(text);
    }
}
