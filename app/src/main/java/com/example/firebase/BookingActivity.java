package com.example.firebase;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.firebase.models.Movie;
import com.example.firebase.models.Showtime;
import com.example.firebase.models.Theater;
import com.example.firebase.models.Ticket;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class BookingActivity extends AppCompatActivity {

    private TextView tvMovieTitle;
    private Spinner spTheaters, spShowtimes, spSeats;
    private Button btnConfirm;

    private FirebaseFirestore db;
    private Movie movie;
    private List<Theater> theaterList = new ArrayList<>();
    private List<Showtime> showtimeList = new ArrayList<>();
    private List<String> allSeats = Arrays.asList("A1", "A2", "A3", "B1", "B2", "B3", "C1", "C2", "C3");
    private List<String> availableSeats = new ArrayList<>();
    
    private Theater selectedTheater;
    private Showtime selectedShowtime;
    private String selectedSeat;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking);

        db = FirebaseFirestore.getInstance();
        movie = (Movie) getIntent().getSerializableExtra("movie");

        tvMovieTitle = findViewById(R.id.tvBookingMovieTitle);
        spTheaters = findViewById(R.id.spTheaters);
        spShowtimes = findViewById(R.id.spShowtimes);
        spSeats = findViewById(R.id.spSeats);
        btnConfirm = findViewById(R.id.btnConfirmBooking);

        if (movie != null) {
            tvMovieTitle.setText(movie.getTitle());
            loadTheaters();
        }

        spTheaters.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position < theaterList.size()) {
                    selectedTheater = theaterList.get(position);
                    loadShowtimes(selectedTheater.getId());
                }
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        spShowtimes.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (showtimeList.isEmpty()) {
                    selectedShowtime = null;
                    availableSeats.clear();
                    updateSeatSpinner();
                    return;
                }
                
                String selectedText = parent.getItemAtPosition(position).toString();
                if (selectedText.equals("Không có lịch chiếu")) {
                    selectedShowtime = null;
                    availableSeats.clear();
                    updateSeatSpinner();
                } else {
                    if (position < showtimeList.size()) {
                        selectedShowtime = showtimeList.get(position);
                        loadAvailableSeats(selectedShowtime.getId());
                    }
                }
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        spSeats.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position < availableSeats.size()) {
                    selectedSeat = availableSeats.get(position);
                } else {
                    selectedSeat = null;
                }
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        btnConfirm.setOnClickListener(v -> saveTicket());
    }

    private void loadTheaters() {
        db.collection("theaters").get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                theaterList.clear();
                List<String> names = new ArrayList<>();
                for (QueryDocumentSnapshot doc : task.getResult()) {
                    Theater t = doc.toObject(Theater.class);
                    t.setId(doc.getId());
                    theaterList.add(t);
                    names.add(t.getName());
                }
                ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, names);
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                spTheaters.setAdapter(adapter);
            }
        });
    }

    private void loadShowtimes(String theaterId) {
        db.collection("showtimes")
                .whereEqualTo("movieId", movie.getId())
                .whereEqualTo("theaterId", theaterId)
                .get()
                .addOnCompleteListener(task -> {
                    List<String> times = new ArrayList<>();
                    showtimeList.clear();
                    if (task.isSuccessful() && !task.getResult().isEmpty()) {
                        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
                        for (QueryDocumentSnapshot doc : task.getResult()) {
                            Showtime s = doc.toObject(Showtime.class);
                            s.setId(doc.getId());
                            showtimeList.add(s);
                            times.add(sdf.format(s.getTime().toDate()) + " - $" + s.getPrice());
                        }
                    } else {
                        times.add("Không có lịch chiếu");
                    }
                    ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, times);
                    adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    spShowtimes.setAdapter(adapter);
                });
    }

    private void loadAvailableSeats(String showtimeId) {
        db.collection("tickets")
                .whereEqualTo("showtimeId", showtimeId)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        List<String> occupiedSeats = new ArrayList<>();
                        for (QueryDocumentSnapshot doc : task.getResult()) {
                            occupiedSeats.add(doc.getString("seatNumber"));
                        }
                        
                        availableSeats.clear();
                        for (String seat : allSeats) {
                            if (!occupiedSeats.contains(seat)) {
                                availableSeats.add(seat);
                            }
                        }
                        updateSeatSpinner();
                    }
                });
    }

    private void updateSeatSpinner() {
        ArrayAdapter<String> adapter;
        if (availableSeats.isEmpty() && selectedShowtime != null) {
            adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, Arrays.asList("Hết ghế"));
        } else if (availableSeats.isEmpty()) {
            adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, Arrays.asList("--"));
        } else {
            adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, availableSeats);
        }
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spSeats.setAdapter(adapter);
    }

    private void saveTicket() {
        if (selectedShowtime == null) {
            Toast.makeText(this, "Vui lòng chọn suất chiếu", Toast.LENGTH_SHORT).show();
            return;
        }
        if (availableSeats.isEmpty() || selectedSeat == null) {
            Toast.makeText(this, "Vui lòng chọn ghế", Toast.LENGTH_SHORT).show();
            return;
        }

        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        Ticket ticket = new Ticket(
                null,
                userId,
                movie.getId(),
                selectedShowtime.getId(),
                movie.getTitle(),
                selectedTheater.getName(),
                selectedSeat,
                selectedShowtime.getTime(),
                selectedShowtime.getPrice()
        );

        db.collection("tickets").add(ticket).addOnSuccessListener(documentReference -> {
            Toast.makeText(BookingActivity.this, "Đặt vé thành công: Ghế " + selectedSeat, Toast.LENGTH_SHORT).show();
            scheduleNotification(ticket);
            finish();
        }).addOnFailureListener(e -> {
            Toast.makeText(BookingActivity.this, "Lỗi: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        });
    }

    private void scheduleNotification(Ticket ticket) {
        Intent intent = new Intent(this, NotificationReceiver.class);
        intent.putExtra("movieTitle", ticket.getMovieTitle());
        intent.putExtra("theaterName", ticket.getTheaterName());

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                this,
                (int) System.currentTimeMillis(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);

        // Đặt thông báo trước giờ chiếu 30 phút
        long showtimeMillis = ticket.getShowtime().toDate().getTime();
        long reminderTime = showtimeMillis - (30 * 60 * 1000);

        if (reminderTime > System.currentTimeMillis()) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, reminderTime, pendingIntent);
            } else {
                alarmManager.setExact(AlarmManager.RTC_WAKEUP, reminderTime, pendingIntent);
            }
        }
    }
}
