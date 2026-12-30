package com.payroll.controller;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class HealthControllerTest {
    @Test
    void returnsUpStatusForHealthCheck() {
        assertThat(new HealthController().health()).containsEntry("status", "UP");
    }
}
