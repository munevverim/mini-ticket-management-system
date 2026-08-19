package com.essa.ticket_management.ticket.api;

import com.essa.ticket_management.shared.exception.GlobalExceptionHandler;
import com.essa.ticket_management.shared.idempotency.IdempotentCommandExecutor;
import com.essa.ticket_management.ticket.application.CurrentUserProvider;
import com.essa.ticket_management.ticket.application.TicketAccessPolicy;
import com.essa.ticket_management.ticket.application.TicketCommandService;
import com.essa.ticket_management.ticket.application.TicketHistoryService;
import com.essa.ticket_management.ticket.application.TicketQueryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.support.StaticMessageSource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import java.util.Locale;

import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class TicketControllerTest {
    @Mock TicketCommandService commands;
    @Mock TicketQueryService queries;
    @Mock CurrentUserProvider currentUserProvider;
    @Mock TicketHistoryService historyService;
    @Mock TicketAccessPolicy accessPolicy;
    @Mock IdempotentCommandExecutor idempotency;
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        StaticMessageSource messages = new StaticMessageSource();
        messages.addMessage("error.validation", Locale.getDefault(), "Request validation failed");
        messages.addMessage("error.validation", Locale.ENGLISH, "Request validation failed");
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        var controller = new TicketController(commands, queries, currentUserProvider, historyService, accessPolicy, idempotency);
        mvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler(messages))
                .setValidator(validator)
                .build();
    }

    @Test
    void delegatesValidReopenRequestToCommandService() throws Exception {
        mvc.perform(post("/api/tickets/42/reopen")
                        .contentType("application/json")
                        .content("{\"reason\":\"Issue continues\"}"))
                .andExpect(status().isOk());

        verify(commands).reopen(org.mockito.ArgumentMatchers.eq(42L),
                argThat(request -> request.reason().equals("Issue continues")));
    }

    @Test
    void rejectsBlankReopenReason() throws Exception {
        mvc.perform(post("/api/tickets/42/reopen")
                        .contentType("application/json")
                        .content("{\"reason\":\"   \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }
}
