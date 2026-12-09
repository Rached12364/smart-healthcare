package com.msd.healthcare.telemetry;

import com.msd.healthcare.telemetry.grpc.Alert;
import com.msd.healthcare.telemetry.grpc.SubscribeRequest;
import com.msd.healthcare.telemetry.grpc.TelemetryServiceGrpc;
import com.msd.healthcare.telemetry.grpc.VitalSign;
import io.grpc.stub.ServerCallStreamObserver;
import io.grpc.stub.StreamObserver;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Logger;

/**
 * Centrale de surveillance : recoit les flux de constantes, detecte les depassements
 * de seuils critiques et diffuse immediatement les alertes aux abonnes.
 */
public class TelemetryServiceImpl extends TelemetryServiceGrpc.TelemetryServiceImplBase {

    private static final Logger LOG = Logger.getLogger(TelemetryServiceImpl.class.getName());

    static final double HR_MAX = 140, HR_MIN = 40, SPO2_MIN = 90, TEMP_MAX = 39.5;
    static final long COOLDOWN_MS = 30_000; // evite la tempete d'alertes identiques

    private final Set<StreamObserver<Alert>> subscribers = ConcurrentHashMap.newKeySet();
    private final Map<String, Long> lastAlert = new ConcurrentHashMap<>();

    /** Streaming bidirectionnel : capteur -> centrale (constantes), centrale -> capteur (alertes). */
    @Override
    public StreamObserver<VitalSign> streamVitals(StreamObserver<Alert> responseObserver) {
        return new StreamObserver<VitalSign>() {
            @Override
            public void onNext(VitalSign v) {
                for (Alert a : evaluate(v)) {
                    LOG.warning("ALERTE " + a.getType() + " patient=" + a.getPatientId() + " : " + a.getMessage());
                    broadcast(a);
                    try {
                        responseObserver.onNext(a);
                    } catch (RuntimeException ignored) {
                        // le capteur s'est deconnecte
                    }
                }
            }

            @Override
            public void onError(Throwable t) {
                LOG.info("Flux capteur interrompu : " + t.getMessage());
            }

            @Override
            public void onCompleted() {
                try {
                    responseObserver.onCompleted();
                } catch (RuntimeException ignored) {
                }
            }
        };
    }

    /** Server streaming : l'abonne recoit chaque alerte critique des sa detection. */
    @Override
    public void subscribeAlerts(SubscribeRequest request, StreamObserver<Alert> responseObserver) {
        ServerCallStreamObserver<Alert> s = (ServerCallStreamObserver<Alert>) responseObserver;
        subscribers.add(s);
        s.setOnCancelHandler(() -> subscribers.remove(s));
        LOG.info("Nouvel abonne aux alertes : " + request.getSubscriber());
    }

    private void broadcast(Alert a) {
        for (StreamObserver<Alert> sub : subscribers) {
            synchronized (sub) {
                try {
                    sub.onNext(a);
                } catch (RuntimeException e) {
                    subscribers.remove(sub);
                }
            }
        }
    }

    List<Alert> evaluate(VitalSign v) {
        List<Alert> out = new ArrayList<>();
        if (v.getHeartRate() > HR_MAX || (v.getHeartRate() > 0 && v.getHeartRate() < HR_MIN)) {
            add(out, v, "CRISE_CARDIAQUE", "Frequence cardiaque critique : " + (int) v.getHeartRate() + " bpm", v.getHeartRate());
        }
        if (v.getSpo2() > 0 && v.getSpo2() < SPO2_MIN) {
            add(out, v, "DETRESSE_RESPIRATOIRE", "SpO2 critique : " + (int) v.getSpo2() + " %", v.getSpo2());
        }
        if (v.getFallDetected()) {
            add(out, v, "CHUTE", "Chute detectee", 1);
        }
        if (v.getTemperature() > TEMP_MAX) {
            add(out, v, "FIEVRE_ELEVEE", "Temperature elevee : " + v.getTemperature() + " C", v.getTemperature());
        }
        return out;
    }

    private void add(List<Alert> out, VitalSign v, String type, String msg, double value) {
        String key = v.getPatientId() + ":" + type;
        long now = System.currentTimeMillis();
        Long last = lastAlert.get(key);
        if (last != null && now - last < COOLDOWN_MS) {
            return;
        }
        lastAlert.put(key, now);
        out.add(Alert.newBuilder()
                .setAlertId("ALT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .setPatientId(v.getPatientId())
                .setType(type)
                .setSeverity("CRITIQUE")
                .setMessage(msg)
                .setValue(value)
                .setTimestamp(Instant.now().toString())
                .build());
    }
}
