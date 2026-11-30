package entity;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import utility.GameRandom;

import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DisplayName("Weather is a fixed property of the world")
class WeatherDeterminismTest {

    private static final String SCHOOL = "Generic High";

    @Test
    @DisplayName("Asking for a day's weather again gives the same answer")
    void testSameDayGivesSameWeather() {
        GameRandom.reset();
        GameRandom.initialize(31337L);
        Weather weather = new Weather(SCHOOL);

        for (int day = 16; day < 30; day++) {
            Date date = new GregorianCalendar(2004, Calendar.AUGUST, day).getTime();
            WeatherPatterns[] first = weather.determineWeatherAMPM(date);
            GameRandom.nextInt(100);
            WeatherPatterns[] second = weather.determineWeatherAMPM(date);
            assertEquals(Arrays.asList(first), Arrays.asList(second),
                    "Weather for August " + day + " should not change between lookups");
        }
    }

    @Test
    @DisplayName("Looking up the weather does not advance the shared random stream")
    void testWeatherLookupDoesNotAdvanceSharedStream() {
        Date date = new GregorianCalendar(2004, Calendar.AUGUST, 16).getTime();

        GameRandom.reset();
        GameRandom.initialize(31337L);
        int expected = GameRandom.nextInt(1_000_000);

        GameRandom.reset();
        GameRandom.initialize(31337L);
        new Weather(SCHOOL).determineWeatherAMPM(date);

        assertEquals(expected, GameRandom.nextInt(1_000_000),
                "The forecast is shown at times that depend on the player, so it must not move the world's stream");
    }
}
