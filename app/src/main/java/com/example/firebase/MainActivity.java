package com.example.firebase;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.firebase.adapters.MovieAdapter;
import com.example.firebase.models.Movie;
import com.example.firebase.models.Showtime;
import com.example.firebase.models.Theater;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private RecyclerView rvMovies;
    private MovieAdapter movieAdapter;
    private List<Movie> movieList;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private FloatingActionButton fabLogout;
    private Button btnTestNotify;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        rvMovies = findViewById(R.id.rvMovies);
        fabLogout = findViewById(R.id.fabLogout);
        btnTestNotify = findViewById(R.id.btnTestNotify);

        movieList = new ArrayList<>();
        movieAdapter = new MovieAdapter(movieList);
        rvMovies.setLayoutManager(new LinearLayoutManager(this));
        rvMovies.setAdapter(movieAdapter);

        loadMovies();

        fabLogout.setOnClickListener(v -> {
            mAuth.signOut();
            startActivity(new Intent(MainActivity.this, LoginActivity.class));
            finish();
        });

        if (btnTestNotify != null) {
            btnTestNotify.setOnClickListener(v -> {
                Toast.makeText(this, "Thông báo sẽ xuất hiện sau 5 giây...", Toast.LENGTH_SHORT).show();
                triggerFakeNotification();
            });
        }
    }

    private void triggerFakeNotification() {
        Intent intent = new Intent(this, NotificationReceiver.class);
        intent.putExtra("movieTitle", "Phim Test Giả Định");
        intent.putExtra("theaterName", "Rạp Chiếu Phim Demo");

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                this,
                (int) System.currentTimeMillis(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        long triggerTime = System.currentTimeMillis() + 5000; // 5 giây sau

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent);
        } else {
            alarmManager.setExact(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent);
        }
    }

    private void loadMovies() {
        db.collection("movies")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        movieList.clear();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            Movie movie = document.toObject(Movie.class);
                            movie.setId(document.getId());
                            movieList.add(movie);
                        }
                        movieAdapter.notifyDataSetChanged();

                        if (movieList.isEmpty()) {
                            seedSampleData();
                        }
                    }
                });
    }

    private void seedSampleData() {
        Movie m1 = new Movie(null, "Avengers: Endgame", "Hành động, Viễn tưởng", 181,
                "https://image.tmdb.org/t/p/w500/or06vSqzZkaScv9PccvunFezC5t.jpg",
                "Sau những sự kiện tàn khốc của Avengers: Infinity War, vũ trụ đang bị hủy hoại...", 4.8);

        db.collection("movies").add(m1).addOnSuccessListener(docRef1 -> {
            String m1Id = docRef1.getId();
            Theater t1 = new Theater(null, "CGV Vincom Center", "72 Lê Thánh Tôn, Quận 1, TP.HCM");
            db.collection("theaters").add(t1).addOnSuccessListener(tRef1 -> {
                String t1Id = tRef1.getId();
                Showtime s1 = new Showtime(null, m1Id, t1Id, new Timestamp(new Date(System.currentTimeMillis() + 7200000)), 95000.0);
                db.collection("showtimes").add(s1).addOnSuccessListener(sVoid -> {
                    loadMovies();
                });
            });
        });
    }
}
