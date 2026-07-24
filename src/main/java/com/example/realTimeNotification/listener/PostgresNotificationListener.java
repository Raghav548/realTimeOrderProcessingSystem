package com.example.realTimeNotification.listener;

import com.example.realTimeNotification.dto.DatabaseNotification;
import com.example.realTimeNotification.dto.OrderEvent;
import com.example.realTimeNotification.service.NotificationService;
import com.example.realTimeNotification.websocket.OrderEventPublisher;
import tools.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.postgresql.PGConnection;
import org.postgresql.PGNotification;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

@Slf4j
@Component
@RequiredArgsConstructor
public class PostgresNotificationListener {

    @Value("${spring.datasource.url}")
    private String url;

    @Value("${spring.datasource.username}")
    private String username;

    @Value("${spring.datasource.password}")
    private String password;

    private final ObjectMapper objectMapper;
    private final NotificationService notificationService;
    private final OrderEventPublisher publisher;

    @Async
    public void startListening() {

        try {

            Connection connection = DriverManager.getConnection(
                    url,
                    username,
                    password
            );

            Statement statement = connection.createStatement();

            statement.execute("LISTEN order_changes");

            PGConnection pgConnection =
                    connection.unwrap(PGConnection.class);

            log.info("Listening on channel: order_changes");

            while (true) {

                statement.execute("SELECT 1");
                PGNotification[] notifications =
                        pgConnection.getNotifications();

                if (notifications != null) {

                    for (PGNotification notification : notifications) {

                        log.info("Received notification: {}", notification.getParameter());

                        OrderEvent event = objectMapper.readValue(
                                notification.getParameter(),
                                OrderEvent.class
                        );

                        publisher.publish(event);
                    }
                }

                Thread.sleep(200);
            }

        } catch (Exception ex) {

            log.error("Listener stopped", ex);
        }
    }

}