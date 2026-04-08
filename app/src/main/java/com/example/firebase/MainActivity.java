package com.example.firebase;

import android.content.Intent;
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
    private Button btnSeedData; // Nút tạm thời để tạo dữ liệu

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        rvMovies = findViewById(R.id.rvMovies);
        fabLogout = findViewById(R.id.fabLogout);

        // Bạn có thể thêm một nút vào layout hoặc gọi trực tiếp ở đây để tạo dữ liệu mẫu
        // Ở đây mình sẽ tạo dữ liệu nếu danh sách phim đang trống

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

        // Gọi hàm này 1 lần duy nhất để tạo dữ liệu lên Firebase của bạn
        // seedSampleData();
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

                        // Nếu chưa có phim nào, tự động gợi ý tạo dữ liệu mẫu
                        if (movieList.isEmpty()) {
                            Toast.makeText(this, "Chưa có phim, đang tạo dữ liệu mẫu...", Toast.LENGTH_SHORT).show();
                            seedSampleData();
                        }
                    } else {
                        Toast.makeText(MainActivity.this, "Error getting movies", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    /**
     * Hàm này dùng để tạo dữ liệu mẫu cho ứng dụng của bạn lên Firestore
     */
    private void seedSampleData() {
        // 1. Tạo Phim
        Movie m1 = new Movie(null, "Avengers: Endgame", "Hành động, Viễn tưởng", 181,
                "https://image.tmdb.org/t/p/w500/or06vSqzZkaScv9PccvunFezC5t.jpg",
                "Sau những sự kiện tàn khốc của Avengers: Infinity War, vũ trụ đang bị hủy hoại...", 4.8);

        Movie m2 = new Movie(null, "Spider-Man: No Way Home", "Hành động, Phiêu lưu", 148,
                "https://image.tmdb.org/t/p/w500/1g0m2YpW71vVXxyo9Z70URKpcYg.jpg",
                "Lần đầu tiên trong lịch sử điện ảnh của Người Nhện, danh tính của người anh hùng thân thiện hàng xóm của chúng ta bị lộ...", 4.7);

        // Thêm phim vào Firestore
        db.collection("movies").add(m1).addOnSuccessListener(docRef1 -> {
            String m1Id = docRef1.getId();

            db.collection("movies").add(m2).addOnSuccessListener(docRef2 -> {
                String m2Id = docRef2.getId();

                // 2. Tạo Rạp
                Theater t1 = new Theater(null, "CGV Vincom Center", "72 Lê Thánh Tôn, Quận 1, TP.HCM");
                Theater t2 = new Theater(null, "Lotte Cinema Landmark", "Cầu Giấy, Hà Nội");

                db.collection("theaters").add(t1).addOnSuccessListener(tRef1 -> {
                    String t1Id = tRef1.getId();

                    db.collection("theaters").add(t2).addOnSuccessListener(tRef2 -> {
                        String t2Id = tRef2.getId();

                        // 3. Tạo Suất chiếu (Showtimes)
                        // Suất chiếu 1: Phim 1 tại Rạp 1, 2 giờ sau tính từ hiện tại
                        Showtime s1 = new Showtime(null, m1Id, t1Id, new Timestamp(new Date(System.currentTimeMillis() + 7200000)), 95000.0);
                        // Suất chiếu 2: Phim 2 tại Rạp 2, 5 giờ sau tính từ hiện tại
                        Showtime s2 = new Showtime(null, m2Id, t2Id, new Timestamp(new Date(System.currentTimeMillis() + 18000000)), 85000.0);

                        db.collection("showtimes").add(s1);
                        db.collection("showtimes").add(s2).addOnSuccessListener(sVoid -> {
                            Toast.makeText(MainActivity.this, "Đã tạo dữ liệu mẫu thành công! Hãy vuốt xuống để tải lại.", Toast.LENGTH_LONG).show();
                            loadMovies(); // Tải lại danh sách phim
                        });
                    });
                });
            });
        });
    }
}
