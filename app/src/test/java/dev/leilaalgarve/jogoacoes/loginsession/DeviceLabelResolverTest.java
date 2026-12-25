package dev.leilaalgarve.jogoacoes.loginsession;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class DeviceLabelResolverTest {

    private static final String CHROMIUM_SEC_CH_UA = "\"Not_A Brand\";v=\"24\", \"Chromium\";v=\"131\"";

    @Test
    void resolvesFullClientHintsIntoAFormattedLabel() {
        // when
        String label = DeviceLabelResolver.resolve(CHROMIUM_SEC_CH_UA, "\"Windows\"", "\"15.0.0\"", "?0", null);

        // then
        assertThat(label).isEqualTo("Windows 15.0.0 · Chromium 131");
    }

    @Test
    void appendsAMobileSuffixWhenSecChUaMobileIsTrue() {
        // when
        String label = DeviceLabelResolver.resolve(CHROMIUM_SEC_CH_UA, "\"Android\"", "\"14\"", "?1", null);

        // then
        assertThat(label).isEqualTo("Android 14 · Chromium 131 (mobile)");
    }

    @Test
    void ignoresTheGreasedFakeBrandEntry() {
        // given
        String secChUa = "\" Not A;Brand\";v=\"99\", \"Chromium\";v=\"131\", \"Google Chrome\";v=\"131\"";

        // when
        String label = DeviceLabelResolver.resolve(secChUa, "\"Windows\"", "\"15.0.0\"", "?0", null);

        // then
        assertThat(label).isEqualTo("Windows 15.0.0 · Chromium 131");
    }

    @Test
    void buildsSomethingFromPlatformAloneWhenTheOtherHintsAreMissing() {
        // when
        String label = DeviceLabelResolver.resolve(null, "\"Linux\"", null, null, null);

        // then
        assertThat(label).isEqualTo("Linux");
    }

    @Test
    void fallsBackToTheRawUserAgentWhenNoClientHintsArePresent() {
        // when
        String label = DeviceLabelResolver.resolve(null, null, null, null, "Mozilla/5.0 (Test)");

        // then
        assertThat(label).isEqualTo("Mozilla/5.0 (Test)");
    }

    @Test
    void fallsBackToUnknownDeviceWhenNeitherClientHintsNorUserAgentArePresent() {
        // when
        String label = DeviceLabelResolver.resolve(null, null, null, null, null);

        // then
        assertThat(label).isEqualTo(DeviceLabelResolver.UNKNOWN_DEVICE);
    }

    @Test
    void treatsABlankUserAgentTheSameAsAMissingOne() {
        // when
        String label = DeviceLabelResolver.resolve(null, null, null, null, "   ");

        // then
        assertThat(label).isEqualTo(DeviceLabelResolver.UNKNOWN_DEVICE);
    }

    @Test
    void aBlankPlatformFallsThroughToUserAgentInsteadOfAnEmptyClientHintsLabel() {
        // when
        String label = DeviceLabelResolver.resolve(CHROMIUM_SEC_CH_UA, "   ", "\"15.0.0\"", "?0", "Mozilla/5.0 (Test)");

        // then
        assertThat(label).isEqualTo("Mozilla/5.0 (Test)");
    }
}
