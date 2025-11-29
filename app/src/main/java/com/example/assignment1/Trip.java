package com.example.assignment1;



public class Trip {
    public String id;
    public String title;
    public String destination;
    public String date;
    public String type;
    public boolean needHotel;
    public boolean notificationsOn;

    public Trip(String id, String title, String destination, String date,
                String type, boolean needHotel, boolean notificationsOn) {
        this.id = id;
        this.title = title;
        this.destination = destination;
        this.date = date;
        this.type = type;
        this.needHotel = needHotel;
        this.notificationsOn = notificationsOn;
    }
}

