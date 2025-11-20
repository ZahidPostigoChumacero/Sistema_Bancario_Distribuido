package com.banknode.ra;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import jakarta.annotation.PostConstruct;

@Service
public class RicartAgrawalaService {

    @Value("${bank.nodeId}")
    private int nodeId;

    // bank.peers será una cadena separada por comas: "http://x:8082,http://x:8083"
    @Value("${bank.peers:}")
    private String peersProperty;

    private List<String> peers = new ArrayList<>();

    private final AtomicLong lamportClock = new AtomicLong(0);

    private volatile boolean requestingCS = false;
    private volatile boolean inCS = false;
    private volatile long requestTimestamp = 0L;

    private final List<RaMessage> deferredReplies
            = Collections.synchronizedList(new ArrayList<>());

    private CountDownLatch replyLatch;

    private final RestTemplate restTemplate = new RestTemplate();

    @PostConstruct
    public void init() {
        if (peersProperty != null && !peersProperty.isBlank()) {
            String[] arr = peersProperty.split(",");
            for (String p : arr) {
                String trimmed = p.trim();
                if (!trimmed.isEmpty()) {
                    peers.add(trimmed);
                }
            }
        }
        System.out.println("Nodo bancario inicializado. nodeId=" + nodeId + " peers=" + peers);
    }

    private long incrementClock() {
        return lamportClock.incrementAndGet();
    }

    private void updateClock(long receivedTimestamp) {
        lamportClock.updateAndGet(current -> Math.max(current, receivedTimestamp) + 1);
    }

    public void requestCriticalSection() {
        synchronized (this) {
            requestingCS = true;
            requestTimestamp = incrementClock();
            replyLatch = new CountDownLatch(peers.size());
        }

        RaMessage msg = new RaMessage();
        msg.setFromNodeId(nodeId);
        msg.setTimestamp(requestTimestamp);

        for (String peer : peers) {
            String url = peer + "/ra/request";
            try {
                restTemplate.exchange(
                        url,
                        HttpMethod.POST,
                        new HttpEntity<>(msg),
                        Void.class
                );
            } catch (Exception e) {
                System.err.println("Error enviando REQUEST a " + url + ": " + e.getMessage());
                // En un sistema real manejarías tolerancia a fallos aquí.
            }
        }

        try {
            replyLatch.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Interrumpido esperando respuestas RA", e);
        }

        synchronized (this) {
            inCS = true;
        }
        System.out.println("Nodo " + nodeId + " entra en sección crítica.");
    }

    public void releaseCriticalSection() {
        synchronized (this) {
            inCS = false;
            requestingCS = false;
        }

        synchronized (deferredReplies) {
            for (RaMessage pending : deferredReplies) {
                sendReply(); // simplificado
            }
            deferredReplies.clear();
        }

        System.out.println("Nodo " + nodeId + " sale de sección crítica.");
    }

    public void onRequest(RaMessage msg) {
        updateClock(msg.getTimestamp());

        boolean defer;
        synchronized (this) {
            if (inCS) {
                defer = true;
            } else if (requestingCS) {
                if (requestTimestamp < msg.getTimestamp()) {
                    defer = true;
                } else if (requestTimestamp == msg.getTimestamp() && nodeId < msg.getFromNodeId()) {
                    defer = true;
                } else {
                    defer = false;
                }
            } else {
                defer = false;
            }
        }

        if (defer) {
            deferredReplies.add(msg);
        } else {
            sendReply();
        }
    }

    public void onReply(RaMessage msg) {
        updateClock(msg.getTimestamp());
        if (replyLatch != null) {
            replyLatch.countDown();
        }
    }

    // Implementación didáctica: responde a todos los peers
    private void sendReply() {
        RaMessage reply = new RaMessage();
        reply.setFromNodeId(nodeId);
        reply.setTimestamp(incrementClock());

        for (String peer : peers) {
            String url = peer + "/ra/reply";
            try {
                restTemplate.exchange(
                        url,
                        HttpMethod.POST,
                        new HttpEntity<>(reply),
                        Void.class
                );
            } catch (Exception e) {
                System.err.println("Error enviando REPLY a " + url + ": " + e.getMessage());
            }
        }
    }
}
