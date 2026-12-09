package com.msd.healthcare.orchestrator;

import com.msd.healthcare.orchestrator.Dto.Intervention;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/** Diffusion SSE des interventions vers le client web (temps reel). */
@Component
public class InterventionHub {
    private final List<SseEmitter> emitters = new CopyOnWriteArrayList<>();

    public SseEmitter subscribe() {
        SseEmitter e = new SseEmitter(0L);
        emitters.add(e);
        e.onCompletion(() -> emitters.remove(e));
        e.onTimeout(() -> emitters.remove(e));
        e.onError(t -> emitters.remove(e));
        try {
            e.send(SseEmitter.event().name("hello").data("connected"));
        } catch (IOException ex) {
            emitters.remove(e);
        }
        return e;
    }

    public void publish(Intervention i) {
        for (SseEmitter e : emitters) {
            try {
                e.send(SseEmitter.event().name("intervention").data(i, MediaType.APPLICATION_JSON));
            } catch (Exception ex) {
                emitters.remove(e);
            }
        }
    }
}
