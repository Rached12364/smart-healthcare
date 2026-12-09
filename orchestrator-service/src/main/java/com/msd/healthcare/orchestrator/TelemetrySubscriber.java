package com.msd.healthcare.orchestrator;

import com.msd.healthcare.orchestrator.Dto.AlertDto;
import com.msd.healthcare.telemetry.grpc.Alert;
import com.msd.healthcare.telemetry.grpc.SubscribeRequest;
import com.msd.healthcare.telemetry.grpc.TelemetryServiceGrpc;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.stub.StreamObserver;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Etape 1 : s'abonne au flux gRPC d'alertes critiques et declenche le workflow pour chacune. */
@Component
public class TelemetrySubscriber {
    private static final Logger LOG = LoggerFactory.getLogger(TelemetrySubscriber.class);

    private final WorkflowService workflow;
    private final String host;
    private final int port;
    private final ExecutorService pool = Executors.newFixedThreadPool(4);
    private volatile boolean running = true;

    public TelemetrySubscriber(WorkflowService workflow,
                               @Value("${grpc.telemetry.host}") String host,
                               @Value("${grpc.telemetry.port}") int port) {
        this.workflow = workflow;
        this.host = host;
        this.port = port;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void start() {
        Thread t = new Thread(this::loop, "telemetry-subscriber");
        t.setDaemon(true);
        t.start();
    }

    private void loop() {
        while (running) {
            ManagedChannel ch = ManagedChannelBuilder.forAddress(host, port).usePlaintext().build();
            CountDownLatch closed = new CountDownLatch(1);
            try {
                TelemetryServiceGrpc.newStub(ch).subscribeAlerts(
                        SubscribeRequest.newBuilder().setSubscriber("orchestrator").build(),
                        new StreamObserver<Alert>() {
                            @Override
                            public void onNext(Alert a) {
                                AlertDto dto = new AlertDto(a.getAlertId(), a.getPatientId(), a.getType(),
                                        a.getSeverity(), a.getMessage(), a.getValue(), a.getTimestamp());
                                pool.submit(() -> workflow.handle(dto));
                            }

                            @Override
                            public void onError(Throwable t) {
                                LOG.warn("Flux gRPC interrompu : {}", t.getMessage());
                                closed.countDown();
                            }

                            @Override
                            public void onCompleted() {
                                closed.countDown();
                            }
                        });
                LOG.info("Abonne aux alertes gRPC sur {}:{}", host, port);
                closed.await();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            } catch (Exception e) {
                LOG.warn("Connexion gRPC impossible : {}", e.getMessage());
            } finally {
                ch.shutdownNow();
            }
            try {
                Thread.sleep(5000);
            } catch (InterruptedException e) {
                return;
            }
        }
    }

    @PreDestroy
    void stop() {
        running = false;
        pool.shutdownNow();
    }
}
