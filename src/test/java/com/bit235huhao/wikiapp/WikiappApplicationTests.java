package com.bit235huhao.wikiapp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.bit235huhao.wikiapp.model.Account;
import com.bit235huhao.wikiapp.service.ArticleService;
import com.bit235huhao.wikiapp.service.AuthService;
import com.bit235huhao.wikiapp.service.CategoryService;
import java.util.NoSuchElementException;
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
    private AuthService auth;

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
        mvc.perform(get("/admin/users")).andExpect(redirectedUrl("/login"));
        mvc.perform(get("/admin/register")).andExpect(redirectedUrl("/login"));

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
                .andExpect(status().isOk()).andExpect(model().attributeExists("error"));
        mvc.perform(get("/admin").session(session)).andExpect(redirectedUrl("/login"));
    }

    @Test
    void loginPersistsAcrossPagesUntilLogoutAndWritesNeedAToken() throws Exception {
        MockHttpSession session = login("1", "1");
        mvc.perform(get("/home").session(session)).andExpect(status().isOk());
        mvc.perform(get("/admin/articles").session(session)).andExpect(status().isOk());
        mvc.perform(get("/admin/categories").session(session)).andExpect(status().isOk());
        mvc.perform(post("/admin/categories/new").session(session).param("name", "Missing token"))
                .andExpect(status().isForbidden());
        mvc.perform(post("/admin/register").session(session).param("_csrf", "invalid"))
                .andExpect(status().isForbidden());
        mvc.perform(form("/logout", session)).andExpect(redirectedUrl("/"));
        assertTrue(session.isInvalid());
    }

    @Test
    void publicRegistrationCreatesOnlyAnOrdinaryUser() throws Exception {
        MockHttpSession visitor = new MockHttpSession();
        mvc.perform(get("/register").session(visitor)).andExpect(status().isOk());
        mvc.perform(form("/register", visitor).param("username", "Sam")
                        .param("password", "Sample123").param("confirmPassword", "Mismatch"))
                .andExpect(status().isOk()).andExpect(model().attributeExists("error"));
        assertFalse(auth.authenticate("Sam", "Sample123"));

        // The server decides the role even if the form contains extra fields.
        mvc.perform(form("/register", visitor).param("username", "Sam")
                        .param("password", "Sample123").param("confirmPassword", "Sample123")
                        .param("admin", "true").param("role", "ADMIN"))
                .andExpect(redirectedUrl("/login"));
        MockHttpSession member = login("Sam", "Sample123");
        Account account = (Account) member.getAttribute("account");
        assertFalse(account.admin());
        mvc.perform(get("/home").session(member)).andExpect(status().isOk());
        mvc.perform(get("/admin").session(member)).andExpect(status().isForbidden());
    }

    @Test
    void ordinaryUsersCannotWriteContentOrManageAccountsEvenWithAValidToken() throws Exception {
        MockHttpSession reader = login("reader", "Read2026");
        mvc.perform(get("/articles").session(reader)).andExpect(status().isOk());
        mvc.perform(get("/admin/users").session(reader)).andExpect(status().isForbidden());
        int before = categories.all().size();
        mvc.perform(form("/admin/categories/new", reader).param("name", "Unauthorised"))
                .andExpect(status().isForbidden());
        assertEquals(before, categories.all().size());
        mvc.perform(form("/admin/register", reader).param("username", "ExtraAdmin")
                        .param("password", "Sample123").param("confirmPassword", "Sample123"))
                .andExpect(status().isForbidden());
        assertFalse(auth.authenticate("ExtraAdmin", "Sample123"));
        Account target = auth.registerUser("Casey", "Sample123", "Sample123");
        mvc.perform(form("/admin/users/" + target.id() + "/delete", reader))
                .andExpect(status().isForbidden());
        assertEquals(target, auth.getAccount(target.id()));
    }

    @Test
    void adminCanCreateAndRemoveAnotherAdminAndRevokeAnOpenSession() throws Exception {
        MockHttpSession admin = login("1", "1");
        mvc.perform(get("/admin/register").session(admin)).andExpect(status().isOk());
        mvc.perform(form("/admin/register", admin).param("username", "Taylor")
                        .param("password", "Editor123").param("confirmPassword", "Editor123"))
                .andExpect(redirectedUrl("/admin/users"));
        MockHttpSession other = login("Taylor", "Editor123");
        Account added = (Account) other.getAttribute("account");
        assertTrue(added.admin());
        mvc.perform(get("/admin/users").session(other)).andExpect(status().isOk());

        String url = "/admin/users/" + added.id() + "/delete";
        mvc.perform(get(url).session(admin)).andExpect(status().isOk());
        assertEquals(added, auth.getAccount(added.id()));
        mvc.perform(form(url, admin)).andExpect(redirectedUrl("/admin/users"));
        assertThrows(NoSuchElementException.class, () -> auth.getAccount(added.id()));
        assertFalse(auth.authenticate("Taylor", "Editor123"));

        // Reusing a name must not reactivate a deleted administrator's old session.
        auth.registerAdmin("Taylor", "NewPass456", "NewPass456");
        mvc.perform(get("/admin/users").session(other)).andExpect(redirectedUrl("/login"));
    }

    @Test
    void adminCanDeleteAUserButCannotDeleteSelfOrTheMarkingAccount() throws Exception {
        Account editor = auth.registerAdmin("Robin", "Editor123", "Editor123");
        MockHttpSession admin = login("Robin", "Editor123");
        Account user = auth.registerUser("Pat", "Sample123", "Sample123");
        mvc.perform(form("/admin/users/" + user.id() + "/delete", admin))
                .andExpect(redirectedUrl("/admin/users"));
        assertThrows(NoSuchElementException.class, () -> auth.getAccount(user.id()));

        Account marker = auth.login("1", "1").orElseThrow();
        for (Account protectedAccount : new Account[] {editor, marker}) {
            mvc.perform(form("/admin/users/" + protectedAccount.id() + "/delete", admin))
                    .andExpect(status().isOk()).andExpect(model().attributeExists("error"));
            assertEquals(protectedAccount, auth.getAccount(protectedAccount.id()));
        }
    }

    @Test
    void articleFormsValidateSaveEscapeAndDeleteContent() throws Exception {
        MockHttpSession session = login("1", "1");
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

    private MockHttpSession login(String username, String password) throws Exception {
        MockHttpSession session = new MockHttpSession();
        mvc.perform(get("/login").session(session)).andExpect(status().isOk());
        return (MockHttpSession) mvc.perform(form("/login", session)
                        .param("username", username).param("password", password))
                .andExpect(redirectedUrl("/home"))
                .andReturn().getRequest().getSession(false);
    }

    // Use the token from the actual session, just as the hidden form field does.
    private MockHttpServletRequestBuilder form(String path, MockHttpSession session) {
        String token = (String) session.getAttribute("csrfToken");
        assertNotNull(token);
        return post(path).session(session).param("_csrf", token);
    }
}
