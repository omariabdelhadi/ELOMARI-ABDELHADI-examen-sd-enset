package ma.enset.bank.transfer.commands;

import ma.enset.bank.transfer.coreapi.*;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class TransferAggregateTest {
    private AggregateTestFixture<TransferAggregate> fixture;
    private static final UUID ID = UUID.fromString("c08c49fd-bc3c-481f-a06b-c15fd09e29ca");
    private static final UUID BENEFICIARY_ID = UUID.fromString("8ef0c6c8-ef83-40fd-9b40-93874f4a7d09");
    private static final String SUFFICIENT_RIB = "111111111111111111111110";
    private static final String INSUFFICIENT_RIB = "222222222222222222222221";
    private static final Instant DATE = Instant.parse("2026-01-01T12:00:00Z");

    @BeforeEach void setUp() { fixture = new AggregateTestFixture<>(TransferAggregate.class); }

    @Test void createValidTransferAsPending() {
        fixture.givenNoPriorActivity()
                .when(create(SUFFICIENT_RIB, "250.00"))
                .expectSuccessfulHandlerExecution()
                .expectEvents(created(SUFFICIENT_RIB, "250.00"));
    }

    @Test void rejectAmountOfExactlyOneHundred() {
        fixture.givenNoPriorActivity().when(create(SUFFICIENT_RIB, "100.00"))
                .expectException(IllegalArgumentException.class);
    }

    @Test void rejectAmountBelowOneHundred() {
        fixture.givenNoPriorActivity().when(create(SUFFICIENT_RIB, "99.99"))
                .expectException(IllegalArgumentException.class);
    }

    @Test void rejectTransferWhenSimulatedBalanceIsInsufficient() {
        fixture.givenNoPriorActivity().when(create(INSUFFICIENT_RIB, "600.00"))
                .expectException(IllegalArgumentException.class);
    }

    @Test void executePendingTransfer() {
        fixture.given(created(SUFFICIENT_RIB, "250.00"))
                .when(new ExecuteTransferCommand(ID))
                .expectSuccessfulHandlerExecution().expectEvents(new TransferExecutedEvent(ID));
    }

    @Test void rejectPendingTransfer() {
        fixture.given(created(SUFFICIENT_RIB, "250.00"))
                .when(new RejectTransferCommand(ID))
                .expectSuccessfulHandlerExecution().expectEvents(new TransferRejectedEvent(ID));
    }

    @Test void cancelPendingTransfer() {
        fixture.given(created(SUFFICIENT_RIB, "250.00"))
                .when(new CancelTransferCommand(ID))
                .expectSuccessfulHandlerExecution().expectEvents(new TransferCanceledEvent(ID));
    }

    @ParameterizedTest(name = "{0} ne peut pas être suivi de {1}")
    @MethodSource("forbiddenTransitions")
    void rejectEveryTransitionFromFinalStatuses(TransferStatus finalStatus, String nextAction, Object command) {
        fixture.given(created(SUFFICIENT_RIB, "250.00"), finalEvent(finalStatus))
                .when(command)
                .expectException(IllegalStateException.class);
    }

    static Stream<Arguments> forbiddenTransitions() {
        return Stream.of(TransferStatus.EXECUTED, TransferStatus.REJECTED, TransferStatus.CANCELED)
                .flatMap(status -> Stream.of(
                        Arguments.of(status, "EXECUTED", (Object) new ExecuteTransferCommand(ID)),
                        Arguments.of(status, "REJECTED", (Object) new RejectTransferCommand(ID)),
                        Arguments.of(status, "CANCELED", (Object) new CancelTransferCommand(ID))));
    }

    private static Object finalEvent(TransferStatus status) {
        return switch (status) {
            case EXECUTED -> new TransferExecutedEvent(ID);
            case REJECTED -> new TransferRejectedEvent(ID);
            case CANCELED -> new TransferCanceledEvent(ID);
            case PENDING -> throw new IllegalArgumentException("PENDING n'est pas un état final.");
        };
    }

    private static CreateTransferCommand create(String rib, String amount) {
        return new CreateTransferCommand(ID, BENEFICIARY_ID, rib, new BigDecimal(amount),
                "Virement de test", DATE, TransferType.NORMAL);
    }

    private static TransferCreatedEvent created(String rib, String amount) {
        return new TransferCreatedEvent(ID, BENEFICIARY_ID, rib, new BigDecimal(amount),
                "Virement de test", DATE, TransferType.NORMAL);
    }
}
