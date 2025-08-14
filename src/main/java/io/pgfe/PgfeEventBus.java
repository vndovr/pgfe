package io.pgfe;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.datasource.DataSourceUtils;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

@Service
public class PgfeEventBus {

    private static final Logger logger = LoggerFactory.getLogger(PgfeEventBus.class);
    private final DataSource dataSource;

    @Autowired
    public PgfeEventBus(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public void publish(String channel, String message) {
        if (channel == null || channel.isEmpty() || message == null || message.isEmpty()) {
            throw new IllegalArgumentException("Channel and message must not be null or empty");
        }

        String sql = "NOTIFY " + channel + ", '" + message.replace("'", "''") + "'";

        try (Connection connection = DataSourceUtils.getConnection(dataSource);
             Statement statement = connection.createStatement()) {

            statement.executeUpdate(sql);

            if (logger.isDebugEnabled()) {
                logger.debug("Published message [{}] to channel [{}]", message, channel);
            }

        } catch (SQLException e) {
            String errorMessage = "Failed to publish message to channel " + channel;
            logger.error(errorMessage, e);
            throw new PublishEventException(errorMessage, e);
        }
    }

    public static class PublishEventException extends RuntimeException {
        public PublishEventException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}