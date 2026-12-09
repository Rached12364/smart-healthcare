package com.msd.healthcare.telemetry;

import io.grpc.Server;
import io.grpc.ServerBuilder;

/** Demarre le serveur gRPC de telemetrie (port 9090 par defaut). */
public class TelemetryServer {
    public static void main(String[] args) throws Exception {
        int port = Integer.parseInt(System.getenv().getOrDefault("GRPC_PORT", "9090"));
        Server server = ServerBuilder.forPort(port)
                .addService(new TelemetryServiceImpl())
                .build()
                .start();
        System.out.println("[telemetry] serveur gRPC demarre sur le port " + port);
        Runtime.getRuntime().addShutdownHook(new Thread(server::shutdown));
        server.awaitTermination();
    }
}
