-- Reserve usernames across both roles before inserting their BCrypt hashes.
INSERT INTO wiki_account (username) VALUES ('1'), ('huhao'), ('reader');

INSERT INTO admin (username, password_hash) VALUES
('1', '$2a$11$Z.CE.q09GsD15V/vya/8WuqEnOJ8EkBLp4JlozzTVHxz54CzsQnlS'),
('huhao', '$2a$11$uUtsd1zp9q/UW.Ihvl0pc.y3p/Kv/Qj.pvZcbhf/t5J9keIU137Bu');

INSERT INTO wiki_user (username, password_hash) VALUES
('reader', '$2a$11$6SvvtY1xH2LQbddKwHz1DOUPRlQ.3utyneZ.rDDuk.d497yTyEriO');

-- This in-memory wiki starts with four categories and two articles in each.
INSERT INTO category (name) VALUES ('Java'), ('Web'), ('Databases'), ('Testing');

INSERT INTO article (category_id, updated_at, title, content) VALUES
(1, TIMESTAMP '2026-10-16 14:30:00', 'Choosing a Java collection',
'Imagine a reading list where someone saves the same article twice. Should it appear twice, stay in its original place, or move to the top? The answer helps you choose a collection.' || CHAR(10) || CHAR(10) ||
'An ArrayList keeps items in the order you add them and allows duplicates. That suits a reading history, where two visits to the same page tell you something useful.' || CHAR(10) || CHAR(10) ||
'For bookmarks, try a LinkedHashSet of article IDs. Adding an ID twice leaves one entry in its original position. To move it to the end, remove it before adding it again.' || CHAR(10) || CHAR(10) ||
'Try the sequence 7, 3, 7 with both collections. Print each result and check it against the behaviour you want.'),

(2, TIMESTAMP '2026-10-14 11:00:00', 'What happens after you click Save?',
'Open the Network tab in your browser, save an article and watch the requests. You might see two rows appear even though you clicked just once.' || CHAR(10) || CHAR(10) ||
'The first request is a POST. The browser sends the form fields to a controller. A service checks the values and asks a repository to store the article.' || CHAR(10) || CHAR(10) ||
'After a successful save, the controller redirects the browser to a page. The browser follows that redirect with a GET, which reads the updated data.' || CHAR(10) || CHAR(10) ||
'Refresh the page. The browser repeats the GET, so the refresh does not submit a second copy of your article.'),

(3, TIMESTAMP '2026-10-11 09:15:00', 'Why foreign keys matter',
'Suppose a writer opens an article form while an editor deletes an empty category. The open form still offers the old category. What happens when the writer saves?' || CHAR(10) || CHAR(10) ||
'The article table stores a category ID. A foreign key requires that ID to match a row in the category table. The database rejects the insert if the category has disappeared.' || CHAR(10) || CHAR(10) ||
'The same relationship protects existing articles. With restricted deletion, the editor must move the articles to another category before deleting the old one.' || CHAR(10) || CHAR(10) ||
'A useful error message tells the writer to pick an available category and keeps the draft on screen.'),

(4, TIMESTAMP '2026-10-07 10:00:00', 'Testing the edges of a rule',
'A title can contain up to 120 characters. A test with a short title proves the usual case works, but it tells you little about the length check.' || CHAR(10) || CHAR(10) ||
'Build two titles with String.repeat. Save one with exactly 120 characters and check that the stored title is complete. Submit another with 121 and expect a validation error.' || CHAR(10) || CHAR(10) ||
'If someone changes the condition from greater than to greater than or equal to, the first test will fail. Its name should make the broken rule obvious.'),

(1, TIMESTAMP '2026-10-02 16:35:00', 'When to use a Java record',
'A category listing needs three values for each row. The link uses the ID, the reader sees the name, and the count shows how many articles belong to it.' || CHAR(10) || CHAR(10) ||
'A Java record groups these values together. The declaration record Category(long id, String name, int articleCount) {} gives you a constructor and accessors such as name() and articleCount().' || CHAR(10) || CHAR(10) ||
'Think of the row as a snapshot. If a writer adds an article, the old record still has the old count. Reading the category again gives you a fresh snapshot.'),

(2, TIMESTAMP '2026-09-28 12:15:00', 'Making form errors useful',
'A writer presses Save after typing a long draft. The title contains only spaces. A good form points to the title and keeps every paragraph in place.' || CHAR(10) || CHAR(10) ||
'An HTML required attribute catches an empty text field. A field containing three spaces still has a value, so a script can trim the input and check the result before submission.' || CHAR(10) || CHAR(10) ||
'Repeat the check on the server because the form can arrive without JavaScript. Return the submitted values with a specific message such as “Enter a title with at least one visible character.”'),

(3, TIMESTAMP '2026-09-22 15:30:00', 'Counting articles in empty categories',
'A newly created category should appear in the directory with a count of zero. An inner join between categories and articles would leave it out altogether.' || CHAR(10) || CHAR(10) ||
'Start with the category table and use a left join. Each category without a matching article now has one result row with null values in the article columns.' || CHAR(10) || CHAR(10) ||
'Group the rows by category and count the article IDs. COUNT(article.id) skips null values, while COUNT(*) would include that empty row and give you a misleading count of one.'),

(4, TIMESTAMP '2026-09-17 10:45:00', 'Writing a useful regression test',
'An editor reports that renaming a category makes its articles disappear. Before changing the code, write down the smallest sequence that reproduces the problem.' || CHAR(10) || CHAR(10) ||
'Create a category, add one article and rename the category. Fetch the article again by its ID. Check that the category ID stayed the same and the new name appears.' || CHAR(10) || CHAR(10) ||
'Run the test against the broken code first. If it passes, check whether the original report also involved a filter or a second category. Once you can reproduce the failure, fix it and keep the test.');
