package org.example.caller.client;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

@Path("/hello")
@RegisterRestClient(configKey = "hello-service")
public interface HelloServiceClient {

    @GET
    @Produces(MediaType.TEXT_PLAIN)
    String hello();
}
