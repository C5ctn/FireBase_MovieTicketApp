package com.example.firebase.models;

import com.google.firebase.Timestamp;

public class Showtime {
    private String id;
    private String movieId;
    private String theaterId;
    private Timestamp time;
    private double price;

    public Showtime() {}

    public Showtime(String id, String movieId, String theaterId, Timestamp time, double price) {
        this.id = id;
        this.movieId = movieId;
        this.theaterId = theaterId;
        this.time = time;
        this.price = price;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getMovieId() { return movieId; }
    public void setMovieId(String movieId) { this.movieId = movieId; }
    public String getTheaterId() { return theaterId; }
    public void setTheaterId(String theaterId) { this.theaterId = theaterId; }
    public Timestamp getTime() { return time; }
    public void setTime(Timestamp time) { this.time = time; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
}
