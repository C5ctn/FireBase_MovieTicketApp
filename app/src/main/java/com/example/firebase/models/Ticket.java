package com.example.firebase.models;

import com.google.firebase.Timestamp;

public class Ticket {
    private String id;
    private String userId;
    private String movieId;
    private String showtimeId;
    private String movieTitle;
    private String theaterName;
    private String seatNumber;
    private Timestamp showtime;
    private double totalPrice;

    public Ticket() {}

    public Ticket(String id, String userId, String movieId, String showtimeId, String movieTitle, String theaterName, String seatNumber, Timestamp showtime, double totalPrice) {
        this.id = id;
        this.userId = userId;
        this.movieId = movieId;
        this.showtimeId = showtimeId;
        this.movieTitle = movieTitle;
        this.theaterName = theaterName;
        this.seatNumber = seatNumber;
        this.showtime = showtime;
        this.totalPrice = totalPrice;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getMovieId() { return movieId; }
    public void setMovieId(String movieId) { this.movieId = movieId; }
    public String getShowtimeId() { return showtimeId; }
    public void setShowtimeId(String showtimeId) { this.showtimeId = showtimeId; }
    public String getMovieTitle() { return movieTitle; }
    public void setMovieTitle(String movieTitle) { this.movieTitle = movieTitle; }
    public String getTheaterName() { return theaterName; }
    public void setTheaterName(String theaterName) { this.theaterName = theaterName; }
    public String getSeatNumber() { return seatNumber; }
    public void setSeatNumber(String seatNumber) { this.seatNumber = seatNumber; }
    public Timestamp getShowtime() { return showtime; }
    public void setShowtime(Timestamp showtime) { this.showtime = showtime; }
    public double getTotalPrice() { return totalPrice; }
    public void setTotalPrice(double totalPrice) { this.totalPrice = totalPrice; }
}
