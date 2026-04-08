package dev.danvega.jbooks.review;

import dev.danvega.jbooks.book.Book;
import org.springframework.graphql.data.method.annotation.BatchMapping;
import org.springframework.stereotype.Controller;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
public class ReviewController {

    private final ReviewRepository reviewRepository;

    public ReviewController(ReviewRepository reviewRepository) {
        this.reviewRepository = reviewRepository;
    }

    @BatchMapping
    public Map<Book, List<Review>> reviews(List<Book> books) {
        List<Review> reviews = reviewRepository.findByBookIn(books);
        Map<Long, List<Review>> reviewsByBookId = reviews.stream()
                .collect(Collectors.groupingBy(r -> r.getBook().getId()));
        return books.stream()
                .collect(Collectors.toMap(
                        book -> book,
                        book -> reviewsByBookId.getOrDefault(book.getId(), List.of())
                ));
    }
}