package com.roomify.authentication_api.kafka;

import com.roomify.authentication_api.event.AuthEvent;

public interface AuthEventPublisher {

    void publish(AuthEvent event);
}
