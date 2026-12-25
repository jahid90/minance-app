package io.jahiduls.minance.models;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class ModelsTest {

    @Test
    void amountRoundTripsIntAndString() {
        AmountImpl fromInt = AmountImpl.fromInt(12345);
        assertEquals(123, fromInt.fixed);
        assertEquals(45, fromInt.decimal);
        assertEquals(12345, fromInt.asInt());

        AmountImpl withCurrency = AmountImpl.builder().currency(Currency.INR).fixed(500).decimal(25).build();
        assertEquals("INR.50025", withCurrency.asString());
        assertEquals("INR.50025", new AmountImpl.AmountConverter().convertToDatabaseColumn(withCurrency));
    }

    @Test
    void dateRoundTripsIntAndConverter() {
        Date date = Date.fromInt(20261225);
        assertEquals(2026, date.year);
        assertEquals(12, date.month);
        assertEquals(25, date.day);
        assertEquals(20261225, date.asInt());

        Date.DateConverter converter = new Date.DateConverter();
        assertEquals(20261225, converter.convertToDatabaseColumn(date));
        assertEquals(date, converter.convertToEntityAttribute(20261225));
    }

    @Test
    void investmentPeriodAndInterestRateRoundTrip() {
        InvestmentPeriod period = InvestmentPeriod.fromInt(10615);
        assertEquals(1, period.years);
        assertEquals(6, period.months);
        assertEquals(15, period.days);
        assertEquals(10615, period.asInt());

        InvestmentPeriod.InvestmentPeriodConverter converter = new InvestmentPeriod.InvestmentPeriodConverter();
        assertEquals(10615, converter.convertToDatabaseColumn(period));
        assertEquals(period, converter.convertToEntityAttribute(10615));

        InterestRate rate = InterestRate.fromInt(725);
        assertEquals(7, rate.fixed);
        assertEquals(25, rate.decimal);
        assertEquals(725, rate.asInt());
    }

    @Test
    void userConverterRoundTrips() {
        User user = User.fromString("jahid");
        assertEquals("jahid", user.asString());
        User.UserConverter converter = new User.UserConverter();
        assertEquals("jahid", converter.convertToDatabaseColumn(user));
        assertEquals(user, converter.convertToEntityAttribute("jahid"));
    }
}
