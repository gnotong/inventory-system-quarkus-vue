package com.sfeir.agy.resource;

import com.sfeir.agy.model.Component;
import com.sfeir.agy.model.Category;
import io.quarkus.hibernate.orm.panache.PanacheQuery;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.UUID;
import java.util.List;
import io.quarkus.panache.common.Sort;
import io.quarkus.panache.common.Page;

@Path("/components")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ComponentResource {

    @GET
    public Response listComponents(
            @QueryParam("categoryId") Long categoryId,
            @QueryParam("page") @DefaultValue("0") int pageIndex,
            @QueryParam("size") @DefaultValue("20") int pageSize) {
        
        PanacheQuery<Component> query;
        if (categoryId != null) {
            query = Component.find("category.id", categoryId);
        } else {
            query = Component.findAll();
        }
        
        List<Component> components = query.page(Page.of(pageIndex, pageSize)).list();
        return Response.ok(components).build();
    }

    @POST
    @Transactional
    public Response addComponent(@Valid Component component) {
        if (component.category != null && component.category.id != null) {
            Category category = Category.findById(component.category.id);
            if (category == null) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity("Category not found")
                        .build();
            }
            component.category = category;
        }
        component.persist();
        return Response.status(Response.Status.CREATED).entity(component).build();
    }

    @PATCH
    @Path("/{id}/stock")
    @Transactional
    public Response updateStock(@PathParam("id") UUID id, StockUpdateRequest request) {
        Component component = Component.findById(id);
        if (component == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        
        if (request.quantity < 0) {
            return Response.status(Response.Status.BAD_REQUEST)
                .entity("Quantity cannot be negative").build();
        }
        
        component.quantity = request.quantity;
        return Response.ok(component).build();
    }

    public static class StockUpdateRequest {
        public int quantity;
    }
}
