package data;

import config.ConfigManager;

public final class TestData {

    private TestData() {
    }

    /**
     * Resolves credentials from {@link ConfigManager} (CLI -D or OS/CI env vars)
     * so secrets are never stored in version-controlled files.
     */
    public static UserCredentials defaultUser() {
        ConfigManager config = ConfigManager.getInstance();
        return new UserCredentials(config.userEmail(), config.userPassword());
    }

    public static final EventData SAMPLE_EVENT = new EventData(
            "Piyush",
            "TEST",
            "Sports",
            "Test City",
            "Test place",
            "2027-11-18T01:00",
            "1000",
            "100"
    );

    public static final BookingData SAMPLE_BOOKING = new BookingData(
            "Test 1",
            "teest@email.com",
            "+91 9511840613"
    );
}
