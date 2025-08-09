package com.anish.habits.requests;

import com.anish.habits.model.User;

import io.smallrye.common.annotation.NonBlocking;
import io.smallrye.mutiny.Uni;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;

@Path("/users")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@NonBlocking

public class UserResource {

    @GET
    public Uni<List<User>> getAllUsers() {
        return User.listAll();
    }

    @GET
    @Path("/{id}")
    public Uni<User> getUserById(@PathParam("id") Long id) {
        return User.findById(id);
    }

    @POST
    @Transactional
    public Uni<Response> createUser(User user) {
        return user.persist()
                .map(u -> Response.status(Response.Status.CREATED).entity(u).build());
    }

    @PUT
    @Path("/{id}")
    @Transactional
    public Uni<Response> updateUser(@PathParam("id") Long id, User updatedUser) {
        return User.<User>findById(id)
                .onItem().ifNotNull().transformToUni(user -> {
                    user.username = updatedUser.username;
                    user.password = updatedUser.password;
                    return user.persist();
                })
                .map(u -> Response.ok(u).build())
                .onItem().ifNull().continueWith(Response.status(Response.Status.NOT_FOUND)::build);
    }

    @DELETE
    @Path("/{id}")
    @Transactional
    public Uni<Response> deleteUser(@PathParam("id") Long id) {
        return User.deleteById(id)
                .map(deleted -> deleted
                        ? Response.noContent().build()
                        : Response.status(Response.Status.NOT_FOUND).build());
    }
}
