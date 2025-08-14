package io.pgfe;

import org.postgresql.PGConnection;
import org.postgresql.PGNotification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.boot.context.event.ApplicationStartedEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.lang.reflect.Method;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

@Component
public class PgfeListenerBeanPostProcessor implements BeanPostProcessor, ApplicationListener<ApplicationStartedEvent> {

    private static final Logger logger = LoggerFactory.getLogger(PgfeListenerBeanPostProcessor.class);

    private final DataSource dataSource;
    private final Map<String, Collection<ListenerMethod>> channelMethodMap = new HashMap<>();
    private final ExecutorService service = Executors.newWorkStealingPool();
    private final ExecutorService listenerExecutor = Executors.newSingleThreadExecutor();

    public PgfeListenerBeanPostProcessor(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
        for (Method method : bean.getClass().getDeclaredMethods()) {
            if (method.isAnnotationPresent(PgfeListener.class)) {
                PgfeListener listener = method.getAnnotation(PgfeListener.class);
                String channel = listener.channel();

                if (method.getParameterCount() == 1 && method.getParameterTypes()[0] == String.class) {
                    logger.info("Registering listener {} for PgSQL topic: {}", bean.getClass().getName() + '.' + method.getName(), channel);

                    channelMethodMap.computeIfAbsent(channel, k -> new ArrayList<>()).add(new ListenerMethod(bean, method));
                } else {
                    logger.warn("Listener method {} in {} must accept a single String parameter", method.getName(), bean.getClass().getName());
                }
            }
        }
        return bean;
    }

    private void startListening() {
        listenerExecutor.submit(() -> {
            while (true) {
                try (Connection connection = dataSource.getConnection();
                     Statement statement = connection.createStatement()) {

                    PGConnection pgConnection = connection.unwrap(PGConnection.class);

                    for (String channel : channelMethodMap.keySet()) {
                        statement.execute("LISTEN " + channel);
                        logger.info("Listening on channel: {}", channel);
                    }

                    while (!Thread.currentThread().isInterrupted()) {
                        PGNotification[] notifications = pgConnection.getNotifications(1000);
                        if (notifications != null) {
                            for (PGNotification notification : notifications) {
                                processNotification(notification);
                            }
                        }
                    }
                } catch (SQLException e) {
                    logger.error("Database error during listening: {}", e.getMessage(), e);
                    try {
                        TimeUnit.SECONDS.sleep(5);  // Retry after delay if connection fails
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        logger.warn("Listener thread interrupted during sleep", ie);
                    }
                }
            }
        });
    }

    private void processNotification(PGNotification notification) {
        String channel = notification.getName();
        String message = notification.getParameter();

        Collection<ListenerMethod> listenerMethods = channelMethodMap.get(channel);
        if (listenerMethods != null) {
            for (ListenerMethod listenerMethod : listenerMethods) {
                service.submit(() -> listenerMethod.invoke(message));
            }
        } else {
            logger.warn("No listener methods found for channel: {}", channel);
        }
    }

    @Override
    public void onApplicationEvent(ApplicationStartedEvent event) {
        startListening();
    }

    private static class ListenerMethod {
        private final Object bean;
        private final Method method;

        ListenerMethod(Object bean, Method method) {
            this.bean = bean;
            this.method = method;
        }

        void invoke(String message) {
            try {
                method.invoke(bean, message);
            } catch (Exception e) {
                logger.error("Failed to invoke listener method: {}", method.getName(), e);
            }
        }
    }
}