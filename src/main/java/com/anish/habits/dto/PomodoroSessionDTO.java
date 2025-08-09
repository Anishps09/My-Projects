package com.anish.habits.dto;

import com.anish.habits.model.PomodoroSession;

import java.time.LocalDateTime;

public class PomodoroSessionDTO {
    public Long id;
    public String description;
    public LocalDateTime startTime;
    public LocalDateTime endTime;
    public Long userId;

    public static PomodoroSessionDTO fromEntity(PomodoroSession session) {
        PomodoroSessionDTO dto = new PomodoroSessionDTO();
        dto.id = session.id;
        dto.description = session.description;
        dto.startTime = session.startTime;
        dto.endTime = session.endTime;
        dto.userId = session.user != null ? session.user.id : null;
        return dto;
    }
}
