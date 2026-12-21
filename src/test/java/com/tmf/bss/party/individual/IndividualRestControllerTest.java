package com.tmf.bss.party.individual;

import com.tmf.bss.party.common.SecurityConfig;
import com.tmf.bss.party.common.TmfAccessDeniedHandler;
import com.tmf.bss.party.common.TmfAuthenticationEntryPoint;
import org.hamcrest.CoreMatchers;
import org.jspecify.annotations.NonNull;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(IndividualRestController.class)
@WithMockUser
@Import({SecurityConfig.class, TmfAuthenticationEntryPoint.class, TmfAccessDeniedHandler.class})
class IndividualRestControllerTest {

    private static final String BASE_URL = "/tmf-api/partyManagement/v4/individual";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private IndividualService service;


    @Test
    void getIndividualArgumentMissMatch() throws Exception {
        mockMvc.perform(get(BASE_URL + "/abc"))
                .andExpect(status()
                        .isBadRequest())
                .andExpect(jsonPath("$.code").value("PARTY-400"));
    }


    @Test
    void getIndividualIndividualNotFoundException() throws Exception {
        UUID id = UUID.randomUUID();
        Mockito.when(service.get(id)).thenThrow(new IndividualNotFoundException("Individual not found for id: " + id.toString()));
        MockHttpServletRequestBuilder mockHttpServletRequestBuilder = get(BASE_URL + "/" + id.toString());
        mockMvc.perform(mockHttpServletRequestBuilder)
                .andExpect(status()
                        .isNotFound())
                .andExpect(jsonPath("$.code").value("PARTY-404"))
                .andExpect(jsonPath("$.reason").value("Individual not found"));
        Mockito.verify(service).get(id);
    }

    @Test
    void getIndividualIndividualSuccess() throws Exception {
        String givenName = "someone", familyName = "no-one";
        LocalDate date = LocalDate.of(1980, 1, 1);

        UUID id = UUID.randomUUID();
        Individual individual = getIndividual(givenName, familyName, date, id);

        Mockito.when(service.get(id)).thenReturn(individual);

        MockHttpServletRequestBuilder mockHttpServletRequestBuilder = get(BASE_URL + "/" + id.toString());
        mockMvc.perform(mockHttpServletRequestBuilder)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.givenName").value(givenName))
                .andExpect(jsonPath("$.familyName").value(familyName))
                .andExpect(jsonPath("$.status").value("initialized"))
                .andExpect(jsonPath("$['@type']").value("Individual"))
                .andExpect(jsonPath("$.birthDate").value(date.toString()))
                .andExpect(jsonPath("$.href", CoreMatchers.endsWith(id.toString())));
        Mockito.verify(service).get(id);
    }

    @Test
    @WithAnonymousUser
    void getIndividualWithoutAuthenticationReturns401() throws Exception {
        UUID id = UUID.randomUUID();

        MockHttpServletRequestBuilder mockHttpServletRequestBuilder = get(BASE_URL + "/" + id.toString());
        mockMvc.perform(mockHttpServletRequestBuilder)
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("PARTY-401"))
                .andExpect(jsonPath("$.message").value("Authentication is required"));
        Mockito.verify(service, Mockito.never())
                .get(Mockito.any());
    }

    @Test
    void createIndividualSuccess() throws Exception {
        String givenName = "someone", familyName = "no-one";
        LocalDate date = LocalDate.of(1980, 1, 1);
        CreateIndividualRequest request = createRequest(givenName, familyName, date);
        UUID id = UUID.randomUUID();
        Individual individual = getIndividual(givenName, familyName, date, id);

        Mockito.when(service.create(request)).thenReturn(individual);

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"givenName": "someone", "familyName": "no-one", "birthDate": "1980-01-01"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", CoreMatchers.endsWith(id.toString())))
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.givenName").value(givenName))
                .andExpect(jsonPath("$.familyName").value(familyName))
                .andExpect(jsonPath("$.status").value("initialized"))
                .andExpect(jsonPath("$['@type']").value("Individual"))
                .andExpect(jsonPath("$.birthDate").value(date.toString()))
                .andExpect(jsonPath("$.href", CoreMatchers.endsWith(id.toString())));
        Mockito.verify(service).create(request);
    }

    @Test
    void createIndividualBlankNameFailure() throws Exception {
        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"givenName": "", "familyName": "no-one", "birthDate": "1980-01-01"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("PARTY-400"))
                .andExpect(jsonPath("$.message", CoreMatchers.containsString("givenName")));
        Mockito.verify(service, Mockito.never()).create(Mockito.any());
    }

    @Test
    void listIndividualSuccess() throws Exception {
        UUID id1 = UUID.randomUUID();
        UUID id2 = UUID.randomUUID();
        Individual first = getIndividual("Mayur", "Asalmol", LocalDate.of(1980, 1, 1), id1);
        Individual second = getIndividual("Riya", "Patil", LocalDate.of(1990, 5, 20), id2);

        // 2 items in this page, 5 in total
        Page<Individual> page = new PageImpl<>(List.of(first, second), PageRequest.of(0, 2), 5);
        Mockito.when(service.getOffsetBaseResult(0, 2)).thenReturn(page);

        mockMvc.perform(get(BASE_URL)
                        .param("offset", "0")
                        .param("limit", "2"))
                .andExpect(status().isOk())
                .andExpect(header().string("X-Total-Count", "5"))
                .andExpect(header().string("X-Result-Count", "2"))
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(id1.toString()))
                .andExpect(jsonPath("$[0].href", CoreMatchers.endsWith(id1.toString())))
                .andExpect(jsonPath("$[1].id").value(id2.toString()));
        Mockito.verify(service).getOffsetBaseResult(0, 2);
    }

    @Test
    void listIndividualLimitTooLarge() throws Exception {
        mockMvc.perform(get(BASE_URL).param("limit", "500"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("PARTY-400"));
        Mockito.verify(service, Mockito.never()).getOffsetBaseResult(Mockito.anyInt(), Mockito.anyInt());
    }

    private static @NonNull Individual getIndividual(String givenName, String familyName, LocalDate date, UUID id) {
        Individual individual = Individual.create(givenName, familyName, date);
        ReflectionTestUtils.setField(individual, "id", id);
        return individual;
    }

    private static @NonNull CreateIndividualRequest createRequest(String givenName, String familyName, LocalDate date) {
        return new
                CreateIndividualRequest(givenName,
                familyName,
                date);
    }

}