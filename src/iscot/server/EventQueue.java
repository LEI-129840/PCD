package iscot.server;

import java.util.ArrayDeque;
import java.util.Deque;

import iscot.events.Event;

public class EventQueue {
    private final Deque<Event> queue = new ArrayDeque<>();
    private final Object lock = new Object();

    public void enqueue(Event event) {
        if (event == null) {
            return;
        }
        synchronized (lock) {
            queue.addLast(event);
            lock.notifyAll();
        }
    }

    public Event dequeue() throws InterruptedException {
        synchronized (lock) {
            while (queue.isEmpty()) {
                lock.wait();
            }
            return queue.removeFirst();
        }
    }

    public int size() {
        synchronized (lock) {
            return queue.size();
        }
    }
}