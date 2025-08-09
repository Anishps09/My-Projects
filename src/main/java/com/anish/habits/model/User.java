package com.anish.habits.model;

import io.quarkus.hibernate.reactive.panache.PanacheEntityBase;
import jakarta.persistence.*;
import java.util.Set;

@Entity
@Table(name = "users")
public class User extends PanacheEntityBase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false, unique = true)
    public String username;

    @Column(nullable = false)
    public String password;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    public Set<Habit> habits;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    public Set<HabitLog> habitLogs;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    public Set<PomodoroSession> pomodoroSessions;
}
