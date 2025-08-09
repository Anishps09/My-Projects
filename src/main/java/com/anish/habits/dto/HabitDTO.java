package com.anish.habits.dto;

import com.anish.habits.model.Habit;

import java.time.LocalDateTime;

public class HabitDTO {
    public Long id;
    public String name;
    public String description;
    public LocalDateTime createdAt;
    public Long userId;

    public static HabitDTO fromEntity(Habit habit) {
        HabitDTO dto = new HabitDTO();
        dto.id = habit.id;
        dto.name = habit.name;
        dto.description = habit.description;
        dto.createdAt = habit.createdAt;
        dto.userId = habit.user != null ? habit.user.id : null;
        return dto;
    }
}
