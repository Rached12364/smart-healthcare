package com.msd.healthcare.telemetry;

import com.msd.healthcare.telemetry.grpc.Alert;
import com.msd.healthcare.telemetry.grpc.TelemetryServiceGrpc;
import com.msd.healthcare.telemetry.grpc.VitalSign;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.stub.StreamObserver;

import java.time.Instant;
import java.util.Random;
import java.util.concurrent.CountDownLatch;

/**
 * Capteur IoT virtuel : simple script qui streame des constantes vers la centrale
 * et injecte periodiquement une situation critique.
 *
 * Variables : GRPC_HOST, GRPC_PORT, PERIOD_MS (1000), CRITICAL_EVERY_TICKS (20)
 */
public class SensorSimulator {

    static final String[] PATIENTS = {"P001", "P002", "P003", "P004"};
    static final Random RND = new Random();

    public static void main(String[] args) throws Exception {
        String host = System.getenv().getOrDefault("GRPC_HOST", "localhost");
        int port = Integer.parseInt(System.getenv().getOrDefault("GRPC_PORT", "9090"));
        long period = Long.parseLong(System.getenv().getOrDefault("PERIOD_MS", "1000"));
        int criticalEvery = Integer.parseInt(System.getenv().getOrDefault("CRITICAL_EVERY_TICKS", "20"));

        while (true) {
            ManagedChannel channel = ManagedChannelBuilder.forAddress(host, port).usePlaintext().build();
            CountDownLatch done = new CountDownLatch(1);
            try {
                StreamObserver<VitalSign> out = TelemetryServiceGrpc.newStub(channel).streamVitals(new StreamObserver<Alert>() {
                    @Override
                    public void onNext(Alert a) {
                        System.out.println("[capteur] alerte confirmee par la centrale : " + a.getType() + " / " + a.getPatientId());
                    }

                    @Override
                    public void onError(Throwable t) {
                        System.out.println("[capteur] erreur : " + t.getMessage());
                        done.countDown();
                    }

                    @Override
                    public void onCompleted() {
                        done.countDown();
                    }
                });
                System.out.println("[capteur] connecte a " + host + ":" + port);
                long tick = 0;
                while (done.getCount() > 0) {
                    tick++;
                    boolean critical = tick % criticalEvery == 0;
                    String criticalPatient = PATIENTS[RND.nextInt(PATIENTS.length)];
                    int scenario = RND.nextInt(4);
                    for (String p : PATIENTS) {
                        out.onNext(critical && p.equals(criticalPatient) ? critical(p, scenario) : normal(p));
                    }
                    Thread.sleep(period);
                }
            } catch (Exception e) {
                System.out.println("[capteur] session terminee : " + e.getMessage());
            } finally {
                channel.shutdownNow();
            }
            Thread.sleep(3000); // reconnexion
        }
    }

    static VitalSign.Builder base(String p) {
        return VitalSign.newBuilder().setPatientId(p).setTimestamp(Instant.now().toString());
    }

    static VitalSign normal(String p) {
        return base(p)
                .setHeartRate(60 + RND.nextInt(30))
                .setSpo2(95 + RND.nextInt(5))
                .setTemperature(36.4 + RND.nextDouble())
                .build();
    }

    static VitalSign critical(String p, int scenario) {
        VitalSign.Builder b = base(p).setHeartRate(75).setSpo2(97).setTemperature(36.8);
        switch (scenario) {
            case 0: b.setHeartRate(165); break;
            case 1: b.setSpo2(84); break;
            case 2: b.setFallDetected(true); break;
            default: b.setTemperature(40.1); break;
        }
        return b.build();
    }
}
