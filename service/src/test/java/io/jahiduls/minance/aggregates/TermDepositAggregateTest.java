package io.jahiduls.minance.aggregates;

import io.jahiduls.minance.commands.CreateTermDepositCommand;
import io.jahiduls.minance.commands.UpdateTermDepositAmountCommand;
import io.jahiduls.minance.commands.UpdateTermDepositDepositorCommand;
import io.jahiduls.minance.commands.UpdateTermDepositInterestRateCommand;
import io.jahiduls.minance.commands.UpdateTermDepositMaturityInstructionCommand;
import io.jahiduls.minance.commands.UpdateTermDepositPeriodCommand;
import io.jahiduls.minance.events.TermDepositAmountUpdatedEvent;
import io.jahiduls.minance.events.TermDepositCreatedEvent;
import io.jahiduls.minance.events.TermDepositDepositorUpdatedEvent;
import io.jahiduls.minance.events.TermDepositInterestRateUpdatedEvent;
import io.jahiduls.minance.events.TermDepositMaturityInstructionUpdatedEvent;
import io.jahiduls.minance.events.TermDepositPeriodUpdatedEvent;
import io.jahiduls.minance.models.AmountImpl;
import io.jahiduls.minance.models.Currency;
import io.jahiduls.minance.models.Date;
import io.jahiduls.minance.models.InterestRate;
import io.jahiduls.minance.models.InterestType;
import io.jahiduls.minance.models.InvestmentPeriod;
import io.jahiduls.minance.models.MaturityInstruction;
import io.jahiduls.minance.models.User;
import java.util.UUID;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.axonframework.test.aggregate.FixtureConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TermDepositAggregateTest {

    private FixtureConfiguration<TermDepositAggregate> fixture;
    private UUID id;
    private User user;
    private Date createdOn;

    @BeforeEach
    void setUp() {
        fixture = new AggregateTestFixture<>(TermDepositAggregate.class);
        id = UUID.randomUUID();
        user = User.fromString("alice");
        createdOn = Date.builder().year(2026).month(12).day(25).build();
    }

    @Test
    void createTermDepositEmitsCreatedEvent() {
        fixture.givenNoPriorActivity()
                .when(CreateTermDepositCommand.builder().id(id).user(user).createdOn(createdOn).build())
                .expectSuccessfulHandlerExecution()
                .expectEvents(TermDepositCreatedEvent.builder().id(id).user(user).createdOn(createdOn).build());
    }

    @Test
    void updateAmountEmitsAmountUpdatedEvent() {
        AmountImpl amount = AmountImpl.builder().currency(Currency.INR).fixed(1000).decimal(50).build();
        fixture.given(TermDepositCreatedEvent.builder().id(id).user(user).createdOn(createdOn).build())
                .when(UpdateTermDepositAmountCommand.builder().id(id).amount(amount).build())
                .expectSuccessfulHandlerExecution()
                .expectEvents(TermDepositAmountUpdatedEvent.builder().id(id).amount(amount).build());
    }

    @Test
    void updatePeriodEmitsPeriodUpdatedEvent() {
        InvestmentPeriod period = InvestmentPeriod.builder().years(1).months(6).days(0).build();
        fixture.given(TermDepositCreatedEvent.builder().id(id).user(user).createdOn(createdOn).build())
                .when(UpdateTermDepositPeriodCommand.builder().id(id).period(period).build())
                .expectSuccessfulHandlerExecution()
                .expectEvents(TermDepositPeriodUpdatedEvent.builder().id(id).period(period).build());
    }

    @Test
    void updateMaturityInstructionEmitsEvent() {
        fixture.given(TermDepositCreatedEvent.builder().id(id).user(user).createdOn(createdOn).build())
                .when(UpdateTermDepositMaturityInstructionCommand.builder()
                        .id(id)
                        .maturity(MaturityInstruction.REINVEST_PRINCIPLE_AND_INTEREST)
                        .build())
                .expectSuccessfulHandlerExecution()
                .expectEvents(TermDepositMaturityInstructionUpdatedEvent.builder()
                        .id(id)
                        .maturityInstruction(MaturityInstruction.REINVEST_PRINCIPLE_AND_INTEREST)
                        .build());
    }

    @Test
    void updateDepositorAndInterestRateEmitEvents() {
        InterestRate rate = InterestRate.builder().fixed(7).decimal(25).type(InterestType.COMPOUND).build();
        fixture.given(TermDepositCreatedEvent.builder().id(id).user(user).createdOn(createdOn).build())
                .when(UpdateTermDepositDepositorCommand.builder().id(id).depositor("SBI").build())
                .expectSuccessfulHandlerExecution()
                .expectEvents(TermDepositDepositorUpdatedEvent.builder().id(id).depositor("SBI").build());

        fixture.given(TermDepositCreatedEvent.builder().id(id).user(user).createdOn(createdOn).build())
                .when(UpdateTermDepositInterestRateCommand.builder().id(id).interestRate(rate).build())
                .expectSuccessfulHandlerExecution()
                .expectEvents(TermDepositInterestRateUpdatedEvent.builder().id(id).interestRate(rate).build());
    }
}
