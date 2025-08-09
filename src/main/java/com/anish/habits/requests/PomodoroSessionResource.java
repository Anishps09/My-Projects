package com.anish.habits.requests;

import com.anish.habits.model.PomodoroSession;
import com.anish.habits.model.User;
import com.anish.habits.dto.PomodoroSessionDTO;

import io.smallrye.common.annotation.NonBlocking;
import io.smallrye.mutiny.Uni;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;
import java.util.stream.Collectors;

@Path("/pomodoro-sessions")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@NonBlocking
public class PomodoroSessionResource {

    @GET
    public Uni<List<PomodoroSessionDTO>> getAllSessions() {
        return PomodoroSession.listAll()
                .map(sessions -> sessions.stream()
                        .map(session -> PomodoroSessionDTO.fromEntity((PomodoroSession) session))
                        .collect(Collectors.toList()));
    }

    @GET
    @Path("/{id}")
    public Uni<PomodoroSessionDTO> getSessionById(@PathParam("id") Long id) {
        return PomodoroSession.findById(id)
                .map(entity -> {
                    if (entity == null) {
                        throw new WebApplicationException("Session not found", 404);
                    }
                    return PomodoroSessionDTO.fromEntity((PomodoroSession) entity);
                });
    }

    @POST
    @Transactional
    public Uni<Response> createSession(PomodoroSession session) {
        return User.findById(session.user.id)
                .onItem().ifNull().failWith(() -> new WebApplicationException("User not found", 404))
                .flatMap(user -> {
                    session.user = (User) user;
                    return session.persist();
                })
                .map(persisted -> {
                    PomodoroSessionDTO dto = PomodoroSessionDTO.fromEntity((PomodoroSession) persisted);
                    return Response.status(Response.Status.CREATED).entity(dto).build();
                });
    }

    @DELETE
    @Path("/{id}")
    @Transactional
    public Uni<Response> deleteSession(@PathParam("id") Long id) {
        return PomodoroSession.deleteById(id)
                .map(deleted -> deleted
                        ? Response.noContent().build()
                        : Response.status(Response.Status.NOT_FOUND).build());
    }
}
