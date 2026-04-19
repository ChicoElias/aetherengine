package io.aetherengine.modules.telemetry.infrastructure;

import io.aetherengine.platform.observability.TelemetryMeterNames;
import io.aetherengine.modules.telemetry.domain.EventTelemetrySnapshot;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.DistributionSummary;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Component;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.LongAdder;

@Component
public class RealtimeMetrics {

    private static final int MAX_LATENCY_SAMPLES = 1024;

    private final AtomicInteger activeSessions = new AtomicInteger();
    private final AtomicInteger connectedPlayers = new AtomicInteger();
    private final LongAdder publishedEventsTotal = new LongAdder();
    private final LongAdder failedEventsTotal = new LongAdder();
    private final Counter publishedEvents;
    private final Counter failedEvents;
    private final DistributionSummary eventLatency;
    private final LatencyWindow overallLatencyWindow = new LatencyWindow(MAX_LATENCY_SAMPLES);
    private final ConcurrentMap<String, SessionEventMetrics> sessionMetrics = new ConcurrentHashMap<>();

    public RealtimeMetrics(MeterRegistry meterRegistry) {
        Gauge.builder(TelemetryMeterNames.ACTIVE_SESSIONS, activeSessions, AtomicInteger::get)
                .description("Current number of active sessions")
                .register(meterRegistry);

        Gauge.builder(TelemetryMeterNames.CONNECTED_PLAYERS, connectedPlayers, AtomicInteger::get)
                .description("Current number of connected players")
                .register(meterRegistry);

        publishedEvents = Counter.builder(TelemetryMeterNames.EVENTS_PUBLISHED)
                .description("Total number of published game events")
                .register(meterRegistry);

        failedEvents = Counter.builder(TelemetryMeterNames.EVENT_FAILURES)
                .description("Total number of failed game events")
                .register(meterRegistry);

        eventLatency = DistributionSummary.builder(TelemetryMeterNames.EVENT_LATENCY)
                .description("Observed game event latency in milliseconds")
                .baseUnit("milliseconds")
                .publishPercentiles(0.95, 0.99)
                .register(meterRegistry);
    }

    public void setActiveSessions(int value) {
        activeSessions.set(value);
    }

    public void setConnectedPlayers(int value) {
        connectedPlayers.set(value);
    }

    public void recordPublishedEvent(String sessionId) {
        publishedEventsTotal.increment();
        publishedEvents.increment();
        sessionMetrics(sessionId).publishedEvents().increment();
    }

    public void recordFailedEvent(String sessionId) {
        failedEventsTotal.increment();
        failedEvents.increment();
        sessionMetrics(sessionId).failedEvents().increment();
    }

    public void recordEventLatency(String sessionId, double latencyMillis) {
        eventLatency.record(latencyMillis);
        overallLatencyWindow.record(latencyMillis);
        sessionMetrics(sessionId).latencyWindow().record(latencyMillis);
    }

    public EventTelemetrySnapshot overallSnapshot() {
        LatencySummary summary = overallLatencyWindow.snapshot();
        return new EventTelemetrySnapshot(
                publishedEventsTotal.sum(),
                failedEventsTotal.sum(),
                summary.averageLatencyMs(),
                summary.p95LatencyMs(),
                summary.p99LatencyMs()
        );
    }

    public EventTelemetrySnapshot sessionSnapshot(String sessionId) {
        return sessionMetrics.getOrDefault(sessionId, SessionEventMetrics.empty())
                .snapshot();
    }

    private SessionEventMetrics sessionMetrics(String sessionId) {
        return sessionMetrics.computeIfAbsent(sessionId, unused -> new SessionEventMetrics());
    }

    private record SessionEventMetrics(LongAdder publishedEvents,
                                       LongAdder failedEvents,
                                       LatencyWindow latencyWindow) {

        private static SessionEventMetrics empty() {
            return new SessionEventMetrics(new LongAdder(), new LongAdder(), new LatencyWindow(MAX_LATENCY_SAMPLES));
        }

        private SessionEventMetrics() {
            this(new LongAdder(), new LongAdder(), new LatencyWindow(MAX_LATENCY_SAMPLES));
        }

        private EventTelemetrySnapshot snapshot() {
            LatencySummary summary = latencyWindow.snapshot();
            return new EventTelemetrySnapshot(
                    publishedEvents.sum(),
                    failedEvents.sum(),
                    summary.averageLatencyMs(),
                    summary.p95LatencyMs(),
                    summary.p99LatencyMs()
            );
        }
    }

    private static final class LatencyWindow {

        private final int maxSamples;
        private final ArrayDeque<Double> samples = new ArrayDeque<>();
        private double totalLatencyMs;

        private LatencyWindow(int maxSamples) {
            this.maxSamples = maxSamples;
        }

        private synchronized void record(double latencyMillis) {
            samples.addLast(latencyMillis);
            totalLatencyMs += latencyMillis;

            while (samples.size() > maxSamples) {
                totalLatencyMs -= samples.removeFirst();
            }
        }

        private synchronized LatencySummary snapshot() {
            if (samples.isEmpty()) {
                return LatencySummary.empty();
            }

            double[] orderedLatencies = samples.stream()
                    .mapToDouble(Double::doubleValue)
                    .toArray();
            Arrays.sort(orderedLatencies);

            return new LatencySummary(
                    totalLatencyMs / samples.size(),
                    percentile(orderedLatencies, 0.95),
                    percentile(orderedLatencies, 0.99)
            );
        }

        private double percentile(double[] orderedLatencies, double percentile) {
            int index = (int) Math.ceil(percentile * orderedLatencies.length) - 1;
            int boundedIndex = Math.max(index, 0);
            return orderedLatencies[Math.min(boundedIndex, orderedLatencies.length - 1)];
        }
    }

    private record LatencySummary(double averageLatencyMs,
                                  double p95LatencyMs,
                                  double p99LatencyMs) {

        private static LatencySummary empty() {
            return new LatencySummary(0.0, 0.0, 0.0);
        }
    }
}
