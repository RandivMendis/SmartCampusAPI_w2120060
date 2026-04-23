/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.smartcampus.resource;

import com.smartcampus.data.DataStore;
import com.smartcampus.exception.RoomNotEmptyException;
import com.smartcampus.model.Room;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.Collection;

/**
 *
 * @author brvst
 */
@Path("/rooms")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class RoomResource {
    private final DataStore db = DataStore.getInstance();

    @GET
    public Collection<Room> getAllRooms() {
        return db.getRooms().values();
    }

    @POST
    public Response createRoom(Room room) {
        db.getRooms().put(room.getId(), room);
        return Response.status(Response.Status.CREATED).entity(room).build();
    }

    @GET
    @Path("/{roomId}")
    public Response getRoom(@PathParam("roomId") String roomId) {
        Room room = db.getRooms().get(roomId);
        if (room == null) return Response.status(Response.Status.NOT_FOUND).build();
        return Response.ok(room).build();
    }
    
    @GET
    @Path("/crash")
    @Produces(MediaType.APPLICATION_JSON)
    public Response triggerInternalError() {
        throw new RuntimeException("Simulated internal system failure.");
    }

    @DELETE
    @Path("/{roomId}")
    public Response deleteRoom(@PathParam("roomId") String roomId) {
        Room room = db.getRooms().get(roomId);
        if (room == null) return Response.status(Response.Status.NOT_FOUND).build();
        
        if (!room.getSensorIds().isEmpty()) {
            throw new RoomNotEmptyException("Cannot delete room: sensors are currently assigned.");
        }
        db.getRooms().remove(roomId);
        return Response.noContent().build();
    }
}