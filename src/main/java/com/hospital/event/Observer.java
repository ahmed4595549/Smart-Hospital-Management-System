package com.hospital.event;

public interface Observer<E> {
    void onEvent(E event);
}
