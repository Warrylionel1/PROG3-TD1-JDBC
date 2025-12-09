import com.td1jdbc.DataRetriever;
import com.td1jdbc.model.Category;
import com.td1jdbc.model.Product;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.time.Instant;
import java.util.List;

public class DataRetrieverTest {

    private DataRetriever retriever;

    @BeforeEach
    void setUp() {
        retriever = new DataRetriever();
    }

    @Test
    void shouldReturnAllCategories() throws SQLException {
        List<Category> categories = retriever.getAllCategories();
        Assertions.assertEquals(7, categories.size(), "Doit retourner les 7 catégories insérées");
        Assertions.assertEquals("Informatique", categories.get(0).getName(), "Première catégorie incorrecte");
    }

    @Test
    void shouldFilterByProductName() throws SQLException {
        List<Product> dellProducts = retriever.getProductsByCriteria("Dell", null, null, null);
        Assertions.assertEquals(1, dellProducts.size());
        Assertions.assertEquals("Laptop Dell XPS", dellProducts.get(0).getName());
    }

    @Test
    void shouldFilterByCategoryName() throws SQLException {
        List<Product> infoProducts = retriever.getProductsByCriteria(null, "info", null, null);
        Assertions.assertEquals(2, infoProducts.size());
        Assertions.assertTrue(infoProducts.stream().anyMatch(p -> p.getName().contains("Dell")));
        Assertions.assertTrue(infoProducts.stream().anyMatch(p -> p.getName().contains("Samsung")));
    }

    @Test
    void shouldFilterByDateRange() throws SQLException {
        Instant min = Instant.parse("2024-02-01T00:00:00Z");
        Instant max = Instant.parse("2024-03-01T00:00:00Z");

        List<Product> dateProducts = retriever.getProductsByCriteria(null, null, min, max);

        Assertions.assertEquals(2, dateProducts.size());
        Assertions.assertTrue(dateProducts.stream().anyMatch(p -> p.getName().contains("iPhone")));
        Assertions.assertTrue(dateProducts.stream().anyMatch(p -> p.getName().contains("Sony")));
    }

    @Test
    void shouldCombineFiltersAndPagination() throws SQLException {
        List<Product> result = retriever.getProductsByCriteria("Dell", null, null, null, 1, 5);
        Assertions.assertEquals(1, result.size());
        Assertions.assertEquals("Laptop Dell XPS", result.get(0).getName());
    }

    @Test
    void shouldPaginateProductsCorrectly() throws SQLException {
        List<Product> allProducts = retriever.getProductsByCriteria(null, null, null, null, 1, 100);
        int total = allProducts.size();
        int pageSize = 2;
        int expectedFullPages = total / pageSize;

        List<Product> page1 = retriever.getProductList(1, pageSize);
        Assertions.assertEquals(Math.min(pageSize, total), page1.size());

        int lastPage = expectedFullPages + (total % pageSize > 0 ? 1 : 0);
        List<Product> lastPageResults = retriever.getProductList(lastPage, pageSize);
        int expectedLastPageSize = total % pageSize;
        if (expectedLastPageSize == 0) expectedLastPageSize = pageSize;

        Assertions.assertEquals(expectedLastPageSize, lastPageResults.size());
    }
}