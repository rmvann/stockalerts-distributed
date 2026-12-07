package com.rv.stockalerts.watchlist.notification;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class NotificationClientTest {

    private MockRestServiceServer server;
    private NotificationClient client;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder().baseUrl("http://notification");
        server = MockRestServiceServer.bindTo(builder).build();
        client = new NotificationClient(builder.build());
    }

    @Test
    void findAlertsReturnsAlerts() {
        server.expect(requestTo("http://notification/api/alerts?username=alice"))
                .andRespond(withSuccess("""
                        [{"id":1,"ruleId":2,"username":"alice","symbol":"AAPL","condition":"PRICE_BELOW",
                          "threshold":180.0,"price":179.5,"triggeredAt":"2026-12-07T10:00:00Z"}]
                        """, MediaType.APPLICATION_JSON));

        var alerts = client.findAlerts("alice");

        assertThat(alerts).hasSize(1);
        assertThat(alerts.getFirst().symbol()).isEqualTo("AAPL");
        assertThat(alerts.getFirst().price()).isEqualByComparingTo("179.5");
    }

    @Test
    void findAlertsThrowsWhenServiceFails() {
        server.expect(requestTo("http://notification/api/alerts?username=alice")).andRespond(withServerError());

        assertThatThrownBy(() -> client.findAlerts("alice")).isInstanceOf(AlertsUnavailableException.class);
    }

    @Test
    void dismissSendsDelete() {
        server.expect(requestTo("http://notification/api/alerts/5"))
                .andExpect(method(HttpMethod.DELETE))
                .andRespond(withStatus(HttpStatus.NO_CONTENT));

        client.dismiss(5L);

        server.verify();
    }

    @Test
    void dismissThrowsWhenAlertNotFound() {
        server.expect(requestTo("http://notification/api/alerts/5")).andRespond(withStatus(HttpStatus.NOT_FOUND));

        assertThatThrownBy(() -> client.dismiss(5L)).isInstanceOf(AlertsUnavailableException.class);
    }
}
