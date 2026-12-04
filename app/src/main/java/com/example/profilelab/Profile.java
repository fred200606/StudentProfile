package com.example.profilelab;

public class Profile {
    private final String name;
    private final String email;
    private final String program;
    private final String level;
    private final String interests;
    private final boolean notifications;
    private final int experience;

    public Profile(String name, String email, String program, String level,
                   String interests, boolean notifications, int experience) {
        this.name = name;
        this.email = email;
        this.program = program;
        this.level = level;
        this.interests = interests;
        this.notifications = notifications;
        this.experience = experience;
    }

    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getProgram() { return program; }
    public String getLevel() { return level; }
    public String getInterests() { return interests; }
    public boolean isNotifications() { return notifications; }
    public int getExperience() { return experience; }
}
