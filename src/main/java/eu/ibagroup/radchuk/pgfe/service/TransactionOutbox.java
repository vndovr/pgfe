package eu.ibagroup.radchuk.pgfe.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/**
 * Utility components to allow execution after the transaction is commited
 */
@Component
@Slf4j
public class TransactionOutbox {

    /**
     * There are some implementations for transactional outbox patterns on the marked that use database as a storage
     * This is just a simple sping-based piece of code to perform something after commit
     * @param runnable
     */
    public void afterCommit(Runnable runnable) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            public void afterCommit() {
                try {
                    runnable.run();
                } catch
                (Exception e) {
                    log.error(e.getMessage(), e);
                }
            }
        });
    }
}
