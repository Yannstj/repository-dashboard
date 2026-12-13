package com.coloredsekai.dashboard.infrastructure.out.persistence.media;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import com.coloredsekai.dashboard.application.port.out.BookRepository;
import com.coloredsekai.dashboard.domain.media.Book;
import com.coloredsekai.dashboard.infrastructure.security.CurrentUser;

@Repository
class JdbcBookRepository implements BookRepository {

    private static final String COLUMNS = "id, title, author, cover_url, genre, rating, finished_on, review, position";

    private final JdbcClient jdbc;
    private final CurrentUser currentUser;

    JdbcBookRepository(JdbcClient jdbc, CurrentUser currentUser) {
        this.jdbc = jdbc;
        this.currentUser = currentUser;
    }

    @Override
    public void save(Book book) {
        jdbc.sql("""
                INSERT INTO books (id, title, author, cover_url, genre, rating, finished_on, review, position, user_id)
                VALUES (:id, :title, :author, :coverUrl, :genre, :rating, :finishedOn, :review, :position, :userId)
                ON CONFLICT (id) DO UPDATE SET
                    title = EXCLUDED.title,
                    author = EXCLUDED.author,
                    cover_url = EXCLUDED.cover_url,
                    genre = EXCLUDED.genre,
                    rating = EXCLUDED.rating,
                    finished_on = EXCLUDED.finished_on,
                    review = EXCLUDED.review
                WHERE books.user_id = EXCLUDED.user_id
                """)
                .param("userId", currentUser.id())
                .param("id", book.id())
                .param("title", book.title())
                .param("author", book.author())
                .param("coverUrl", book.coverUrl())
                .param("genre", book.genre())
                .param("rating", book.rating())
                .param("finishedOn", book.finishedOn())
                .param("review", book.review())
                .param("position", book.position())
                .update();
    }

    @Override
    public Optional<Book> findById(UUID id) {
        return jdbc.sql("SELECT " + COLUMNS + " FROM books WHERE user_id = :userId AND id = :id")
                .param("userId", currentUser.id())
                .param("id", id)
                .query((rs, rowNum) -> toBook(rs))
                .optional();
    }

    @Override
    public List<Book> findAll() {
        return jdbc.sql("SELECT " + COLUMNS + " FROM books WHERE user_id = :userId ORDER BY position")
                .param("userId", currentUser.id())
                .query((rs, rowNum) -> toBook(rs))
                .list();
    }

    @Override
    public List<Book> findFinishedBetween(LocalDate from, LocalDate to) {
        return jdbc.sql("SELECT " + COLUMNS + " FROM books WHERE user_id = :userId AND finished_on BETWEEN :from AND :to")
                .param("userId", currentUser.id())
                .param("from", from)
                .param("to", to)
                .query((rs, rowNum) -> toBook(rs))
                .list();
    }

    @Override
    public int nextPosition() {
        return jdbc.sql("SELECT COALESCE(MAX(position), 0) + 1 FROM books WHERE user_id = :userId")
                .param("userId", currentUser.id())
                .query(Integer.class)
                .single();
    }

    @Override
    public void delete(UUID id) {
        jdbc.sql("DELETE FROM books WHERE user_id = :userId AND id = :id")
                .param("userId", currentUser.id())
                .param("id", id)
                .update();
    }

    private static Book toBook(ResultSet rs) throws SQLException {
        return new Book(
                rs.getObject("id", UUID.class),
                rs.getString("title"),
                rs.getString("author"),
                rs.getString("cover_url"),
                rs.getString("genre"),
                rs.getInt("rating"),
                rs.getObject("finished_on", LocalDate.class),
                rs.getString("review"),
                rs.getInt("position"));
    }
}
