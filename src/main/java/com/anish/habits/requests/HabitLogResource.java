package com.anish.habits.requests;

import com.anish.habits.model.HabitLog;
import com.anish.habits.model.Habit;
import com.anish.habits.model.User;

import io.smallrye.common.annotation.NonBlocking;
import io.smallrye.mutiny.Uni;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;

@Path("/habit-logs")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@NonBlocking
public class HabitLogResource {

    @GET
    public Uni<List<HabitLog>> getAllLogs() {
        return HabitLog.listAll();
    }

    @GET
    @Path("/{id}")
    public Uni<HabitLog> getLogById(@PathParam("id") Long id) {
        return HabitLog.findById(id);
    }

    @POST
    @Transactional
    public Uni<Response> createLog(HabitLog log) {
        return Habit.findById(log.habit.id)
                .onItem().ifNull().failWith(() -> new WebApplicationException("Habit not found", 404))
                .flatMap(habit -> User.findById(log.user.id)
                        .onItem().ifNull().failWith(() -> new WebApplicationException("User not found", 404))
                        .flatMap(user -> {
                            log.habit = (Habit) habit;
                            log.user = (User) user;
                            return log.persist();
                        }))
                .map(saved -> Response.status(Response.Status.CREATED).entity(saved).build());
    }

    @DELETE
    @Path("/{id}")
    @Transactional
    public Uni<Response> deleteLog(@PathParam("id") Long id) {
        return HabitLog.deleteById(id)
                .map(deleted -> deleted
                        ? Response.noContent().build()
                        : Response.status(Response.Status.NOT_FOUND).build());
    }
}
