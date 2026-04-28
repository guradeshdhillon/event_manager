package com.svcet.campus.utils;

import com.svcet.campus.exceptions.InvalidEventDateException;
import com.svcet.campus.model.Event;
import com.svcet.campus.model.GuestLectureEvent;
import com.svcet.campus.model.HackathonEvent;
import com.svcet.campus.model.Organizer;
import com.svcet.campus.model.Student;
import com.svcet.campus.model.User;
import com.svcet.campus.model.WorkshopEvent;

import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Provides sample seed data for first-launch initialization.
 *
 * When the app is launched for the very first time and no JSON files
 * exist, this class creates realistic sample events and users so
 * students and evaluators can immediately see the app working.
 *
 * OOP Concepts: Factory-style creation of polymorphic objects,
 *               Demonstrating all three Event subclasses
 */
public class SeedDataProvider {

    // Shared organizer ID used across all seed events
    public static final String SEED_ORGANIZER_ID = "org_seed_001";

    // Private constructor — utility class, never instantiated
    private SeedDataProvider() {}

    /**
     * Creates and returns a list of 6 sample events (2 of each type).
     * All dates are set in the future relative to current time.
     *
     * @return List of seeded Event objects
     */
    public static List<Event> createSeedEvents() {

        List<Event> events = new ArrayList<>();
        // Base time: now + some days, in IST
        ZonedDateTime base = ZonedDateTime.now(Event.IST);

        try {
            // ── Seed Event 1: Hackathon ────────────────────────────────────
            HackathonEvent hackathon1 = new HackathonEvent(
                    UUID.randomUUID().toString(),
                    "CodeStorm 2025 — 24hr Hackathon",
                    "A 24-hour overnight hackathon where teams build "
                            + "innovative solutions for real-world problems. "
                            + "Domains: HealthTech, EdTech, FinTech.",
                    base.plusDays(7).withHour(9).withMinute(0),   // starts in 7 days
                    base.plusDays(8).withHour(9).withMinute(0),   // ends 24hrs later
                    "Main Seminar Hall, Block A",
                    60,
                    "Computer Engineering",
                    SEED_ORGANIZER_ID,
                    3,                                             // teamSize
                    "1st: ₹15,000 | 2nd: ₹8,000 | 3rd: ₹4,000"
            );
            events.add(hackathon1);

            // ── Seed Event 2: Hackathon ────────────────────────────────────
            HackathonEvent hackathon2 = new HackathonEvent(
                    UUID.randomUUID().toString(),
                    "AI Buildathon — ML Challenge",
                    "Build a working ML model in 12 hours. "
                            + "Judged on accuracy, creativity, and presentation.",
                    base.plusDays(14).withHour(10).withMinute(0),
                    base.plusDays(14).withHour(22).withMinute(0),
                    "Computer Lab 3, Block B",
                    40,
                    "Information Technology",
                    SEED_ORGANIZER_ID,
                    2,
                    "Best Model: ₹5,000 | Runner-up: ₹2,500"
            );
            events.add(hackathon2);

            // ── Seed Event 3: Workshop ─────────────────────────────────────
            WorkshopEvent workshop1 = new WorkshopEvent(
                    UUID.randomUUID().toString(),
                    "Android Development Bootcamp",
                    "Hands-on workshop covering Android Studio setup, "
                            + "Java OOP in Android, RecyclerView, and REST APIs. "
                            + "Bring your laptop with Android Studio pre-installed.",
                    base.plusDays(5).withHour(10).withMinute(0),
                    base.plusDays(5).withHour(17).withMinute(0),
                    "Workshop Hall 1, Block C",
                    30,
                    "Computer Engineering",
                    SEED_ORGANIZER_ID,
                    "Basic Java, Android Studio installed",
                    7.0f
            );
            events.add(workshop1);

            // ── Seed Event 4: Workshop ─────────────────────────────────────
            WorkshopEvent workshop2 = new WorkshopEvent(
                    UUID.randomUUID().toString(),
                    "Web Dev with React — Beginner to Builder",
                    "Three-hour session covering React fundamentals, "
                            + "component lifecycle, and building a mini project.",
                    base.plusDays(10).withHour(14).withMinute(0),
                    base.plusDays(10).withHour(17).withMinute(0),
                    "Smart Classroom 2, Block A",
                    50,
                    "Information Technology",
                    SEED_ORGANIZER_ID,
                    "Basic HTML & CSS knowledge",
                    3.0f
            );
            events.add(workshop2);

            // ── Seed Event 5: Guest Lecture ────────────────────────────────
            GuestLectureEvent lecture1 = new GuestLectureEvent(
                    UUID.randomUUID().toString(),
                    "The Future of AI in Healthcare",
                    "An inspiring talk on how Artificial Intelligence "
                            + "is revolutionizing diagnostics, drug discovery, "
                            + "and patient care. Open to all departments.",
                    base.plusDays(3).withHour(11).withMinute(0),
                    base.plusDays(3).withHour(13).withMinute(0),
                    "Auditorium, Ground Floor",
                    200,
                    "Electronics Engineering",
                    SEED_ORGANIZER_ID,
                    "Dr. Priya Sharma",
                    "Senior AI Researcher, IIT Bombay | 15+ years in "
                            + "medical AI | Published 40+ papers in Nature and IEEE."
            );
            events.add(lecture1);

            // ── Seed Event 6: Guest Lecture ────────────────────────────────
            GuestLectureEvent lecture2 = new GuestLectureEvent(
                    UUID.randomUUID().toString(),
                    "Cybersecurity in the Age of Cloud",
                    "Industry expert talk covering cloud security "
                            + "threats, Zero Trust Architecture, and career "
                            + "paths in cybersecurity.",
                    base.plusDays(20).withHour(15).withMinute(0),
                    base.plusDays(20).withHour(17).withMinute(0),
                    "Seminar Hall 2, Block B",
                    120,
                    "Computer Engineering",
                    SEED_ORGANIZER_ID,
                    "Mr. Rahul Mehta",
                    "CISO at TechCorp India | CEH & CISSP Certified | "
                            + "10 years in enterprise security."
            );
            events.add(lecture2);

        } catch (InvalidEventDateException e) {
            // This should never happen with our future dates,
            // but we handle it gracefully as required
            android.util.Log.e("SeedData", "Seed event date error: " + e.getMessage());
        }

        return events;
    }

    /**
     * Creates a default seed organizer user so seed events have a valid owner.
     *
     * @return List containing one seed Organizer
     */
    public static List<User> createSeedUsers() {
        List<User> users = new ArrayList<>();

        Organizer seedOrganizer = new Organizer(
                SEED_ORGANIZER_ID,
                "ACM Student Chapter",
                "acm@svcet.edu",
                "acm123",
                "Computer Engineering",
                "9876543210"
        );
        users.add(seedOrganizer);

        return users;
    }
}