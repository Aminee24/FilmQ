package com.example.filmq.data.model;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import java.util.List;

public class Movie implements Serializable {

    private int id;
    private String title;

    @SerializedName("poster_path")
    private String posterPath;

    @SerializedName("overview")
    private String overview;

    @SerializedName("release_date")
    private String releaseDate;

    @SerializedName("vote_average")
    private double voteAverage;

    // Catches nested appended videos payload directly from network streams
    @SerializedName("videos")
    private VideoResponse videos;

    private String trailerKey;

    public Movie() {}

    public Movie(int id, String title, String posterPath) {
        this.id = id;
        this.title = title;
        this.posterPath = posterPath;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getPosterPath() { return posterPath; }
    public void setPosterPath(String posterPath) { this.posterPath = posterPath; }

    public String getOverview() { return overview; }
    public void setOverview(String overview) { this.overview = overview; }

    public String getReleaseDate() { return releaseDate; }
    public void setReleaseDate(String releaseDate) { this.releaseDate = releaseDate; }

    public double getVoteAverage() { return voteAverage; }
    public void setVoteAverage(double voteAverage) { this.voteAverage = voteAverage; }

    public VideoResponse getVideos() { return videos; }
    public void setVideos(VideoResponse videos) { this.videos = videos; }

    // FIXED: The case-insensitive evaluation logic is safely nested inside the getter loop now
    public String getTrailerKey() {
        if (trailerKey != null && !trailerKey.isEmpty()) {
            return trailerKey;
        }
        if (videos != null && videos.results != null && !videos.results.isEmpty()) {
            for (VideoResult video : videos.results) {
                if ("YouTube".equalsIgnoreCase(video.site) && "Trailer".equalsIgnoreCase(video.type)) {
                    return video.key;
                }
            }
        }
        return null;
    }

    public void setTrailerKey(String trailerKey) {
        this.trailerKey = trailerKey;
    }

    // --- Embedded Nested Data Transfer Objects Mapping Blocks ---
    public static class VideoResponse implements Serializable {
        @SerializedName("results")
        public List<VideoResult> results;
    }

    public static class VideoResult implements Serializable {
        @SerializedName("key")
        public String key;
        @SerializedName("site")
        public String site;
        @SerializedName("type")
        public String type;
    }
}