package com.anish.habits.requests;

import com.anish.habits.dto.HabitDTO;
import com.anish.habits.model.Habit;
import com.anish.habits.model.User;

import io.smallrye.common.annotation.NonBlocking;
import io.smallrye.mutiny.Uni;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Path("/habits")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@NonBlocking

public class HabitResource {

    @GET
public Uni<List<HabitDTO>> getAllHabits() {
    return Habit.<Habit>listAll()
            .map(habits -> habits.stream()
                    .map(HabitDTO::fromEntity)
                    .collect(Collectors.toList()));
}


    @GET
    @Path("/{id}")
    public Uni<Response> getHabitById(@PathParam("id") Long id) {
        return Habit.<Habit>findById(id)
                .map(habit -> habit != null
                        ? Response.ok(HabitDTO.fromEntity(habit)).build()
                        : Response.status(Response.Status.NOT_FOUND).build());
    }

    @POST
    @Transactional
    public Uni<Response> createHabit(HabitDTO dto) {
        return User.findById(dto.userId)
                .onItem().ifNull().failWith(() -> new WebApplicationException("User not found", 404))
                .flatMap(user -> {
                    Habit habit = new Habit();
                    habit.name = dto.name;
                    habit.description = dto.description;
                    habit.createdAt = dto.createdAt != null ? dto.createdAt : LocalDateTime.now();
                    habit.user = (User) user;
                    return habit.persist();
                })
                .map(h -> Response.status(Response.Status.CREATED).entity(HabitDTO.fromEntity((Habit) h)).build());
    }

    @PUT
    @Path("/{id}")
    @Transactional
    public Uni<Response> updateHabit(@PathParam("id") Long id, HabitDTO updatedHabit) {
        return Habit.<Habit>findById(id)
                .onItem().ifNotNull().transformToUni(habit -> {
                    habit.name = updatedHabit.name;
                    habit.description = updatedHabit.description;
                    habit.createdAt = updatedHabit.createdAt != null ? updatedHabit.createdAt : habit.createdAt;
                    return habit.persist();
                })
                .map(h -> Response.ok(HabitDTO.fromEntity((Habit) h)).build())
                .onItem().ifNull().continueWith(Response.status(Response.Status.NOT_FOUND)::build);
    }

    @DELETE
    @Path("/{id}")
    @Transactional
    public Uni<Response> deleteHabit(@PathParam("id") Long id) {
        return Habit.deleteById(id)
                .map(deleted -> deleted
                        ? Response.noContent().build()
                        : Response.status(Response.Status.NOT_FOUND).build());
    }
}
