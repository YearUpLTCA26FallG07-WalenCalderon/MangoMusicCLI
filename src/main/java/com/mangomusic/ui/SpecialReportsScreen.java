package com.mangomusic.ui;

import com.mangomusic.data.ReportsDao;
import com.mangomusic.models.ReportResult;
import com.mangomusic.util.ConsoleColors;
import com.mangomusic.util.InputValidator;

import java.util.List;

public class SpecialReportsScreen {

    private final ReportsDao reportsDao;

    public SpecialReportsScreen(ReportsDao reportsDao) {
        this.reportsDao = reportsDao;
    }

    public void display() {
        boolean running = true;

        while (running) {
            InputValidator.clearScreen();
            displayMenu();

            int choice = InputValidator.getIntInRange("Select an option: ", 0, 5);

            switch (choice) {
                case 1:
                    showMangoMusicMapped();
                    break;
                case 2:
                    showTopAlbums();
                    break;
                case 3:
                    showUserDiversityScore();
                    break;
                case 4:
                    showPeakListeningHours();
                    break;
                case 5:
                    //@TODO - Create Report
                    showSubscriptionEngagement();
                    break;
                case 0:
                    running = false;
                    break;
            }
        }
    }

    private void displayMenu() {
        ConsoleColors.printHeader("SPECIAL REPORTS");

        System.out.println("\nPERSONALIZED ANALYTICS:");
        System.out.println("1. MangoMusic Mapped (Year in Review)");
        System.out.println("2. Album Performance Leaderboard");
        System.out.println("3. User Listening Diversity Score");
        System.out.println("4. Peak Listening Hours Analysis");
        System.out.println("5. Show User Subscription Engagement Analysis");

        System.out.println("\n0. Back to main menu");
        System.out.println();
    }

    private void showTopAlbums() {
        InputValidator.clearScreen();
        ConsoleColors.printSection("Top 20 Most Played Albums of All Time");

        List<ReportResult> results = reportsDao.getTopAlbumsReport();
        if (results.isEmpty()) {
            ConsoleColors.printWarning("No album play data available.");
        } else {
            String rowFormat = "%-50s %-32s %-20s %6s %12s %17s%n";
            System.out.printf(rowFormat, "Album", "Artist", "Genre", "Year", "Play Count", "Unique Listeners");
            for (ReportResult result : results) {
                System.out.printf(rowFormat,
                        result.getString("album_title"),
                        result.getString("artist_name"),
                        result.getString("genre"),
                        result.getString("release_year"),
                        result.get("play_count"),
                        result.get("unique_listeners"));
            }
        }

        InputValidator.pressEnterToContinue();
    }

    private void showSubscriptionEngagement(){
        InputValidator.clearScreen();
        ConsoleColors.printSection("Subscription Engagement!");

        List<ReportResult> results = reportsDao.getSubscriptionEngagementReport();
        if (results.isEmpty()) {
            ConsoleColors.printWarning("No album play data available.");
        } else {
            for (ReportResult result : results) {
                System.out.println(result.getString("subscription_type")
                        + " | Usuarios: " + result.get("user_count")
                        + " | Reproducciones: " + result.get("total_plays")
                        + " | Promedio por usuario: " + result.get("avg_plays_per_user")
                        + " | Completadas: " + result.get("completion_rate") + "%");
            }
        }
    }

    private void showUserDiversityScore() {
        InputValidator.clearScreen();
        ConsoleColors.printSection("User Listening Diversity Score");
        System.out.println("Score = distinct artists / total plays * 100");
        List<ReportResult> results = reportsDao.getUserDiversityReport();
        if (results.isEmpty()) {
            ConsoleColors.printWarning("No listening data available.");
        }
        for (ReportResult result : results) {
            System.out.printf("%s | Plays: %s | Albums: %s | Artists: %s | Genres: %s | Score: %s%%%n",
                    result.getString("username"),
                    result.get("total_plays"),
                    result.get("unique_albums"),
                    result.get("unique_artists"),
                    result.get("unique_genres"),
                    result.get("diversity_score"));
        }
        InputValidator.pressEnterToContinue();
    }

    private void showPeakListeningHours() {
        InputValidator.clearScreen();
        ConsoleColors.printSection("Peak Listening Hours Analysis");
        List<ReportResult> results = reportsDao.getPeakListeningHoursReport();
        if (results.isEmpty()) {
            ConsoleColors.printWarning("No listening data available.");
        }
        for (ReportResult result : results) {
            System.out.printf("%02d:00 | Plays: %s | Unique listeners: %s%n",
                    result.getInt("listening_hour"),
                    result.get("play_count"),
                    result.get("unique_listeners"));
        }
        InputValidator.pressEnterToContinue();
    }

    private void showMangoMusicMapped() {
        InputValidator.clearScreen();
        ConsoleColors.printHeader("🎵 MANGOMUSIC MAPPED 🎵");
        System.out.println("Your personalized year in review\n");

        int userId = InputValidator.getIntInRange("Enter user ID: ", 1, Integer.MAX_VALUE);

        ReportResult mapped = reportsDao.getMangoMusicMapped(userId);

        int year = mapped.getInt("year");

        if (mapped.getInt("total_plays") == 0) {
            ConsoleColors.printWarning("No listening data found for user ID " + userId + " in " + year + ".");
        } else {
            System.out.println("\n" + "=".repeat(70));
            System.out.println("YOUR " + year + " LISTENING STORY");
            System.out.println("=".repeat(70));

            System.out.println("\n🎧 LISTENING STATS:");
            System.out.println("   Total Plays: " + mapped.getInt("total_plays"));
            System.out.println("   Albums Explored: " + mapped.getInt("unique_albums"));
            System.out.println("   Artists Discovered: " + mapped.getInt("unique_artists"));
            System.out.println("   Completion Rate: " +
                    String.format("%.1f%%", (mapped.getInt("completed_plays") * 100.0 / mapped.getInt("total_plays"))));

            System.out.println("\n⭐ YOUR TOP PICKS:");
            System.out.println("   #1 Artist: " + mapped.getString("top_artist") +
                    " (" + mapped.getInt("top_artist_plays") + " plays)");
            System.out.println("   Favorite Genre: " + mapped.getString("top_genre"));
            System.out.println("   Most Active Month: " + mapped.getString("top_month") +
                    " (" + mapped.getInt("top_month_plays") + " plays)");

            System.out.println("\n🔥 FUN FACTS:");
            System.out.println("   Longest Listening Streak: " + mapped.getInt("longest_streak") + " days");
            System.out.println("   Listener Personality: " + mapped.getString("listener_personality"));

            System.out.println("\n" + "=".repeat(70));
            System.out.println("Thanks for making " + year + " a year full of music! 🎶");
            System.out.println("=".repeat(70));
        }

        InputValidator.pressEnterToContinue();
    }
}
