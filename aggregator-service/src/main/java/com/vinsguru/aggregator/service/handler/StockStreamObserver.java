package com.vinsguru.aggregator.service.handler;

import io.grpc.stub.StreamObserver;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

@Slf4j
@Service
public class StockStreamObserver<PriceUpdate> implements StreamObserver<PriceUpdate> {


    // private static final Logger log = LoggerFactory.getLogger(UserStreamObserver.class);

    // emitter to save streams
    private final Set<SseEmitter> emitters = Collections.synchronizedSet(new HashSet<>());
    private final long sseTimeout;

    public StockStreamObserver() {
        this.sseTimeout = 300000; // default timeout
    }

    public SseEmitter createEmitter(){
        var emitter = new SseEmitter(this.sseTimeout);
        this.emitters.add(emitter);
        emitter.onTimeout(() -> this.emitters.remove(emitter));
        emitter.onError(ex -> this.emitters.remove(emitter));
        return emitter;
    }

    public void getPriceUpdate(PriceUpdate priceUpdate){

        }
    }
    @Override
    public void onNext(PriceUpdate priceUpdate) {
        synchronized (this.emitters) {
            for (SseEmitter emitter : this.emitters) {
                try {
                    emitter.send(priceUpdate);
                } catch (Exception e) {
                    log.error("Error sending price update to emitter: {}", e.getMessage());
                    this.emitters.remove(emitter);
                }
            }
        }
    }

    @Override
    public void onError(Throwable throwable) {
    }

    @Override
    public void onCompleted() {

    }
}
