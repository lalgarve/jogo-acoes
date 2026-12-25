package dev.leilaalgarve.jogoacoes.emailservice.domain;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Spec 05-047: one test per outcome, against docker-compose.yml's real CoreDNS test zone
 * (docker/dns/test.zone) on its host port -- no mocked resolver.
 */
class DnsMailDomainLookupIT {

    private final DnsMailDomainLookup lookup =
            new DnsMailDomainLookup(List.of("localhost:1053"), Duration.ofSeconds(1));

    @Test
    void aDomainWithMxIsApprovedByMx() {
        // when
        MailDomainCheck check = lookup.check("with-mx.test");

        // then
        assertThat(check).isEqualTo(new MailDomainCheck.Approved("MX"));
    }

    @Test
    void aDomainWithoutMxButWithAnIpv4AddressIsApprovedByA() {
        // when
        MailDomainCheck check = lookup.check("only-a.test");

        // then
        assertThat(check).isEqualTo(new MailDomainCheck.Approved("A"));
    }

    @Test
    void aDomainWithOnlyAnIpv6AddressIsApprovedByAaaa() {
        // when
        MailDomainCheck check = lookup.check("only-aaaa.test");

        // then
        assertThat(check).isEqualTo(new MailDomainCheck.Approved("AAAA"));
    }

    @Test
    void aNullMxRejectsTheDomainEvenWithAnAddress() {
        // when
        MailDomainCheck check = lookup.check("null-mx.test");

        // then
        assertThat(check).isEqualTo(new MailDomainCheck.Rejected("null MX"));
    }

    @Test
    void aDomainThatDoesNotExistIsRejected() {
        // when
        MailDomainCheck check = lookup.check("missing.test");

        // then
        assertThat(check).isEqualTo(new MailDomainCheck.Rejected("domain does not exist"));
    }

    @Test
    void aDomainWithoutMxNorAddressIsRejected() {
        // when
        MailDomainCheck check = lookup.check("no-mail.test");

        // then
        assertThat(check).isEqualTo(new MailDomainCheck.Rejected("no MX nor address record"));
    }

    @Test
    void aNameThatIsNotADomainIsRejected() {
        // when
        MailDomainCheck check = lookup.check("a..b");

        // then
        assertThat(check).isEqualTo(new MailDomainCheck.Rejected("not a domain name"));
    }

    @Test
    void aServerThatNeverAnswersIsUnavailableWithinTheTimeout() {
        // given
        long start = System.nanoTime();

        // when
        MailDomainCheck check = lookup.check("unavailable.test");

        // then
        assertThat(check).isInstanceOf(MailDomainCheck.Unavailable.class);
        assertThat(Duration.ofNanos(System.nanoTime() - start)).isLessThan(Duration.ofSeconds(5));
    }

    @Test
    void aZoneTheServerDoesNotServeIsUnavailable() {
        // when
        // CoreDNS answers REFUSED outside its zones: not a "no", so the send is not rejected.
        MailDomainCheck check = lookup.check("gmail.com");

        // then
        assertThat(check).isInstanceOf(MailDomainCheck.Unavailable.class);
    }
}
