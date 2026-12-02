package com.sismics.docs.core.util.jpa;

import org.junit.Test;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests of JPA utilities ({@link SortCriteria}, {@link PaginatedLists},
 * {@link PaginatedList}, {@link QueryParam}, {@link QueryUtil}).
 *
 * @author 242210709111
 */
public class TestJpaUtils {

    // ---------- SortCriteria ----------

    @Test
    public void testSortCriteriaDefaultWhenNullArguments() {
        SortCriteria sc = new SortCriteria(null, null);
        // defaults: column 0, ascending
        assertEquals(0, sc.getColumn());
        assertTrue(sc.isAsc());
    }

    @Test
    public void testSortCriteriaExplicitValues() {
        SortCriteria sc = new SortCriteria(3, false);
        assertEquals(3, sc.getColumn());
        assertFalse(sc.isAsc());
    }

    @Test
    public void testSortCriteriaPartialValues() {
        SortCriteria onlyColumn = new SortCriteria(2, null);
        assertEquals(2, onlyColumn.getColumn());
        assertTrue(onlyColumn.isAsc());

        SortCriteria onlyAsc = new SortCriteria(null, false);
        assertEquals(0, onlyAsc.getColumn());
        assertFalse(onlyAsc.isAsc());
    }

    // ---------- PaginatedLists / PaginatedList ----------

    @Test
    public void testCreateWithDefaults() {
        PaginatedList<Object> list = PaginatedLists.create(null, null);
        assertEquals(10, list.getLimit());   // DEFAULT_PAGE_SIZE
        assertEquals(0, list.getOffset());
        assertEquals(0, list.getResultCount());
        assertNull(list.getResultList());
    }

    @Test
    public void testCreateNoArgs() {
        PaginatedList<String> list = PaginatedLists.create();
        assertEquals(10, list.getLimit());
        assertEquals(0, list.getOffset());
    }

    @Test
    public void testCreateWithExplicitValues() {
        PaginatedList<Object> list = PaginatedLists.create(25, 50);
        assertEquals(25, list.getLimit());
        assertEquals(50, list.getOffset());
    }

    @Test
    public void testCreateCapsPageSizeAtMax() {
        PaginatedList<Object> list = PaginatedLists.create(1000, 0);
        assertEquals(100, list.getLimit());  // MAX_PAGE_SIZE
    }

    @Test
    public void testPaginatedListGettersAndSetters() {
        PaginatedList<String> list = new PaginatedList<>(5, 15);
        assertEquals(5, list.getLimit());
        assertEquals(15, list.getOffset());

        list.setResultCount(42);
        assertEquals(42, list.getResultCount());

        List<String> records = Arrays.asList("a", "b", "c");
        list.setResultList(records);
        assertEquals(records, list.getResultList());
    }

    // ---------- QueryParam ----------

    @Test
    public void testQueryParamGetters() {
        Map<String, Object> params = new HashMap<>();
        params.put("id", 7);
        QueryParam qp = new QueryParam("select * from t where id = :id", params);
        assertEquals("select * from t where id = :id", qp.getQueryString());
        assertEquals(1, qp.getParameterMap().size());
        assertEquals(7, qp.getParameterMap().get("id"));
    }

    // ---------- QueryUtil ----------

    @Test
    public void testGetSortedQueryParamAscending() {
        QueryParam qp = new QueryParam("select c0 from document", new HashMap<>());
        QueryParam sorted = QueryUtil.getSortedQueryParam(qp, new SortCriteria(1, true));
        assertEquals("select c0 from document order by c1 asc", sorted.getQueryString());
        assertTrue(sorted.getParameterMap().isEmpty());
    }

    @Test
    public void testGetSortedQueryParamDescending() {
        QueryParam qp = new QueryParam("select c0 from document", new HashMap<>());
        QueryParam sorted = QueryUtil.getSortedQueryParam(qp, new SortCriteria(4, false));
        assertEquals("select c0 from document order by c4 desc", sorted.getQueryString());
    }

    @Test
    public void testGetSortedQueryParamNullSortCriteriaKeepsQueryUnchanged() {
        QueryParam qp = new QueryParam("select c0 from document", new HashMap<>());
        QueryParam sorted = QueryUtil.getSortedQueryParam(qp, null);
        assertEquals("select c0 from document", sorted.getQueryString());
    }
}
