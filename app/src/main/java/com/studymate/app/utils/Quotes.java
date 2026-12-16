package com.studymate.app.utils;

import java.util.ArrayList;
import java.util.Random;

// Holds a list of motivational study quotes and picks one randomly
public class Quotes {

    // Build the quote list once
    public static ArrayList<String> getAll() {
        ArrayList<String> list = new ArrayList<>();
        list.add("\"The secret of getting ahead is getting started.\"");
        list.add("\"An investment in knowledge pays the best interest.\"");
        list.add("\"Education is the passport to the future.\"");
        list.add("\"The more that you read, the more things you will know.\"");
        list.add("\"Success is the sum of small efforts repeated day in and day out.\"");
        list.add("\"Genius is 1% inspiration and 99% perspiration.\"");
        list.add("\"Learning never exhausts the mind.\"");
        list.add("\"The beautiful thing about learning is that no one can take it away from you.\"");
        list.add("\"Push yourself, because no one else is going to do it for you.\"");
        list.add("\"Dream it. Wish it. Do it.\"");
        return list;
    }

    // Return a random quote from the list
    public static String getRandom() {
        ArrayList<String> list = getAll();
        return list.get(new Random().nextInt(list.size()));
    }
}
