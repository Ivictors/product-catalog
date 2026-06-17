package com.victor.resources;

import com.victor.dto.ErrorResponse;
import com.victor.dto.ProductRequest;
import com.victor.dto.ProductResponse;
import com.victor.service.ProductService;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/api/products")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ProductResource {

    private final ProductService service;


    public ProductResource(ProductService service) {
        this.service = service;
    }

    @GET
    public Response listAll(@QueryParam("page") Integer page) {
        if (page != null && page < 0) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErrorResponse("Invalid page"))
                    .build();
        }
        return Response.ok(service.listAll()).build();
    }

    @GET
    @Path("/{id}")
    public Response findById(@PathParam("id") Long id) {
        ProductResponse productById = service.findById(id);
        return Response.ok(productById).build();
    }

    @POST
    @Transactional
    public Response create(ProductRequest request) {
        var response = service.create(request);
        return Response.status(Response.Status.CREATED).entity(response).build();
    }

    @PUT
    @Path("/{id}")
    @Transactional
    public Response update(@PathParam("id") Long id, ProductRequest request) {
        var response = service.update(id, request);
        return Response.ok(response).build();
    }

    @DELETE
    @Path("/{id}")
    @Transactional
    public Response delete(@PathParam("id") Long id) {
        service.delete(id);
        return Response.noContent().build();
    }

}
