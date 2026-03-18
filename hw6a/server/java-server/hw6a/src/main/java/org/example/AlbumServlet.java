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
import org.bson.Document;

public class AlbumServlet extends HttpServlet {
    private Gson gson = new Gson();
    private AlbumDao albumDao = new AlbumDao();

    @Override
    public void init() throws ServletException {
        this.albumDao = new AlbumDao();
    }

    public void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String id = request.getParameter("id");
        if (id == null) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write("Missing id parameter");
            return;
        }

        Document album = albumDao.getAlbumById(id);
        if (album == null) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            response.getWriter().write("Album not found");
        } else {
            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");
            response.getWriter().write(album.toJson());
        }
    }


    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        BufferedReader reader = request.getReader();
        Album album = gson.fromJson(reader, Album.class);

        albumDao.insertAlbum(album);

        response.setStatus(HttpServletResponse.SC_CREATED);
        response.getWriter().write("Album added successfully");
    }

}