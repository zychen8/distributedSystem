package org.example;

import javax.servlet.*;
import javax.servlet.http.*;
import javax.servlet.annotation.*;
import java.io.IOException;
import java.io.PrintWriter;
import com.google.gson.Gson;
import java.io.BufferedReader;
import java.io.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import com.google.gson.JsonObject;

@WebServlet(name = "AlbumServlet", value = "/albums")
public class AlbumServlet extends HttpServlet {
    private Gson gson = new Gson();
    private static final List<Album> albumDatabase = Collections.synchronizedList(new ArrayList<>());
    static {
        albumDatabase.add(new Album("1", "Blue Train", "John Coltrane", 56.99, "https://upload.wikimedia.org/wikipedia/en/a/a9/Example.jpg"));
        albumDatabase.add(new Album("2", "Jeru", "Gerry Mulligan", 17.99, "https://upload.wikimedia.org/wikipedia/en/a/a9/Example.jpg"));
        albumDatabase.add(new Album("3", "Sarah Vaughan and Clifford Brown", "Sarah Vaughan", 39.99, "https://upload.wikimedia.org/wikipedia/en/a/a9/Example.jpg"));
    }

    public void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        String jsonResponse = "{"
                + "\"artist\": \"Sex Pistols\","
                + "\"title\": \"Never Mind The Bollocks!\","
                + "\"year\": \"1977\""
                + "}";

        response.setStatus(HttpServletResponse.SC_OK);
        response.getWriter().write(jsonResponse);
    }


    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        String albumID = UUID.randomUUID().toString();
        String imageSize = "1024x768";

        String jsonResponse = "{"
                + "\"albumID\": \"" + albumID + "\","
                + "\"imageSize\": \"" + imageSize + "\""
                + "}";

        response.setStatus(HttpServletResponse.SC_CREATED);
        response.getWriter().write(jsonResponse);
    }

}