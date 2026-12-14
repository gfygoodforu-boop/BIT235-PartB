package com.bit235huhao.wikiapp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.bit235huhao.wikiapp.service.ArticleService;
import com.bit235huhao.wikiapp.service.CategoryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest
@Transactional
class WikiappApplicationTests {

    @Autowired
    private ArticleService articles;

    @Autowired
    private CategoryService categories;

    private MockMvc mvc;

    @BeforeEach
    void setUp(@Autowired WebApplicationContext context) {
        // Use the real routes, interceptors and templates without starting a network server.
        mvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void visitorsCanReadButCannotOpenOrSubmitAdminForms() throws Exception {
        mvc.perform(get("/")).andExpect(status().isOk());
        mvc.perform(get("/articles")).andExpect(status().isOk());
        mvc.perform(get("/categories")).andExpect(status().isOk());
        mvc.perform(get("/admin/articles/new")).andExpect(redirectedUrl("/login"));

        int before = categories.all().size();
        mvc.perform(post("/admin/categories/new").param("name", "Unauthorised"))
                .andExpect(redirectedUrl("/login"));
        assertEquals(before, categories.all().size());
    }

    @Test
    void failedLoginDoesNotGrantAdminAccess() throws Exception {
        MockHttpSession session = new MockHttpSession();
        mvc.perform(get("/login").session(session)).andExpect(status().isOk());
        mvc.perform(form("/login", session).param("username", "1").param("password", "wrong"))
                .andExpect(status().isOk());
        mvc.perform(get("/admin").session(session)).andExpect(redirectedUrl("/login"));
    }

    @Test
    void loginPersistsAcrossPagesUntilLogoutAndWritesNeedAToken() throws Exception {
        MockHttpSession session = login();
        mvc.perform(get("/admin/articles").session(session)).andExpect(status().isOk());
        mvc.perform(get("/admin/categories").session(session)).andExpect(status().isOk());
        mvc.perform(post("/admin/categories/new").session(session).param("name", "Missing token"))
                .andExpect(status().isForbidden());
        mvc.perform(form("/logout", session)).andExpect(redirectedUrl("/"));
        assertTrue(session.isInvalid());
    }

    @Test
    void articleFormsValidateSaveEscapeAndDeleteContent() throws Exception {
        MockHttpSession session = login();
        long categoryId = categories.create("Markup");
        String category = Long.toString(categoryId);

        mvc.perform(form("/admin/articles/new", session).param("title", "  ")
                        .param("content", "Example").param("categoryId", category))
                .andExpect(model().attributeExists("error"));
        assertTrue(articles.byCategory(categoryId).isEmpty());

        mvc.perform(form("/admin/articles/new", session).param("title", "Text formatting")
                        .param("content", "Type <b>bold</b>").param("categoryId", category))
                .andExpect(redirectedUrl("/admin/articles"));
        long id = articles.byCategory(categoryId).getFirst().id();

        // Read as a visitor. Markup in an article should appear as text.
        String page = mvc.perform(get("/articles/" + id)).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertTrue(page.contains("&lt;b&gt;bold&lt;/b&gt;"));
        assertFalse(page.contains("<b>bold</b>"));

        mvc.perform(form("/admin/articles/" + id + "/edit", session).param("title", "Revised")
                        .param("content", "Updated example").param("categoryId", category))
                .andExpect(redirectedUrl("/admin/articles"));
        assertEquals("Revised", articles.get(id).title());

        String deleteUrl = "/admin/articles/" + id + "/delete";
        mvc.perform(get(deleteUrl).session(session)).andExpect(status().isOk());
        assertEquals(1, articles.byCategory(categoryId).size());
        mvc.perform(form(deleteUrl, session)).andExpect(redirectedUrl("/admin/articles"));
        assertTrue(articles.byCategory(categoryId).isEmpty());
    }

    private MockHttpSession login() throws Exception {
        MockHttpSession session = new MockHttpSession();
        mvc.perform(get("/login").session(session)).andExpect(status().isOk());
        return (MockHttpSession) mvc.perform(form("/login", session)
                        .param("username", "1").param("password", "1"))
                .andExpect(redirectedUrl("/admin"))
                .andReturn().getRequest().getSession(false);
    }

    // Use the token from the actual session, just as the hidden form field does.
    private MockHttpServletRequestBuilder form(String path, MockHttpSession session) {
        String token = (String) session.getAttribute("csrfToken");
        assertNotNull(token);
        return post(path).session(session).param("_csrf", token);
    }
}
