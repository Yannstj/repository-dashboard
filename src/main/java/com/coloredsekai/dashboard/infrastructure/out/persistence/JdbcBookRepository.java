package com.coloredsekai.dashboard.infrastructure.out.persistence;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import com.coloredsekai.dashboard.application.port.out.BookRepository;
import com.coloredsekai.dashboard.domain.Book;

@Repository
class JdbcBookRepository implements BookRepository {

    private static final String COLUMNS = "id, title, author, cover_url, genre, rating, finished_on, review, position";

    private final JdbcClient jdbc;

    JdbcBookRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void save(Book book) {
        jdbc.sql("""
                INSERT INTO books (id, title, author, cover_url, genre, rating, finished_on, review, position)
                VALUES (:id, :title, :author, :coverUrl, :genre, :rating, :finishedOn, :review, :position)
                ON CONFLICT (id) DO UPDATE SET
                    title = EXCLUDED.title,
                    author = EXCLUDED.author,
                    cover_url = EXCLUDED.cover_url,
                    genre = EXCLUDED.genre,
                    rating = EXCLUDED.rating,
                    finished_on = EXCLUDED.finished_on,
                    review = EXCLUDED.review
                """)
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
        return jdbc.sql("SELECT " + COLUMNS + " FROM books WHERE id = :id")
                .param("id", id)
                .query((rs, rowNum) -> toBook(rs))
                .optional();
    }

    @Override
    public List<Book> findAll() {
        return jdbc.sql("SELECT " + COLUMNS + " FROM books ORDER BY position")
                .query((rs, rowNum) -> toBook(rs))
                .list();
    }

    @Override
    public List<Book> findFinishedBetween(LocalDate from, LocalDate to) {
        return jdbc.sql("SELECT " + COLUMNS + " FROM books WHERE finished_on BETWEEN :from AND :to")
                .param("from", from)
                .param("to", to)
                .query((rs, rowNum) -> toBook(rs))
                .list();
    }

    @Override
    public int nextPosition() {
        return jdbc.sql("SELECT COALESCE(MAX(position), 0) + 1 FROM books")
                .query(Integer.class)
                .single();
    }

    @Override
    public void delete(UUID id) {
        jdbc.sql("DELETE FROM books WHERE id = :id").param("id", id).update();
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
