package com.github.pcmnac.graphql;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/** The whole application with its real configuration: the HTTP boundary defaults. */
@SpringBootTest
@AutoConfigureMockMvc
class ApplicationHttpTest {

  @Autowired MockMvc mvc;

  @Test
  void introspectionIsOffByDefault() throws Exception {
    mvc.perform(
            post("/graphql")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"query\":\"{ __schema { types { name } } }\"}"))
        .andExpect(status().isOk())
        .andExpect(content().string(org.hamcrest.Matchers.containsString("errors")));
  }

  @Test
  void helloWorksOverHttp() throws Exception {
    mvc.perform(
            post("/graphql")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"query\":\"{ hello }\"}"))
        .andExpect(status().isOk())
        .andExpect(content().string(org.hamcrest.Matchers.containsString("Hello GraphQL Java")));
  }

  @Test
  void graphiqlIsNotServed() throws Exception {
    mvc.perform(get("/graphiql")).andExpect(status().isNotFound());
  }

  @Test
  void oversizedBodiesAreRefused() throws Exception {
    String padding = "x".repeat(101 * 1024);
    mvc.perform(
            post("/graphql")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"query\":\"{ hello }\",\"pad\":\"" + padding + "\"}"))
        .andExpect(status().is(413));
  }

  @Test
  void corsAllowsTheSampleClientsOnly() throws Exception {
    mvc.perform(
            options("/graphql")
                .header("Origin", "http://localhost:3000")
                .header("Access-Control-Request-Method", "POST"))
        .andExpect(status().isOk())
        .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:3000"));
    mvc.perform(
            options("/graphql")
                .header("Origin", "https://evil.example")
                .header("Access-Control-Request-Method", "POST"))
        .andExpect(status().isForbidden());
  }
}
