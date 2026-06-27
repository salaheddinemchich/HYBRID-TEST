package com.example.orders;

import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/** Same REST surface as kb-test's OrderController, JAX-RS style — for a direct side-by-side diff. */
@Path("/orders")
public class OrderResource {

    @Inject
    OrderPublisher publisher;

    @Inject
    OrderStore orderStore;

    @POST
    @Produces(MediaType.TEXT_PLAIN)
    public String create(Order order) {
        orderStore.markCreated(order.id());
        publisher.publish(order);
        return "published " + order.id();
    }

    @GET
    @Path("/{id}/status")
    @Produces(MediaType.TEXT_PLAIN)
    public Response status(@PathParam("id") String id) {
        OrderStore.Status status = orderStore.statusOf(id);
        if (status == null) return Response.status(Response.Status.NOT_FOUND).build();
        return Response.ok(status.name()).build();
    }
}
