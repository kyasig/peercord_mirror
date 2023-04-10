package edu.pacific.comp55.peercord.http.api.data.application;

import edu.pacific.comp55.peercord.http.api.application.PeerCordClient;
import reactor.core.publisher.Mono;

public class PeerCordObject {
    private final PeerCordClient peerCordClient;

    public PeerCordObject(PeerCordClient peerCordClient) {
        this.peerCordClient = peerCordClient;
    }

    public PeerCordClient getPeerCordClient() {
        return peerCordClient;
    }

    /**
     * Updates the instance of the object
     * @return the new version of the object
     */
    public Mono<? extends PeerCordObject> update() {
        throw new RuntimeException("Not Implemented");
    }
}
