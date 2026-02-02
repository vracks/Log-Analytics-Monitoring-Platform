package com.lamp.notification.service;

import com.lamp.notification.dto.AlertEvent;
import com.lamp.notification.model.NotificationChannel;
import com.lamp.notification.model.NotificationHistory;
import com.lamp.notification.repository.NotificationChannelRepository;
import com.lamp.notification.repository.NotificationHistoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Instant;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationDispatchService {

    private final NotificationChannelRepository channelRepository;
    private final NotificationHistoryRepository historyRepository;
    private final JavaMailSender mailSender;
    private final WebClient webClient;

    @Async
    public void dispatchAlert(AlertEvent event) {
        log.info("Dispatching notifications for alert instance: {} rule: {}", event.getAlertInstanceId(), event.getRuleName());

        List<NotificationChannel> channels = resolveChannels(event);

        if (channels.isEmpty()) {
            log.warn("No notification channels found for alert instance: {}", event.getAlertInstanceId());
            return;
        }

        for (NotificationChannel channel : channels) {
            dispatchToChannel(channel, event);
        }
    }

    @Async
    public void sendTestNotification(NotificationChannel channel, String message) {
        log.info("Sending test notification to channel: {} ({})", channel.getName(), channel.getType());

        NotificationHistory history = NotificationHistory.builder()
                .channelId(channel.getId())
                .channelType(channel.getType())
                .status("pending")
                .build();

        try {
            switch (channel.getType()) {
                case "email" -> sendEmail(channel, "LAMP Test Notification", message != null ? message : "This is a test notification from LAMP.");
                case "slack" -> sendSlack(channel, message != null ? message : "This is a test notification from LAMP.");
                case "webhook" -> sendWebhook(channel, Map.of("type", "test", "message", message != null ? message : "Test notification"));
                case "teams" -> sendTeams(channel, message != null ? message : "This is a test notification from LAMP.");
                case "pagerduty" -> sendPagerDuty(channel, "test", "info", message != null ? message : "Test notification");
                default -> throw new IllegalArgumentException("Unknown channel type: " + channel.getType());
            }
            history.setStatus("sent");
            history.setSentAt(Instant.now());
            log.info("Test notification sent to channel: {}", channel.getName());
        } catch (Exception e) {
            history.setStatus("failed");
            history.setErrorMessage(e.getMessage());
            log.error("Failed to send test notification to channel: {}", channel.getName(), e);
        }

        historyRepository.save(history);
    }

    private List<NotificationChannel> resolveChannels(AlertEvent event) {
        List<NotificationChannel> channels = new ArrayList<>();

        if (event.getNotificationChannels() != null && event.getNotificationChannels().length > 0) {
            List<UUID> channelIds = Arrays.asList(event.getNotificationChannels());
            channels = channelRepository.findByIdIn(channelIds);
        }

        if (channels.isEmpty()) {
            channels = channelRepository.findByIsDefaultTrueAndEnabledTrue();
        }

        return channels.stream()
                .filter(NotificationChannel::isEnabled)
                .toList();
    }

    private void dispatchToChannel(NotificationChannel channel, AlertEvent event) {
        NotificationHistory history = NotificationHistory.builder()
                .alertInstanceId(event.getAlertInstanceId())
                .channelId(channel.getId())
                .channelType(channel.getType())
                .status("pending")
                .build();

        try {
            String subject = buildSubject(event);
            String body = buildBody(event);

            switch (channel.getType()) {
                case "email" -> sendEmail(channel, subject, body);
                case "slack" -> sendSlack(channel, body);
                case "webhook" -> sendWebhook(channel, buildWebhookPayload(event));
                case "teams" -> sendTeams(channel, body);
                case "pagerduty" -> sendPagerDuty(channel, event.getStatus(), event.getSeverity(), body);
                default -> throw new IllegalArgumentException("Unknown channel type: " + channel.getType());
            }

            history.setStatus("sent");
            history.setSentAt(Instant.now());
            log.info("Notification sent to channel: {} ({}) for alert: {}", channel.getName(), channel.getType(), event.getAlertInstanceId());
        } catch (Exception e) {
            history.setStatus("failed");
            history.setErrorMessage(e.getMessage());
            log.error("Failed to send notification to channel: {} ({}) for alert: {}", channel.getName(), channel.getType(), event.getAlertInstanceId(), e);
        }

        historyRepository.save(history);
    }

    private void sendEmail(NotificationChannel channel, String subject, String body) {
        Map<String, Object> config = channel.getConfig();
        String to = (String) config.getOrDefault("to", "admin@lamp.local");

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject(subject);
        message.setText(body);
        message.setFrom((String) config.getOrDefault("from", "alerts@lamp.local"));
        mailSender.send(message);
    }

    private void sendSlack(NotificationChannel channel, String text) {
        Map<String, Object> config = channel.getConfig();
        String webhookUrl = (String) config.get("webhookUrl");
        if (webhookUrl == null) {
            throw new IllegalArgumentException("Slack webhook URL not configured");
        }

        Map<String, Object> payload = Map.of(
                "text", text,
                "channel", config.getOrDefault("channel", "#alerts"),
                "username", config.getOrDefault("username", "LAMP Alerts")
        );

        webClient.post()
                .uri(webhookUrl)
                .bodyValue(payload)
                .retrieve()
                .bodyToMono(String.class)
                .block();
    }

    private void sendWebhook(NotificationChannel channel, Map<String, Object> payload) {
        Map<String, Object> config = channel.getConfig();
        String url = (String) config.get("url");
        if (url == null) {
            throw new IllegalArgumentException("Webhook URL not configured");
        }

        var request = webClient.post().uri(url);
        Object headers = config.get("headers");
        if (headers instanceof Map) {
            ((Map<?, ?>) headers).forEach((key, value) ->
                    request.header(String.valueOf(key), String.valueOf(value)));
        }

        request.bodyValue(payload)
                .retrieve()
                .bodyToMono(String.class)
                .block();
    }

    private void sendTeams(NotificationChannel channel, String text) {
        Map<String, Object> config = channel.getConfig();
        String webhookUrl = (String) config.get("webhookUrl");
        if (webhookUrl == null) {
            throw new IllegalArgumentException("Teams webhook URL not configured");
        }

        Map<String, Object> payload = Map.of(
                "@type", "MessageCard",
                "@context", "http://schema.org/extensions",
                "summary", "LAMP Alert",
                "text", text
        );

        webClient.post()
                .uri(webhookUrl)
                .bodyValue(payload)
                .retrieve()
                .bodyToMono(String.class)
                .block();
    }

    private void sendPagerDuty(NotificationChannel channel, String status, String severity, String description) {
        Map<String, Object> config = channel.getConfig();
        String routingKey = (String) config.get("routingKey");
        if (routingKey == null) {
            throw new IllegalArgumentException("PagerDuty routing key not configured");
        }

        String eventAction = "resolved".equals(status) ? "resolve" : "trigger";

        Map<String, Object> payload = Map.of(
                "routing_key", routingKey,
                "event_action", eventAction,
                "payload", Map.of(
                        "summary", description,
                        "severity", mapPagerDutySeverity(severity),
                        "source", "LAMP Platform"
                )
        );

        webClient.post()
                .uri("https://events.pagerduty.com/v2/enqueue")
                .bodyValue(payload)
                .retrieve()
                .bodyToMono(String.class)
                .block();
    }

    private String mapPagerDutySeverity(String severity) {
        return switch (severity) {
            case "critical" -> "critical";
            case "high" -> "error";
            case "medium" -> "warning";
            default -> "info";
        };
    }

    private String buildSubject(AlertEvent event) {
        return String.format("[%s] %s - %s",
                event.getSeverity().toUpperCase(),
                event.getStatus().toUpperCase(),
                event.getRuleName());
    }

    private String buildBody(AlertEvent event) {
        StringBuilder sb = new StringBuilder();
        sb.append("Alert: ").append(event.getRuleName()).append("\n");
        sb.append("Status: ").append(event.getStatus()).append("\n");
        sb.append("Severity: ").append(event.getSeverity()).append("\n");
        sb.append("Triggered: ").append(event.getTriggeredAt()).append("\n");

        if (event.getValue() != null) {
            sb.append("Value: ").append(event.getValue()).append("\n");
        }
        if (event.getResolvedAt() != null) {
            sb.append("Resolved: ").append(event.getResolvedAt()).append("\n");
        }

        if (event.getLabels() != null && !event.getLabels().isEmpty()) {
            sb.append("\nLabels:\n");
            event.getLabels().forEach((k, v) -> sb.append("  ").append(k).append(": ").append(v).append("\n"));
        }

        if (event.getAnnotations() != null && !event.getAnnotations().isEmpty()) {
            sb.append("\nAnnotations:\n");
            event.getAnnotations().forEach((k, v) -> sb.append("  ").append(k).append(": ").append(v).append("\n"));
        }

        return sb.toString();
    }

    private Map<String, Object> buildWebhookPayload(AlertEvent event) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("alertInstanceId", event.getAlertInstanceId());
        payload.put("ruleId", event.getRuleId());
        payload.put("ruleName", event.getRuleName());
        payload.put("status", event.getStatus());
        payload.put("severity", event.getSeverity());
        payload.put("value", event.getValue());
        payload.put("labels", event.getLabels());
        payload.put("annotations", event.getAnnotations());
        payload.put("triggeredAt", event.getTriggeredAt());
        payload.put("resolvedAt", event.getResolvedAt());
        return payload;
    }
}
