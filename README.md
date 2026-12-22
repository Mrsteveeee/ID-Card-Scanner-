## About
I created this as my project during my on-the-job training (OJT).

# RFID Attendance Demo

A Java desktop demo that records employee time-in and time-out when an ID card is tapped on an ACR122U reader.

## Features
- Reads the card's unique ID
- Records time-in and time-out with date and time
- Shows the employee's details and an attendance log
- Rejects unregistered cards

## Requirements
- JDK 21
- ACR122U reader and driver
- A compatible contactless card (13.56 MHz)

## How to run
1. Plug in the reader.
2. Open a terminal in the folder containing `App.java`.
3. Run `java App.java`.

## How to use
1. The first card tapped is assigned to the demo employee and records time-in.
2. Remove the card, wait at least 10 seconds, then tap again to record time-out.

## Limitations
- One demo employee only
- No database: records and the card assignment reset when the app closes
- One time-in and one time-out per day while the app is running
