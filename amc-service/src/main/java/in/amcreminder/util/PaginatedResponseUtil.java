package in.amcreminder.util;

import in.amcreminder.model.request.PaginationQueryParams;
import in.amcreminder.model.response.PaginatedResponse;
import org.springframework.util.CollectionUtils;

import java.util.Collections;
import java.util.List;
import java.util.function.Function;

public class PaginatedResponseUtil {

    public static <T> PaginatedResponse<T> getPaginatedResponse(List<T> allItems, PaginationQueryParams queryParams) {
        List<T> itemSubList = getPaginatedItems(allItems, queryParams.getPage(), queryParams.getSize());
        return getPaginatedResponse(itemSubList, queryParams.getPage(), (long) allItems.size());
    }

    public static <T, R> PaginatedResponse<R> getPaginatedResponse(List<T> allItems, PaginationQueryParams queryParams, Function<T, R> mapper) {
        List<T> itemSubList = getPaginatedItems(allItems, queryParams.getPage(), queryParams.getSize());
        return getPaginatedResponse(itemSubList.stream().map(mapper).toList(), queryParams.getPage(), (long) allItems.size());
    }

    public static <T> PaginatedResponse<T> getPaginatedResponse(List<T> paginatedItems, int page, long totalItems) {
        return PaginatedResponse.<T>builder()
                .items(paginatedItems)
                .page(page)
                .size(paginatedItems != null ? paginatedItems.size() : 0)
                .totalItems(totalItems)
                .build();
    }

    public static <T> List<T> getPaginatedItems(List<T> items, int page, int size) {
        if (CollectionUtils.isEmpty(items)) {
            return Collections.emptyList();
        }
        if (page * size >= items.size()) {
            return Collections.emptyList();
        }
        return items.subList(page * size, Math.min(items.size(), (page + 1) * size));
    }
}
